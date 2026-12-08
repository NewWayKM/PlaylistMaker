package com.practicum.playlistmaker.presentation.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.practicum.playlistmaker.R

class PlaylistsViewModel : ViewModel() {

    // 1. Сообщение для пустого списка плейлистов
    @get:StringRes
    val emptyMessageRes = R.string.library_playlists_empty
}