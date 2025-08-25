package com.hhm.fashion.ui.activities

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
import com.google.firebase.firestore.FirebaseFirestore
import com.hhm.fashion.R
import com.hhm.fashion.databinding.ActivityMainBinding
import com.hhm.fashion.ui.fragments.FashionFragment
import com.hhm.fashion.ui.fragments.ProfileFragment
import kotlinx.coroutines.tasks.await

class MainActivity : AppCompatActivity() {

    private lateinit var mBinding : ActivityMainBinding
    private lateinit var menusFragment: FashionFragment
    private lateinit var profileFragment: ProfileFragment

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission is granted,
        } else {
            // Permission is denied
        }
    }

    companion object{
        fun newIntent(context: Context) : Intent{
            val intent = Intent(context,MainActivity::class.java)
            return intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        menusFragment = FashionFragment()
        profileFragment = ProfileFragment()

        checkAndRequestNotificationPermission()
        changeFragment(menusFragment)
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_menus -> {
                    changeFragment(menusFragment)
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

    suspend fun renameFirestoreCollection(
        oldCollectionName: String,
        newCollectionName: String
    ) {
        val db = FirebaseFirestore.getInstance()

        try {
            // 1. Read all documents from the old collection
            println("Starting migration from '$oldCollectionName' to '$newCollectionName'...")
            val oldCollectionRef = db.collection(oldCollectionName)
            val snapshot = oldCollectionRef.get().await()

            if (snapshot.documents.isEmpty()) {
                println("Old collection '$oldCollectionName' is empty. No documents to migrate.")
                return
            }

            // 2. Write each document to the new collection, preserving the ID
            val newCollectionRef = db.collection(newCollectionName)
            for (document in snapshot.documents) {
                val data = document.data
                if (data != null) {
                    newCollectionRef.document(document.id).set(data).await()
                }
                println("Migrated document with ID: ${document.id}")
            }

            println("Successfully migrated ${snapshot.documents.size} documents to '$newCollectionName'.")

            // 3. Delete the old collection's documents
            for (document in snapshot.documents) {
                oldCollectionRef.document(document.id).delete().await()
                println("Deleted old document with ID: ${document.id}")
            }

            println("Successfully deleted all documents from '$oldCollectionName'. Collection rename complete.")

        } catch (e: Exception) {
            // Handle any exceptions that occur during the process
            println("Error during collection rename: ${e.message}")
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
                // Permission is already granted, you can proceed with showing notifications
            } else {
                // Request the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            // For devices running below Android 13, no need to request the permission
        }
    }

    private fun changeFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
