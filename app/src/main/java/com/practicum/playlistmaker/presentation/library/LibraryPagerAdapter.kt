package com.practicum.playlistmaker.presentation.library

import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.practicum.playlistmaker.R

class LibraryPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    // 1. Порядок вкладок и их заголовки
    private enum class Page(@StringRes val title: Int) {
        FAVORITES(R.string.library_favorites_tab),
        PLAYLISTS(R.string.library_playlists_tab)
    }

    // 2. Количество страниц медиатеки
    override fun getItemCount() = Page.entries.size

    // 3. Заголовок вкладки по её позиции
    @StringRes
    fun titleRes(position: Int) = Page.entries[position].title

    // 4. Создание фрагмента для выбранной страницы
    override fun createFragment(position: Int): Fragment =
        when (Page.entries[position]) {
            Page.FAVORITES -> FavoritesFragment.newInstance()
            Page.PLAYLISTS -> PlaylistsFragment.newInstance()
        }
}