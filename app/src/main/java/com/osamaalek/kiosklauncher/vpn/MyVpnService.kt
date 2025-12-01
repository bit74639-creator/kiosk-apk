package com.osamaalek.kiosklauncher.vpn

import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream

class MyVpnService : VpnService(), Runnable {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var running = false

    // Your DNS server
    private val forcedDns = "192.168.101.21"

    override fun onCreate() {
        super.onCreate()
        running = true

        val builder = Builder()

        // Create VPN tunnel address (virtual)
        builder.addAddress("10.0.0.2", 32)

        // FORCE DNS here
        builder.addDnsServer(forcedDns)

        // Route ALL traffic into VPN (so DNS MUST use your server)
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

        // Read packets from VPN TUN interface
        val input = FileInputStream(vpnInterface!!.fileDescriptor)
        val output = FileOutputStream(vpnInterface!!.fileDescriptor)

        val packet = ByteArray(32767)

        while (running) {
            val length = input.read(packet)
            if (length > 0) {

                // TODO: Optional - inspect DNS queries here
                // parseDnsPacket(packet)

                // Immediately write packet back (no routing)
                output.write(packet, 0, length)
            }
        }
    }

    // (Optional) extract domain from DNS packet - not required just for DNS override
    private fun parseDnsPacket(packet: ByteArray): String? {
        return null
    }
}