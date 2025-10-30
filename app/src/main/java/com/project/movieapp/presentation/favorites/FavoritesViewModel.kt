package com.project.movieapp.presentation.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.project.movieapp.data.local.AppDatabase
import com.project.movieapp.data.model.Movie
import com.project.movieapp.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoritesState(
    val favorites: List<Movie> = emptyList(),
    val isLoading: Boolean = false
)

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val favoriteRepository = FavoriteRepository(database.favoriteMovieDao())
    
    private val _state = MutableStateFlow(FavoritesState())
    val state: StateFlow<FavoritesState> = _state.asStateFlow()
    
    init {
        loadFavorites()
    }
    
    private fun loadFavorites() {
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { movies ->
                _state.value = _state.value.copy(
                    favorites = movies,
                    isLoading = false
                )
            }
        }
    }
    
    fun removeFromFavorites(movieId: Int) {
        viewModelScope.launch {
            favoriteRepository.removeFromFavorites(movieId)
        }
    }
}
