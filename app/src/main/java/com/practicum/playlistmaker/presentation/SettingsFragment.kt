package com.practicum.playlistmaker.presentation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.state.SettingsAction
import com.practicum.playlistmaker.presentation.state.SettingsScreenState
import com.practicum.playlistmaker.presentation.viewmodel.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment(R.layout.fragment_settings) {
    // 1. ViewModel экрана настроек
    private val viewModel: SettingsViewModel by viewModel()

    // 1.1. Защита от повторной обработки
    private var isRenderingTheme = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 2. Получение переключателя темы
        val darkThemeSwitch = view.findViewById<SwitchMaterial>(R.id.darkThemeSwitch)

        // 2.1. Отключение автоматического восстановления состояния View
        darkThemeSwitch.isSaveEnabled = false

        // 2.2. Передача выбора пользователя во ViewModel
        darkThemeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!isRenderingTheme) {
                viewModel.onThemeChanged(isChecked)
            }
        }

        val shareAppRow = view.findViewById<View>(R.id.shareAppRow)

        shareAppRow.setOnClickListener {
            viewModel.onShareClicked()
        }

        val supportRow = view.findViewById<View>(R.id.supportRow)

        supportRow.setOnClickListener {
            viewModel.onSupportClicked()
        }

        val userAgreementRow = view.findViewById<View>(R.id.userAgreementRow)

        userAgreementRow.setOnClickListener {
            viewModel.onAgreementClicked()
        }

        // 2.3. Подписка на состояние экрана настроек
        viewModel.state.observe(viewLifecycleOwner) { state ->
            render(state, darkThemeSwitch)
        }
    }

    // 2.4. Отображение состояния, полученного из ViewModel
    private fun render(state: SettingsScreenState, darkThemeSwitch: SwitchMaterial) {

        // 2.4.1. Определение системной темы
        val systemDark = resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

        // 2.4.2. Обновление переключателя без повторного сохранения
        isRenderingTheme = true
        darkThemeSwitch.isChecked = state.darkTheme ?: systemDark
        isRenderingTheme = false

        // 2.4.3. Применение выбранной темы
        val mode = when (state.darkTheme) {
            true -> AppCompatDelegate.MODE_NIGHT_YES
            false -> AppCompatDelegate.MODE_NIGHT_NO
            null -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }

        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        // 2.4.4. Выполнение внешнего действия
        state.pendingAction?.let { action ->
            viewModel.onExternalActionHandled()
            openExternalAction(action)
        }
    }

    // 2.5. Открытие внешних приложений
    private fun openExternalAction(action: SettingsAction) {

        when (action) {

            // 2.5.1. Поделиться приложением
            is SettingsAction.Share -> {
                val shareIntent = Intent(Intent.ACTION_SEND)

                shareIntent.type = "text/plain"
                shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    action.appLink
                )

                startExternalActivity(Intent.createChooser(shareIntent, null))
            }

            // 2.5.2. Написать в поддержку
            is SettingsAction.Support -> {
                val sharingData = action.data

                // Создание Intent для электронной почты
                val supportIntent = Intent(Intent.ACTION_SENDTO)

                supportIntent.data =
                    "mailto:${sharingData.supportEmail}".toUri()

                supportIntent.putExtra(
                    Intent.EXTRA_SUBJECT,
                    sharingData.supportSubject
                )

                supportIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    sharingData.supportBody
                )

                // Открытие почтового приложения
                startExternalActivity(supportIntent)
            }

            // 2.5.3. Пользовательское соглашение
            is SettingsAction.Agreement -> {
                val agreementIntent = Intent(
                    Intent.ACTION_VIEW,
                    action.url.toUri()
                )

                startExternalActivity(agreementIntent)
            }
        }
    }

    // 3. Безопасное открытие внешнего приложения
    private fun startExternalActivity(intent: Intent) {
        try {
            startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                R.string.external_app_not_found,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
