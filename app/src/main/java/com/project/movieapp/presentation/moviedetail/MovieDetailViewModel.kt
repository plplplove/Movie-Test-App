package com.project.movieapp.presentation.moviedetail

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

class MovieDetailViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val favoriteRepository = FavoriteRepository(database.favoriteMovieDao())
    
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()
    
    fun checkIfFavorite(movieId: Int) {
        viewModelScope.launch {
            favoriteRepository.isFavorite(movieId).collect { isFav ->
                _isFavorite.value = isFav
            }
        }
    }
    
    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            val newState = favoriteRepository.toggleFavorite(movie)
            _isFavorite.value = newState
        }
    }
}
