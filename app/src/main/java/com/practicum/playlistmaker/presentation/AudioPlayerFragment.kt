package com.practicum.playlistmaker.presentation

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.constraintlayout.widget.Group
import com.bumptech.glide.Glide
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.models.PlayerState
import com.practicum.playlistmaker.domain.models.Track
import com.practicum.playlistmaker.presentation.model.TrackParcel
import com.practicum.playlistmaker.presentation.state.PlayerScreenState
import com.practicum.playlistmaker.presentation.util.TrackCoverFormatter
import com.practicum.playlistmaker.presentation.util.TrackDurationFormatter
import com.practicum.playlistmaker.presentation.util.TrackReleaseYearFormatter
import com.practicum.playlistmaker.presentation.viewmodel.AudioPlayerViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class AudioPlayerFragment : Fragment(R.layout.fragment_audio_player) {

    // 1. Данные выбранного трека
    private val currentTrack: Track? by lazy {
        arguments?.let { args ->
            BundleCompat.getParcelable(args, EXTRA_TRACK, TrackParcel::class.java)?.toDomain()
        }
    }

    // 1.1. Управление плеером через ViewModel
    private val viewModel: AudioPlayerViewModel by viewModel {
        parametersOf(requireNotNull(currentTrack))
    }
    // 2. Создание экрана
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 2.1. Проверка аргумента перед созданием ViewModel
        if (currentTrack == null) {
            findNavController().popBackStack()
            return
        }

        // 2.2. Настройка экрана
        setupBackButton(view)

        // 2.4. Отображение данных трека
        showTrackCover(view)
        showTrackInfo(view)
        showTrackDuration(view)
        showTrackAlbum(view)
        showTrackReleaseYear(view)
        showTrackGenre(view)
        showTrackCountry(view)
        val progressTime = setupProgressTime(view)
        val playButton = setupPlayButton(view)

        // 2.5. Подписка на состояние плеера
        viewModel.state.observe(viewLifecycleOwner) { state ->
            render(state, playButton, progressTime)
        }
    }

    // 4. Обработка кнопки «Назад»
    private fun setupBackButton(view: View) {
        val backButton = view.findViewById<View>(R.id.backButton)

        backButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    // 5. Отображение данных трека
    // 5.1. Загрузка обложки
    private fun showTrackCover(view: View) {
        val playerCover = view.findViewById<ImageView>(R.id.playerCover)

        Glide.with(playerCover)
            .load(TrackCoverFormatter.format(currentTrack?.artworkUrl100))
            .placeholder(R.drawable.ic_track_placeholder)
            .error(R.drawable.ic_track_placeholder)
            .fallback(R.drawable.ic_track_placeholder)
            .centerCrop()
            .into(playerCover)
    }

    // 5.2. Название трека и исполнитель
    private fun showTrackInfo(view: View) {
        val playerTrackName = view.findViewById<TextView>(R.id.playerTrackName)
        val playerArtistName = view.findViewById<TextView>(R.id.playerArtistName)

        playerTrackName.text = currentTrack?.trackName
            ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.track_unknown_name)

        playerArtistName.text = currentTrack?.artistName
            ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.track_unknown_artist)
    }

    // 5.3. Продолжительность трека
    private fun showTrackDuration(view: View) {
        val playerDurationValue = view.findViewById<TextView>(R.id.playerDurationValue)

        playerDurationValue.text =
            TrackDurationFormatter.format(currentTrack?.trackTimeMillis)
    }

    // 5.4. Альбом
    private fun showTrackAlbum(view: View) {
        val playerAlbumValue = view.findViewById<TextView>(R.id.playerAlbumValue)
        val playerAlbumGroup = view.findViewById<Group>(R.id.playerAlbumGroup)

        val albumName = currentTrack?.collectionName
            ?.takeIf { it.isNotBlank() }

        if (albumName != null) {
            playerAlbumValue.text = albumName
            playerAlbumGroup.visibility = View.VISIBLE
        } else {
            playerAlbumGroup.visibility = View.GONE
        }
    }

    // 5.5. Год релиза
    private fun showTrackReleaseYear(view: View) {
        val playerYearValue = view.findViewById<TextView>(R.id.playerYearValue)
        val playerYearGroup = view.findViewById<Group>(R.id.playerYearGroup)

        val releaseYear = TrackReleaseYearFormatter.format(
            currentTrack?.releaseDate
        )

        if (releaseYear != null) {
            playerYearValue.text = releaseYear
            playerYearGroup.visibility = View.VISIBLE
        } else {
            playerYearGroup.visibility = View.GONE
        }
    }

    // 5.6. Жанр
    private fun showTrackGenre(view: View) {
        val playerGenreValue = view.findViewById<TextView>(R.id.playerGenreValue)

        playerGenreValue.text = currentTrack?.primaryGenreName
            ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.player_unknown_value)
    }

    // 5.7. Страна
    private fun showTrackCountry(view: View) {
        val playerCountryValue = view.findViewById<TextView>(R.id.playerCountryValue)

        playerCountryValue.text = currentTrack?.country
            ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.player_unknown_value)
    }


    // 5.8. Отображение состояния аудиоплеера из LiveData
    private fun render(state: PlayerScreenState, playButton: ImageButton, progressTime: TextView) {

        val playback = state.playback

        // 5.8.1. Текущее состояние воспроизведения
        val playerState = playback.state

        // 5.8.2. Доступность кнопки воспроизведения
        playButton.isEnabled = when (playerState) {
            PlayerState.PREPARED,
            PlayerState.PLAYING,
            PlayerState.PAUSED,
            PlayerState.COMPLETED -> true

            else -> false
        }

        // 5.8.3. Обновление изображения Play/Pause
        updatePlayButton(playButton, playerState == PlayerState.PLAYING)

        // 5.8.4. Обновление времени воспроизведения
        progressTime.text = TrackDurationFormatter.format(
            when (playerState) {
                PlayerState.IDLE,
                PlayerState.COMPLETED,
                PlayerState.ERROR,
                PlayerState.RELEASED -> 0L

                else -> playback.positionMillis
            }
        )
    }

    // 5.9. Настройка кнопки воспроизведения
    private fun setupPlayButton(view: View): ImageButton {
        val playButton = view.findViewById<ImageButton>(R.id.playerPlayButton)
        playButton.isEnabled = false

        playButton.setOnClickListener {
            viewModel.onPlaybackClicked()
        }

        updatePlayButton(playButton, false)
        return playButton
    }

    // 5.11. Обновление изображения кнопки
    private fun updatePlayButton(playButton: ImageButton, isPlaying: Boolean) {

        playButton.setImageResource(
            if (isPlaying) {
                R.drawable.ic_player_pause
            } else {
                R.drawable.ic_player_play
            }
        )

        playButton.contentDescription = getString(
            if (isPlaying) {
                R.string.player_pause
            } else {
                R.string.player_play
            }
        )
    }

    // 5.12. Настройка отображения прогресса
    private fun setupProgressTime(view: View): TextView {
        val progressTime = view.findViewById<TextView>(R.id.playerProgressTime)
        progressTime.text = TrackDurationFormatter.format(0L)
        return progressTime
    }

    // 5.16. Приостановка при уходе приложения в фон
    override fun onPause() {
        if (currentTrack != null) {
            viewModel.onScreenPaused()
        }
        super.onPause()
    }

    // 5.17. Возобновление работы аудиоплеера
    override fun onResume() {
        super.onResume()
        if (currentTrack != null) {
            viewModel.onScreenResumed()
        }
    }
    // 6. Передача выбранного трека в аргументах фрагмента
    companion object {
        private const val EXTRA_TRACK = "extra_track"

        fun createArgs(track: Track): Bundle {
            return Bundle().apply {
                putParcelable(EXTRA_TRACK, TrackParcel.fromDomain(track))
            }
        }
    }
}
