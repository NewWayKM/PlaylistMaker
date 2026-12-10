package com.practicum.playlistmaker.presentation.library

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.viewmodel.FavoritesViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoritesFragment : Fragment(R.layout.fragment_library_empty) {

    // 1. Получение ViewModel через Koin
    private val viewModel: FavoritesViewModel by viewModel()

    // 2. Отображение сообщения для пустого списка
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emptyMessage = view.findViewById<TextView>(R.id.libraryEmptyMessage)
        emptyMessage.typeface = resources.getFont(R.font.ys_display_regular)
        emptyMessage.setText(viewModel.emptyMessageRes)
    }

    // 3. Создание фрагмента для адаптера медиатеки
    companion object {
        fun newInstance() = FavoritesFragment()
    }
}