package com.earlixlabs.ebookapp.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.earlixlabs.ebookapp.domain.model.Book
import com.earlixlabs.ebookapp.domain.usecase.GetBooksUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookListState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = false,      // first page / refresh
    val isLoadingMore: Boolean = false,  // next page
    val endReached: Boolean = false,
    val error: String? = null,
)

class BookListViewModel(private val getBooks: GetBooksUseCase) : ViewModel() {

    private val _state = MutableStateFlow(BookListState())
    val state: StateFlow<BookListState> = _state.asStateFlow()

    private var nextPage = 0
    private var job: Job? = null

    init {
        refresh()
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        job?.cancel()
        job = viewModelScope.launch {
            delay(400) // debounce
            load(reset = true)
        }
    }

    fun refresh() {
        job?.cancel()
        job = viewModelScope.launch { load(reset = true) }
    }

    fun loadMore() {
        val s = _state.value
        if (s.isLoading || s.isLoadingMore || s.endReached || s.error != null) return
        job = viewModelScope.launch { load(reset = false) }
    }

    private suspend fun load(reset: Boolean) {
        if (reset) {
            nextPage = 0
            _state.update { it.copy(isLoading = true, isLoadingMore = false, error = null) }
        } else {
            _state.update { it.copy(isLoadingMore = true, error = null) }
        }

        getBooks(_state.value.query, nextPage)
            .onSuccess { page ->
                nextPage = page.page + 1
                _state.update {
                    it.copy(
                        books = if (reset) page.items else it.books + page.items,
                        isLoading = false,
                        isLoadingMore = false,
                        endReached = !page.hasMore,
                    )
                }
            }
            .onFailure { e ->
                _state.update {
                    it.copy(isLoading = false, isLoadingMore = false, error = e.message)
                }
            }
    }
}
