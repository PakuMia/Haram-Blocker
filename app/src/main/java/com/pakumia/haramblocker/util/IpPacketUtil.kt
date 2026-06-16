package com.pakumia.haramblocker.util

object IpPacketUtil {
    fun isUdpDnsPacket(packet: ByteArray): Boolean {
        if (packet.size < 28) return false
        val version = (packet[0].toInt() and 0xF0) shr 4
        if (version != 4) return false

        val protocol = packet[9].toInt() and 0xFF
        if (protocol != 17) return false

        val destPort = ((packet[22].toInt() and 0xFF) shl 8) or (packet[23].toInt() and 0xFF)
        return destPort == 53
    }

    fun extractDnsPayload(packet: ByteArray): ByteArray {
        val headerLength = ((packet[0].toInt() and 0x0F) * 4)
        val udpHeaderLength = 8
        val dnsPayloadStart = headerLength + udpHeaderLength
        return packet.sliceArray(dnsPayloadStart until packet.size)
    }

    fun craftDnsResponsePacket(original: ByteArray, dnsResponse: ByteArray): ByteArray {
        val result = original.copyOf()

        val srcIp = byteArrayOf(result[12], result[13], result[14], result[15])
        val dstIp = byteArrayOf(result[16], result[17], result[18], result[19])

        result[12] = dstIp[0]
        result[13] = dstIp[1]
        result[14] = dstIp[2]
        result[15] = dstIp[3]

        result[16] = srcIp[0]
        result[17] = srcIp[1]
        result[18] = srcIp[2]
        result[19] = srcIp[3]

        val srcPort = byteArrayOf(result[20], result[21])
        val dstPort = byteArrayOf(result[22], result[23])

        result[20] = dstPort[0]
        result[21] = dstPort[1]
        result[22] = srcPort[0]
        result[23] = srcPort[1]

        val headerLength = ((result[0].toInt() and 0x0F) * 4)
        val totalLength = headerLength + 8 + dnsResponse.size

        result[2] = ((totalLength shr 8) and 0xFF).toByte()
        result[3] = (totalLength and 0xFF).toByte()

        result[10] = 0
        result[11] = 0

        val checksum = calculateIpChecksum(result, 0, headerLength)
        result[10] = ((checksum shr 8) and 0xFF).toByte()
        result[11] = (checksum and 0xFF).toByte()

        val newPacket = ByteArray(headerLength + 8 + dnsResponse.size)
        result.copyInto(newPacket, 0, 0, headerLength + 8)
        dnsResponse.copyInto(newPacket, headerLength + 8)

        return newPacket
    }

    fun calculateIpChecksum(packet: ByteArray, start: Int, length: Int): Int {
        var sum = 0
        var i = start
        while (i < start + length) {
            sum += ((packet[i].toInt() and 0xFF) shl 8) or (packet[i + 1].toInt() and 0xFF)
            i += 2
        }
        while ((sum shr 16) > 0) {
            sum = (sum and 0xFFFF) + (sum shr 16)
        }
        return sum.inv() and 0xFFFF
    }
}
