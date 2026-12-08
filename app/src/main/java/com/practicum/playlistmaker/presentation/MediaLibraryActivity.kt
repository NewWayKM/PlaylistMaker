package com.practicum.playlistmaker.presentation

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.library.LibraryPagerAdapter

class MediaLibraryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_library)
        // 1. Возврат на предыдущий экран
        findViewById<View>(R.id.mediaLibraryBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // 2. Подключение страниц медиатеки
        val pager = findViewById<ViewPager2>(R.id.libraryPager)
        val tabs = findViewById<TabLayout>(R.id.libraryTabs)
        val pagerAdapter = LibraryPagerAdapter(this)
        pager.adapter = pagerAdapter

        // 2.1. Связывание вкладок со страницами медиатеки
        TabLayoutMediator(tabs, pager) { tab, position ->
            tab.setText(pagerAdapter.titleRes(position))
        }.attach()

        // 3. Отступы системных панелей
        val mediaLibraryRoot = findViewById<View>(R.id.mediaLibraryRoot)

        ViewCompat.setOnApplyWindowInsetsListener(mediaLibraryRoot)
        { view, windowInsets ->

            val systemBarsInsets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                view.paddingLeft,
                systemBarsInsets.top,
                view.paddingRight,
                systemBarsInsets.bottom
            )

            windowInsets
        }
    }
}