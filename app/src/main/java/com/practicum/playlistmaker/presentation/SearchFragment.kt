package com.practicum.playlistmaker.presentation

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.adapter.TrackAdapter
import com.practicum.playlistmaker.presentation.state.SearchContent
import com.practicum.playlistmaker.presentation.viewmodel.SearchViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class SearchFragment : Fragment(R.layout.fragment_search) {

    // 1. Восстановление поискового запроса для ViewModel
    private var savedInstanceStateQuery = ""
    private val viewModel: SearchViewModel by viewModel {
        parametersOf(savedInstanceStateQuery)
    }

    private var isRenderingQuery = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedInstanceStateQuery = savedInstanceState?.getString(SEARCH_TEXT).orEmpty()
    }

    // 2. Элементы интерфейса и адаптеры текущей View
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val searchEditText = view.findViewById<EditText>(R.id.searchEditText)
        searchEditText.isSaveEnabled = false

        val clearButton = view.findViewById<View>(R.id.clearButton)
        val tracksRecyclerView = view.findViewById<RecyclerView>(R.id.tracksRecyclerView)
        val historyRecyclerView = view.findViewById<RecyclerView>(R.id.historyRecyclerView)
        val loadingContainer = view.findViewById<View>(R.id.loadingContainer)
        val emptyState = view.findViewById<View>(R.id.emptyState)
        val errorState = view.findViewById<View>(R.id.errorState)
        val historyContainer = view.findViewById<View>(R.id.historyContainer)

        val trackAdapter = setupRecyclerView(tracksRecyclerView)
        val historyAdapter = setupRecyclerView(historyRecyclerView)

        // 2.1. Обработка кнопок поиска и истории
        clearButton.setOnClickListener {
            viewModel.onClearClicked()
            hideKeyboard(view)
        }
        view.findViewById<View>(R.id.retryButton).setOnClickListener {
            viewModel.onRetryClicked()
        }
        view.findViewById<View>(R.id.clearHistoryButton).setOnClickListener {
            viewModel.onClearHistoryClicked()
        }

        setupSearchField(searchEditText)
        searchEditText.requestFocus()

        // 2.2. Отображение состояния, пока существует View фрагмента
        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (searchEditText.text.toString() != state.query) {
                isRenderingQuery = true
                searchEditText.setText(state.query)
                searchEditText.setSelection(state.query.length)
                isRenderingQuery = false
            }

            clearButton.isVisible = state.query.isNotEmpty()
            loadingContainer.isVisible = state.content == SearchContent.Loading
            emptyState.isVisible = state.content == SearchContent.Empty
            errorState.isVisible = state.content == SearchContent.Error
            tracksRecyclerView.isVisible = state.content is SearchContent.Tracks
            historyContainer.isVisible = state.showHistory

            trackAdapter.updateTracks((state.content as? SearchContent.Tracks)?.tracks.orEmpty())
            historyAdapter.updateTracks(state.history)

            // 2.3. Переход в плеер по нажатию на результат или запись истории
            state.pendingTrack?.let { track ->
                val navController = findNavController()
                if (navController.currentDestination?.id == R.id.searchFragment) {
                    viewModel.onPlayerNavigationHandled()
                    hideKeyboard(view)
                    navController.navigate(
                        R.id.action_searchFragment_to_audioPlayerFragment,
                        AudioPlayerFragment.createArgs(track)
                    )
                }
            }
        }
    }

    // 3. Одинаковая обработка нажатий в двух списках
    private fun setupRecyclerView(recyclerView: RecyclerView): TrackAdapter {
        val adapter = TrackAdapter(ArrayList()) { track ->
            viewModel.onTrackClicked(track)
        }
        recyclerView.layoutManager = LinearLayoutManager(recyclerView.context)
        recyclerView.adapter = adapter
        return adapter
    }

    // 4. Ввод запроса, смена фокуса и действие «Готово»
    private fun setupSearchField(searchEditText: EditText) {
        searchEditText.doOnTextChanged { text, _, _, _ ->
            if (!isRenderingQuery) {
                viewModel.onQueryChanged(text?.toString().orEmpty())
            }
        }
        searchEditText.setOnFocusChangeListener { _, hasFocus ->
            viewModel.onInputFocusChanged(hasFocus)
        }
        searchEditText.setOnEditorActionListener { _, actionId, event ->
            val isDone = actionId == EditorInfo.IME_ACTION_DONE
            val isEnter = event?.keyCode == KeyEvent.KEYCODE_ENTER &&
                    event.action == KeyEvent.ACTION_DOWN
            if (isDone || isEnter) {
                viewModel.onSearchSubmitted()
                true
            } else {
                false
            }
        }
    }

    private fun hideKeyboard(view: View) {
        WindowCompat.getInsetsController(requireActivity().window, view)
            .hide(WindowInsetsCompat.Type.ime())
    }

    // 5. Сохранение запроса и работа с незавершённым поиском
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SEARCH_TEXT, viewModel.state.value?.query.orEmpty())
    }

    override fun onResume() {
        super.onResume()
        viewModel.onScreenResumed()
    }

    override fun onPause() {
        viewModel.onScreenPaused(requireActivity().isFinishing)
        super.onPause()
    }

    override fun onDestroyView() {
        requireView().findViewById<RecyclerView>(R.id.tracksRecyclerView).adapter = null
        requireView().findViewById<RecyclerView>(R.id.historyRecyclerView).adapter = null
        super.onDestroyView()
    }

    companion object {
        private const val SEARCH_TEXT = "SEARCH_TEXT"
    }
}
