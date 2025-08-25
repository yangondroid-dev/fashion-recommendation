package com.mdy.consumer.ui.activities

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.mdy.consumer.R
import com.mdy.consumer.databinding.ActivityMainBinding
import com.mdy.consumer.ui.fragments.HomeFragment
import com.mdy.consumer.ui.fragments.ProfileFragment
import com.mdy.consumer.ui.fragments.SaveFragment

class MainActivity : AppCompatActivity() {

    private lateinit var mBinding: ActivityMainBinding
    private lateinit var homeFragment: HomeFragment
    private lateinit var saveFragment: SaveFragment
    private lateinit var profileFragment: ProfileFragment

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission is granted
        } else {
            // Permission is denied
        }
    }

    companion object{
        fun newIntent(context: Context) : Intent{
            return Intent(context, MainActivity::class.java)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        checkAndRequestNotificationPermission()
        homeFragment = HomeFragment()
        saveFragment = SaveFragment()
        profileFragment = ProfileFragment()

        changeFragment(homeFragment)
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    changeFragment(homeFragment)
                    true
                }
                R.id.nav_save -> {
                    changeFragment(saveFragment)
                    true
                }
                R.id.nav_profile -> {
                    changeFragment(profileFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun checkAndRequestNotificationPermission() {
        // Check if the device is running Android 13 (API level 33) or higher
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check if the permission is already granted
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // Permission is already granted
            } else {
                // Request the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            // For devices running below Android 13, no need to request the permission
            // You can proceed with showing notifications
        }
    }
    private fun changeFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

}
