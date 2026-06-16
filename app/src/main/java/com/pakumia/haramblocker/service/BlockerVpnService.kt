package com.pakumia.haramblocker.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.pakumia.haramblocker.R
import com.pakumia.haramblocker.data.HaramBlocklist
import com.pakumia.haramblocker.data.PrefsManager
import com.pakumia.haramblocker.ui.MainActivity
import com.pakumia.haramblocker.util.DnsPacket
import com.pakumia.haramblocker.util.IpPacketUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.DatagramSocket
import java.net.InetSocketAddress

class BlockerVpnService : VpnService() {
    private var vpnScope: CoroutineScope? = null
    private var vpnJob: Job? = null
    private var vpnInterface: ParcelFileDescriptor? = null
    private lateinit var prefs: PrefsManager

    companion object {
        const val ACTION_START = "com.pakumia.haramblocker.ACTION_START"
        const val ACTION_STOP = "com.pakumia.haramblocker.ACTION_STOP"
        const val BROADCAST_BLOCKED = "com.pakumia.haramblocker.BROADCAST_BLOCKED"
        const val EXTRA_DOMAIN = "domain"
        const val EXTRA_COUNT = "count"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        prefs = PrefsManager.getInstance(this)

        return when (intent?.action) {
            ACTION_START -> {
                startVpn()
                START_STICKY
            }
            ACTION_STOP -> {
                stopVpn()
                START_NOT_STICKY
            }
            else -> START_NOT_STICKY
        }
    }

    private fun startVpn() {
        if (vpnJob?.isActive == true) return

        vpnScope = CoroutineScope(Dispatchers.IO + Job())
        vpnJob = vpnScope?.launch {
            try {
                setupVpn()
                runVpnLoop()
            } catch (e: Exception) {
                e.printStackTrace()
                stopVpn()
            }
        }

        prefs.vpnEnabled = true
        showNotification()
    }

    private fun setupVpn() {
        val builder = Builder()
        builder.addAddress("10.0.0.2", 32)
        builder.addRoute("0.0.0.0", 0)
        builder.addDnsServer("8.8.8.8")
        builder.setMtu(1500)

        vpnInterface = builder.establish()
    }

    private fun runVpnLoop() {
        val vpnFd = vpnInterface?.fileDescriptor ?: return
        val vpnInput = vpnFd.javaClass.getMethod("getFd").invoke(vpnFd) as? Int ?: return

        val packet = ByteArray(32768)

        while (vpnJob?.isActive == true) {
            try {
                val length = readPacket(vpnInput, packet)
                if (length <= 0) {
                    delay(10)
                    continue
                }

                val receivedPacket = packet.sliceArray(0 until length)

                if (IpPacketUtil.isUdpDnsPacket(receivedPacket)) {
                    handleDnsQuery(receivedPacket)
                }
            } catch (e: Exception) {
                delay(10)
            }
        }
    }

    private fun readPacket(fd: Int, buffer: ByteArray): Int {
        return try {
            val method = vpnInterface?.javaClass?.getMethod(
                "read",
                ByteArray::class.java,
                Int::class.java,
                Int::class.java
            )
            (method?.invoke(vpnInterface, buffer, 0, buffer.size) as? Int) ?: 0
        } catch (e: Exception) {
            0
        }
    }

    private fun handleDnsQuery(packet: ByteArray) {
        val dnsPayload = IpPacketUtil.extractDnsPayload(packet)
        val domain = DnsPacket.parseQuery(dnsPayload)

        if (domain.isEmpty()) return

        val lowerDomain = domain.lowercase()

        if (shouldBlock(lowerDomain)) {
            val nxDomain = DnsPacket.createNxDomainResponse(dnsPayload)
            val response = IpPacketUtil.craftDnsResponsePacket(packet, nxDomain)
            sendPacket(response)

            prefs.blockedCount = prefs.blockedCount + 1
            prefs.lastBlockedDomain = domain

            val intent = Intent(BROADCAST_BLOCKED)
            intent.putExtra(EXTRA_DOMAIN, domain)
            intent.putExtra(EXTRA_COUNT, prefs.blockedCount)
            sendBroadcast(intent)
        } else {
            forwardDnsQuery(packet, lowerDomain)
        }
    }

    private fun shouldBlock(domain: String): Boolean {
        val whitelist = prefs.getCustomWhitelist()
        if (whitelist.contains(domain) || whitelist.any { domain.endsWith(".$it") }) {
            return false
        }

        val blocklist = HaramBlocklist.getActiveDomains(prefs)
        return blocklist.contains(domain) || blocklist.any { domain.endsWith(".$it") }
    }

    private fun forwardDnsQuery(packet: ByteArray, domain: String) {
        try {
            val socket = DatagramSocket()
            protect(socket)

            socket.send(
                java.net.DatagramPacket(
                    packet,
                    packet.size,
                    InetSocketAddress("8.8.8.8", 53)
                )
            )

            val responseBuffer = ByteArray(512)
            val receivePacket = java.net.DatagramPacket(responseBuffer, responseBuffer.size)
            socket.receive(receivePacket)

            val response = receivePacket.data.sliceArray(0 until receivePacket.length)
            val responseWithIpHeader = IpPacketUtil.craftDnsResponsePacket(packet, response)

            sendPacket(responseWithIpHeader)
            socket.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun sendPacket(packet: ByteArray) {
        try {
            val output = vpnInterface?.fileDescriptor?.javaClass?.getMethod(
                "write",
                ByteArray::class.java,
                Int::class.java,
                Int::class.java
            )
            output?.invoke(vpnInterface, packet, 0, packet.size)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopVpn() {
        vpnJob?.cancel()
        vpnScope?.cancel()
        vpnInterface?.close()
        vpnInterface = null

        prefs.vpnEnabled = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun showNotification() {
        val mainIntent = Intent(this, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            this,
            0,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, BlockerVpnService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "haram_blocker_vpn")
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle("হারাম ব্লকার সক্রিয়")
            .setContentText("হারাম কন্টেন্ট ব্লক করা হচ্ছি")
            .setContentIntent(mainPendingIntent)
            .addAction(R.drawable.ic_delete, "বন্ধ করুন", stopPendingIntent)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopVpn()
    }
}
