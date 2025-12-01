package com.osamaalek.kiosklauncher.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.osamaalek.kiosklauncher.R
import com.osamaalek.kiosklauncher.util.KioskUtil

class HomeFragment : Fragment() {

    private lateinit var fabApps: FloatingActionButton
    private lateinit var imageButtonExit: ImageButton
    private lateinit var imageButtonSettings: ImageButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val v = inflater.inflate(R.layout.fragment_home, container, false)

        fabApps = v.findViewById(R.id.floatingActionButton)
        imageButtonExit = v.findViewById(R.id.imageButton_exit)
        imageButtonSettings = v.findViewById(R.id.imageButton_settings)

        // Open apps list
        fabApps.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerView, AppsListFragment())
                .commit()
        }

        // Stop kiosk mode
        imageButtonExit.setOnClickListener {
            KioskUtil.stopKioskMode(requireActivity())
        }

        // Open Settings with password prompt
        imageButtonSettings.setOnClickListener {
            KioskUtil.openSettingsWithPassword(requireActivity(), "1234")
        }

        return v
    }

    override fun onResume() {
        super.onResume()
        // Restart kiosk mode automatically when returning from Settings
        KioskUtil.startKioskMode(requireActivity())
    }
}