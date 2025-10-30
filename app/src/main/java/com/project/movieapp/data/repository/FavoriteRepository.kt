package com.project.movieapp.data.repository

import com.project.movieapp.data.local.FavoriteMovieDao
import com.project.movieapp.data.local.FavoriteMovieEntity
import com.project.movieapp.data.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(private val dao: FavoriteMovieDao) {
    
    fun getAllFavorites(): Flow<List<Movie>> {
        return dao.getAllFavorites().map { entities ->
            entities.map { it.toMovie() }
        }
    }
    
    fun isFavorite(movieId: Int): Flow<Boolean> {
        return dao.isFavorite(movieId)
    }
    
    suspend fun addToFavorites(movie: Movie) {
        dao.insertFavorite(FavoriteMovieEntity.fromMovie(movie))
    }
    
    suspend fun removeFromFavorites(movieId: Int) {
        dao.deleteFavoriteById(movieId)
    }
    
    suspend fun toggleFavorite(movie: Movie): Boolean {
        val existing = dao.getFavoriteById(movie.id)
        return if (existing != null) {
            dao.deleteFavoriteById(movie.id)
            false
        } else {
            dao.insertFavorite(FavoriteMovieEntity.fromMovie(movie))
            true
        }
    }
    
    fun getFavoritesCount(): Flow<Int> {
        return dao.getFavoritesCount()
    }
}
