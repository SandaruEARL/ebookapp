package com.earlixlabs.ebookapp.presentation.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.earlixlabs.ebookapp.data.epub.EpubLoader
import com.earlixlabs.ebookapp.presentation.navigation.Routes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ReaderState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val chapters: List<File> = emptyList(),
    val index: Int = 0,
)

class ReaderViewModel(
    private val loader: EpubLoader,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val id: Long = checkNotNull(savedStateHandle[Routes.ARG_ID])

    private val _state = MutableStateFlow(ReaderState())
    val state: StateFlow<ReaderState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { ReaderState(isLoading = true) }
        viewModelScope.launch {
            try {
                val book = loader.load(id)
                _state.update { ReaderState(isLoading = false, chapters = book.chapters) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { ReaderState(isLoading = false, error = e.message ?: "Could not open book") }
            }
        }
    }

    fun next() = goTo(_state.value.index + 1)
    fun prev() = goTo(_state.value.index - 1)

    fun goTo(i: Int) = _state.update {
        if (i in it.chapters.indices) it.copy(index = i) else it
    }
}
