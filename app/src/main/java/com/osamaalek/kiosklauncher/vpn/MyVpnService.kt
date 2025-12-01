package com.osamaalek.kiosklauncher.vpn

import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.nio.file.attribute.AclEntry

class DomainFilterVPN {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var running = false

    private val allowList = listOf(
        "google.com",
        "youtube.com"
    )

    private val blockList = listOf(
        "facebook.com",
        "instagram.com",
        "tiktok.com"
    )

    override fun onCreate() {
        super.onCreate()
        running = true

        val builder = AclEntry.Builder()
        builder.addAddress("10.0.0.2", 32)
        builder.addDnsServer("8.8.8.8")
        builder.addDnsServer("8.8.4.4")
        builder.addRoute("0.0.0.0", 0)

        vpnInterface = builder.establish()

        Thread(this).start()
    }

    override fun onDestroy() {
        running = false
        vpnInterface?.close()
        super.onDestroy()
    }

    override fun run() {
        val socket = DatagramSocket()
        socket.soTimeout = 0

        val packet = ByteArray(1024)
        val dp = DatagramPacket(packet, packet.size)

        while (running) {
            socket.receive(dp)
            val domain = extractDomainFromDns(packet)

            if (domain != null) {
                if (blockList.contains(domain)) {
                    // Reject domain
                    continue
                }
            }

            // Forward normally
            socket.send(dp)
        }
    }

    private fun extractDomainFromDns(data: ByteArray): String? {
        // TODO: Parse DNS request (simple parser)
        return null
    }
}