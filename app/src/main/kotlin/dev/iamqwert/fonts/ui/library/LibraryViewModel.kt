package dev.iamqwert.fonts.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.repository.LibraryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val libraryRepository: LibraryRepository,
    val typefaceCache: TypefaceCache,
) : ViewModel() {

    val state: StateFlow<LibraryState> = libraryRepository.libraryState.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LibraryState(),
    )

    fun removeFavoriteFont(familyName: String) {
        viewModelScope.launch {
            libraryRepository.removeFavoriteFont(familyName)
        }
    }

    fun removeFavoriteIcon(name: String, style: SymbolStyle) {
        viewModelScope.launch {
            libraryRepository.removeFavoriteIcon(name, style)
        }
    }

    fun removeHistoryEntry(uniqueId: String) {
        viewModelScope.launch {
            libraryRepository.removeHistoryEntry(uniqueId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            libraryRepository.clearHistory()
        }
    }

    fun clearFavorites() {
        viewModelScope.launch {
            libraryRepository.clearFavorites()
        }
    }

    class Factory(
        private val libraryRepository: LibraryRepository,
        private val typefaceCache: TypefaceCache,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(libraryRepository, typefaceCache) as T
        }
    }
}
