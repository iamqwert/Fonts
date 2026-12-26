package dev.iamqwert.fonts.ui.bag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.repository.BagRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BagViewModel(
    private val bagRepository: BagRepository,
    val typefaceCache: TypefaceCache,
) : ViewModel() {
    val bagState: StateFlow<SelectionBagState> = bagRepository.bagState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SelectionBagState())

    fun removeFont(family: String) {
        viewModelScope.launch { bagRepository.removeFont(family) }
    }

    fun removeFontVariant(family: String, variant: String) {
        viewModelScope.launch { bagRepository.removeFontVariant(family, variant) }
    }

    fun removeIcon(name: String, style: SymbolStyle) {
        viewModelScope.launch { bagRepository.removeIcon(name, style) }
    }

    fun clearAll() {
        viewModelScope.launch { bagRepository.clearAll() }
    }

    class Factory(
        private val bagRepository: BagRepository,
        private val typefaceCache: TypefaceCache,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BagViewModel(bagRepository, typefaceCache) as T
        }
    }
}
