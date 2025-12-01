package com.osamaalek.kiosklauncher.util

import android.R.attr.mode
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.UserManager
import android.provider.Settings
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat.getSystemService
import com.osamaalek.kiosklauncher.MyDeviceAdminReceiver
import com.osamaalek.kiosklauncher.ui.MainActivity
import com.osamaalek.kiosklauncher.vpn.MyVpnService

class KioskUtil {
    companion object {

        // Start kiosk mode
        @RequiresApi(Build.VERSION_CODES.O)
        fun startKioskMode(context: Activity) {
            val devicePolicyManager =
                context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val myDeviceAdmin = ComponentName(context, MyDeviceAdminReceiver::class.java)

            if (devicePolicyManager.isAdminActive(myDeviceAdmin)) {
                context.startLockTask()
            } else {
                context.startActivity(
                    Intent().setComponent(
                        ComponentName(
                            "com.android.settings", "com.android.settings.DeviceAdminSettings"
                        )
                    )
                )
            }

            if (devicePolicyManager.isDeviceOwnerApp(context.packageName)) {
                val filter = IntentFilter(Intent.ACTION_MAIN)
                filter.addCategory(Intent.CATEGORY_HOME)
                filter.addCategory(Intent.CATEGORY_DEFAULT)
                val activity = ComponentName(context, MainActivity::class.java)
                devicePolicyManager.addPersistentPreferredActivity(myDeviceAdmin, filter, activity)

                val appsWhiteList = arrayOf(
                    "com.osamaalek.kiosklauncher",
                    "com.google.android.youtube",
                    "com.android.chrome",
                    "com.android.gallery3d",
                    "com.android.camera",
                    "com.android.camera2",
                    "com.sec.android.app.camera",
                    "com.Astral.c",
                    "com.Astral.d",
                    "com.Astral.d.m",
                    "com.Astral.l",
                    "com.pqn.android"
                )
                devicePolicyManager.setLockTaskPackages(myDeviceAdmin, appsWhiteList)

                devicePolicyManager.addUserRestriction(
                    myDeviceAdmin, UserManager.DISALLOW_UNINSTALL_APPS
                )

                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_CONFIG_WIFI)
                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_CONFIG_BLUETOOTH)
                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_INSTALL_APPS)
                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_BLUETOOTH)
//                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_AIRPLANE_MODE)
                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_CONFIG_LOCATION)
//                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_USB_FILE_TRANSFER)
//                devicePolicyManager.addUserRestriction(myDeviceAdmin, UserManager.DISALLOW_OUTGOING_CALLS)

                // 🔥 RESTORE CAMERA WHEN EXITING KIOSK
//                devicePolicyManager.setCameraDisabled(myDeviceAdmin, true)
//
//                devicePolicyManager.addUserRestriction(myDeviceAdmin, "no_camera")

//                //Start the VPN
//                val vpnIntent = Intent(context, MyVpnService::class.java)
//                context.startService(vpnIntent)
            } else {
                Toast.makeText(
                    context, "This app is not an owner device", Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Stop kiosk mode
        fun stopKioskMode(context: Activity) {
            val devicePolicyManager =
                context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val myDeviceAdmin = ComponentName(context, MyDeviceAdminReceiver::class.java)
            if (devicePolicyManager.isAdminActive(myDeviceAdmin)) {
                context.stopLockTask()
            }
            if (devicePolicyManager.isDeviceOwnerApp(context.packageName)) {
                devicePolicyManager.clearUserRestriction(
                    myDeviceAdmin, UserManager.DISALLOW_UNINSTALL_APPS
                )

                // 🔥 RESTORE CAMERA WHEN EXITING KIOSK
                devicePolicyManager.setCameraDisabled(myDeviceAdmin, true)
                devicePolicyManager.addUserRestriction(myDeviceAdmin, "no_camera")
            }

        }

        // Open Settings with password prompt
        fun openSettingsWithPassword(context: Activity, password: String = "1234") {
            val builder = AlertDialog.Builder(context)
            builder.setTitle("Enter Admin Password")

            val input = EditText(context)
            input.inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            builder.setView(input)

            builder.setPositiveButton("OK") { dialog, _ ->
                val entered = input.text.toString()
                if (entered == password) {
                    // Temporarily stop lock task to allow Settings access
                    stopKioskMode(context)

                    val intent = Intent(Settings.ACTION_SETTINGS)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, "Incorrect password", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }

            builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

            builder.show()
        }
    }
}