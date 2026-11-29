/*
 * Copyright (C) 2026  Shubham Gorai
 * Copyright (C) 2026  Alessandro Siniscalchi
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.rush.shared.ui.viewmodels

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shub39.rush.shared.core.Result
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.interfaces.LyricsPagePreferences
import com.shub39.rush.shared.core.interfaces.RomanizationProvider
import com.shub39.rush.shared.core.interfaces.SongRepository
import com.shub39.rush.shared.ui.errorStringRes
import com.shub39.rush.shared.ui.lyrics.LrcCorrect
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.RomanizedLyrics
import com.shub39.rush.shared.ui.lyrics.readerLyrics
import com.shub39.rush.shared.ui.lyrics.withRomanization
import com.shub39.rush.shared.ui.session.SessionController
import com.shub39.rush.shared.ui.session.SessionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Provided

/** Projects the loaded song, persisted preferences and local state for the lyrics page. */
@KoinViewModel
class LyricsVM(
    private val sessionController: SessionController,
    @Provided private val repo: SongRepository,
    @Provided private val lyricsPrefs: LyricsPagePreferences,
    @Provided private val romanization: RomanizationProvider,
) : ViewModel() {
    private val localUiState = MutableStateFlow(LocalLyricsUiState())
    private val romanized = MutableStateFlow(RomanizedLyrics())

    val state =
        combine(
                sessionController.state,
                lyricsPrefs.getPreferencesFlow(),
                romanized,
                localUiState,
                ::buildState,
            )
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LyricsPageState())

    init {
        observeRomanization()
    }

    fun onAction(action: LyricsPageAction) {
        when (action) {
            is LyricsPageAction.OnCorrectionSearch -> searchCorrections(action.track, action.artist)

            is LyricsPageAction.OnUpdateSongLyrics ->
                viewModelScope.launch {
                    sessionController.correctLyrics(action.id, action.searchResult)
                }

            is LyricsPageAction.UpdateExtractedColors ->
                sessionController.updateExtractedColors(action.url)

            is LyricsPageAction.OnSourceChange -> sessionController.selectSource(action.source)

            is LyricsPageAction.OnChangeSelectedLines ->
                sessionController.setSelectedLines(action.lines)

            is LyricsPageAction.OnFetchGeniusLyrics -> sessionController.refreshGenius(action.id)

            is LyricsPageAction.OnLyricsCorrect ->
                localUiState.update { it.copy(lyricsCorrect = action.show) }

            is LyricsPageAction.OnRomanizationToggle ->
                viewModelScope.launch { lyricsPrefs.updateRomanizationEnabled(action.enabled) }

            is LyricsPageAction.OnChangeLyricsBackground ->
                viewModelScope.launch { lyricsPrefs.updateLyricsBackground(action.background) }

            is LyricsPageAction.OnUpdateColorType ->
                viewModelScope.launch { lyricsPrefs.updateLyricsColor(action.color) }

            is LyricsPageAction.OnUpdatemBackground ->
                viewModelScope.launch { lyricsPrefs.updateCardBackground(action.color) }

            is LyricsPageAction.OnUpdatemContent ->
                viewModelScope.launch { lyricsPrefs.updateCardContent(action.color) }

            is LyricsPageAction.OnAlignmentChange ->
                viewModelScope.launch { lyricsPrefs.updateLyricAlignment(action.alignment) }

            is LyricsPageAction.OnFontSizeChange ->
                viewModelScope.launch { lyricsPrefs.updateFontSize(action.size) }

            is LyricsPageAction.OnLineHeightChange ->
                viewModelScope.launch { lyricsPrefs.updateLineHeight(action.height) }

            is LyricsPageAction.OnLetterSpacingChange ->
                viewModelScope.launch { lyricsPrefs.updateLetterSpacing(action.spacing) }

            LyricsPageAction.OnCustomisationReset -> viewModelScope.launch { lyricsPrefs.reset() }

            is LyricsPageAction.OnFullscreenChange ->
                viewModelScope.launch { lyricsPrefs.setFullScreen(action.pref) }

            is LyricsPageAction.OnMaxLinesChange ->
                viewModelScope.launch { lyricsPrefs.updateMaxLines(action.lines) }

            is LyricsPageAction.OnHideUIToggle ->
                viewModelScope.launch { lyricsPrefs.updateHideUI(action.enabled) }

            is LyricsPageAction.OnFitToScreenToggle ->
                viewModelScope.launch { lyricsPrefs.updateFitToScreen(action.enabled) }
        }
    }

    private fun searchCorrections(track: String, artist: String) {
        viewModelScope.launch {
            // Reset the previous run so stale results/errors never survive a new search
            localUiState.update {
                it.copy(
                    lrcCorrect =
                        it.lrcCorrect.copy(
                            searching = true,
                            error = null,
                            searchResults = emptyList(),
                        )
                )
            }

            when (val result = repo.searchCorrections(track, artist)) {
                is Result.Error ->
                    localUiState.update {
                        it.copy(
                            lrcCorrect = it.lrcCorrect.copy(error = errorStringRes(result.error))
                        )
                    }

                is Result.Success ->
                    localUiState.update {
                        it.copy(
                            lrcCorrect =
                                it.lrcCorrect.copy(
                                    searchResults =
                                        result.data.filter { it.readerLyrics().isNotBlank() }
                                )
                        )
                    }
            }

            localUiState.update { it.copy(lrcCorrect = it.lrcCorrect.copy(searching = false)) }
        }
    }

    private fun buildState(
        session: SessionState,
        prefs: LyricsPrefs,
        romanized: RomanizedLyrics,
        local: LocalLyricsUiState,
    ): LyricsPageState {
        val error = session.error
        val song = session.song?.withRomanization(romanized)

        return LyricsPageState(
            session = session,
            prefs = prefs,
            lyricsState =
                when {
                    session.isLoading -> LyricsState.Fetching(session.loadingLabel)
                    error != null -> LyricsState.LyricsError(error.code, error.debug)
                    song != null -> LyricsState.Loaded(song)
                    else -> LyricsState.Idle
                },
            lrcCorrect = local.lrcCorrect,
            lyricsCorrect = local.lyricsCorrect,
        )
    }

    /**
     * Romanization is derived from the loaded song plus the preference, instead of being written
     * into a copy of the song by hand.
     */
    private fun observeRomanization() {
        viewModelScope.launch(Dispatchers.Default) {
            combine(
                    sessionController.state.map { it.song },
                    lyricsPrefs.getRomanizationEnabledFlow(),
                    ::Pair,
                )
                .distinctUntilChanged()
                .collectLatest { (song, enabled) ->
                    if (!enabled || song == null) {
                        romanized.value = RomanizedLyrics()
                        return@collectLatest
                    }

                    romanized.value = song.toRomanizedLyrics()
                }
        }
    }

    private suspend fun SongUi.toRomanizedLyrics() =
        RomanizedLyrics(
            plain =
                lyrics.associate { entry ->
                    entry.key to (romanization.romanize(entry.value) ?: "")
                },
            genius =
                geniusLyrics?.associate { entry ->
                    entry.key to (romanization.romanize(entry.value) ?: "")
                } ?: emptyMap(),
        )
}

/** Purely local to the lyrics screen; nothing else reads or writes it. */
@Immutable
private data class LocalLyricsUiState(
    val lrcCorrect: LrcCorrect = LrcCorrect(),
    val lyricsCorrect: Boolean = false,
)
