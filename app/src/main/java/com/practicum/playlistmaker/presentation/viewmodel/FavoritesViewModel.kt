package com.practicum.playlistmaker.presentation.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.practicum.playlistmaker.R

class FavoritesViewModel : ViewModel() {

    // 1. Сообщение для пустого списка избранных треков
    @get:StringRes
    val emptyMessageRes = R.string.library_favorites_empty
}