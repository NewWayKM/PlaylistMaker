package com.practicum.playlistmaker.presentation

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.library.LibraryPagerAdapter

class MediaLibraryFragment : Fragment(R.layout.fragment_media_library) {

    private var tabMediator: TabLayoutMediator? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Подключение страниц медиатеки
        val pager = view.findViewById<ViewPager2>(R.id.libraryPager)
        val tabs = view.findViewById<TabLayout>(R.id.libraryTabs)
        val pagerAdapter = LibraryPagerAdapter(this)
        pager.adapter = pagerAdapter

        // 1.1. Связывание вкладок со страницами медиатеки
        tabMediator = TabLayoutMediator(tabs, pager) { tab, position ->
            tab.setText(pagerAdapter.titleRes(position))
        }
        tabMediator?.attach()
    }

    // 2. Освобождение ссылок на элементы экрана
    override fun onDestroyView() {
        tabMediator?.detach()
        tabMediator = null
        requireView().findViewById<ViewPager2>(R.id.libraryPager).adapter = null
        super.onDestroyView()
    }
}
