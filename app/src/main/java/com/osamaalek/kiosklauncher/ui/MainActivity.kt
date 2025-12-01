package com.osamaalek.kiosklauncher.ui

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.osamaalek.kiosklauncher.R
import com.osamaalek.kiosklauncher.util.KioskUtil
import com.osamaalek.kiosklauncher.vpn.MyVpnService

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val intent = VpnService.prepare(this)
        if (intent != null) {
            startActivityForResult(intent, 200)
        } else {
            startVpn()
        }


        KioskUtil.startKioskMode(this)
    }

    override fun onBackPressed() {
        if (supportFragmentManager.findFragmentById(R.id.fragmentContainerView) is AppsListFragment) supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, HomeFragment()).commit()
    }

    fun startVpn() {
        startService(Intent(this, MyVpnService::class.java))
    }

}