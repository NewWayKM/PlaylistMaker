package com.practicum.playlistmaker.presentation

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.practicum.playlistmaker.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 1. Общий контейнер экранов и нижняя панель
        val mainRoot = findViewById<View>(R.id.mainRoot)
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        val navController = navHost.navController
        bottomNavigation.setupWithNavController(navController)

        // 2. Панель видна на основных экранах, когда закрыта клавиатура
        var keyboardVisible = false
        fun updateNavigationVisibility() {
            val currentId = navController.currentDestination?.id
            bottomNavigation.isVisible = currentId != null &&
                    bottomNavigation.menu.findItem(currentId) != null && !keyboardVisible
        }

        navController.addOnDestinationChangedListener { _, _, _ ->
            updateNavigationVisibility()
        }

        // 3. Системные отступы для всех фрагментов
        ViewCompat.setOnApplyWindowInsetsListener(mainRoot) { view, insets ->
            val systemInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val keyboardInset = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            keyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            view.setPadding(
                systemInsets.left,
                systemInsets.top,
                systemInsets.right,
                maxOf(systemInsets.bottom, keyboardInset)
            )
            updateNavigationVisibility()
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(mainRoot)
    }
}
