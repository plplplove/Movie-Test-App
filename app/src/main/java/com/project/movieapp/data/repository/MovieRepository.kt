package com.project.movieapp.data.repository

import android.util.Log
import com.project.movieapp.BuildConfig
import com.project.movieapp.data.model.Movie
import com.project.movieapp.data.remote.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MovieRepository {
    
    private val api = RetrofitInstance.api
    private val apiKey = BuildConfig.TMDB_API_KEY
    
    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getPopularMovies(apiKey = apiKey, page = page)
                Result.success(response.results)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getTopRatedMovies(page: Int = 1): Result<List<Movie>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getTopRatedMovies(apiKey = apiKey, page = page)
                Result.success(response.results)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
