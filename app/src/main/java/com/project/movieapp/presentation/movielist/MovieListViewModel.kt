package com.project.movieapp.presentation.movielist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.project.movieapp.data.local.AppDatabase
import com.project.movieapp.data.model.Movie
import com.project.movieapp.data.repository.FavoriteRepository
import com.project.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MovieListState(
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = true,
    val favoriteIds: Set<Int> = emptySet()
)

class MovieListViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = MovieRepository()
    private val favoriteRepository = FavoriteRepository(
        AppDatabase.getDatabase(application).favoriteMovieDao()
    )
    
    private val _state = MutableStateFlow(MovieListState())
    val state: StateFlow<MovieListState> = _state.asStateFlow()
    
    init {
        loadMovies()
        observeFavorites()
    }
    
    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { favorites ->
                _state.value = _state.value.copy(
                    favoriteIds = favorites.map { it.id }.toSet()
                )
            }
        }
    }
    
    suspend fun toggleFavorite(movie: Movie) {
        favoriteRepository.toggleFavorite(movie)
    }
    
    fun loadMovies() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            repository.getPopularMovies(page = 1).fold(
                onSuccess = { movies ->
                    _state.value = _state.value.copy(
                        movies = movies,
                        isLoading = false,
                        error = null,
                        currentPage = 1,
                        canLoadMore = true
                    )
                },
                onFailure = { exception ->
                    val errorMessage = when {
                        exception.message?.contains("Unable to resolve host") == true -> 
                            "No internet connection"
                        exception.message?.contains("timeout") == true -> 
                            "Request timeout. Please try again"
                        exception.message?.contains("401") == true -> 
                            "API authentication error"
                        else -> "Error: ${exception.message}"
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
            )
        }
    }
    
    fun loadNextPage() {
        if (_state.value.isLoadingMore || !_state.value.canLoadMore) return
        
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoadingMore = true)
            
            val nextPage = _state.value.currentPage + 1
            
            repository.getPopularMovies(page = nextPage).fold(
                onSuccess = { newMovies ->
                    _state.value = _state.value.copy(
                        movies = _state.value.movies + newMovies,
                        isLoadingMore = false,
                        currentPage = nextPage,
                        canLoadMore = newMovies.isNotEmpty()
                    )
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(
                        isLoadingMore = false,
                        error = "Failed to load more movies"
                    )
                }
            )
        }
    }
}
