package com.practicum.playlistmaker.presentation.library

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.viewmodel.PlaylistsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class PlaylistsFragment : Fragment(R.layout.fragment_playlists) {

    // 1. Получение ViewModel через Koin
    private val viewModel: PlaylistsViewModel by viewModel()

    // 2. Отображение сообщения для пустого списка
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.libraryEmptyMessage)
            .setText(viewModel.emptyMessageRes)
    }

    // 3. Создание фрагмента для адаптера медиатеки
    companion object {
        fun newInstance() = PlaylistsFragment()
    }
}