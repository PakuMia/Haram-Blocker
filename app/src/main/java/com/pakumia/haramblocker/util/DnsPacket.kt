package com.pakumia.haramblocker.util

object DnsPacket {
    fun parseQuery(payload: ByteArray): String {
        if (payload.size < 12) return ""

        var offset = 12
        val labels = mutableListOf<String>()

        while (offset < payload.size) {
            val length = payload[offset].toInt() and 0xFF
            if (length == 0) break
            if ((length and 0xC0) == 0xC0) break

            offset++
            if (offset + length > payload.size) break

            val label = String(payload.sliceArray(offset until offset + length))
            labels.add(label)
            offset += length
        }

        return labels.joinToString(".")
    }

    fun createNxDomainResponse(query: ByteArray): ByteArray {
        val response = query.copyOf()
        response[2] = 0x81.toByte()
        response[3] = 0x83.toByte()
        return response
    }

    fun readDomainName(payload: ByteArray, startOffset: Int): Pair<String, Int> {
        var offset = startOffset
        val labels = mutableListOf<String>()

        while (offset < payload.size) {
            val length = payload[offset].toInt() and 0xFF
            if (length == 0) {
                offset++
                break
            }
            if ((length and 0xC0) == 0xC0) {
                offset += 2
                break
            }

            offset++
            if (offset + length > payload.size) break

            val label = String(payload.sliceArray(offset until offset + length))
            labels.add(label)
            offset += length
        }

        return Pair(labels.joinToString("."), offset)
    }
}
