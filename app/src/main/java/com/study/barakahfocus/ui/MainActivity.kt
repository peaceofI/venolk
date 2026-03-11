package com.study.barakahfocus.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.study.barakahfocus.R
import com.study.barakahfocus.databinding.ActivityMainBinding
import com.study.barakahfocus.ui.onboarding.OnboardingActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModels()
    private var ready = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !ready }

        lifecycleScope.launch {
            AppCompatDelegate.setDefaultNightMode(
                if (vm.isDarkMode()) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
            if (!vm.hasSeenOnboarding()) {
                ready = true
                startActivity(Intent(this@MainActivity, OnboardingActivity::class.java))
                finish(); return@launch
            }
            ready = true
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            val nav = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
            binding.bottomNavigation.setupWithNavController(nav)
        }
    }
}
