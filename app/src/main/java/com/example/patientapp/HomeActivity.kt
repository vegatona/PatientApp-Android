package com.example.patientapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.patientapp.fragments.ExploreFragment
import com.example.patientapp.fragments.MyAppointmentsFragment
import com.example.patientapp.fragments.ProfileFragment
import com.example.patientapp.services.AppointmentCheckWorker
import com.example.patientapp.services.NotificationHelper
import com.example.patientapp.services.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.concurrent.TimeUnit

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    private val pedirPermisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* El usuario aceptó o rechazó */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(this)
        setContentView(R.layout.activity_home)

        NotificationHelper.crearCanal(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        programarWorkerNotificaciones()

        bottomNav = findViewById(R.id.bottomNav)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_explore -> loadFragment(ExploreFragment())
                R.id.nav_appointments -> loadFragment(MyAppointmentsFragment.newInstance(false))
                R.id.nav_profile -> loadFragment(ProfileFragment())
            }
            true
        }

        if (!manejarIntentNotificacion(intent) && savedInstanceState == null) {
            loadFragment(ExploreFragment())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        manejarIntentNotificacion(intent)
    }

    private fun manejarIntentNotificacion(intent: Intent?): Boolean {
        if (intent?.getStringExtra("OPEN_TAB") == "appointments") {
            val abrirHistorial = intent.getBooleanExtra("OPEN_HISTORY", false)
            bottomNav.menu.findItem(R.id.nav_appointments).isChecked = true
            loadFragment(MyAppointmentsFragment.newInstance(abrirHistorial))
            return true
        }
        return false
    }

    private fun programarWorkerNotificaciones() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<AppointmentCheckWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "check_appointments_work",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}