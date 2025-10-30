package com.project.movieapp.navigation

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.project.movieapp.presentation.favorites.FavoritesScreen
import com.project.movieapp.presentation.moviedetail.MovieDetailScreen
import com.project.movieapp.presentation.movielist.MovieListScreen
import com.project.movieapp.presentation.movielist.MovieListViewModel
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider

@Composable
fun AppNavigation(
    navController: NavHostController
) {
    val context = LocalContext.current
    val viewModel: MovieListViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            context.applicationContext as Application
        )
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }
    
    val scope = rememberCoroutineScope()
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { 
                            it.route == item.route 
                        } == true
                        
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { 
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.labelMedium
                                ) 
                            },
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.MovieList.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.MovieList.route) {
                MovieListScreen(
                    viewModel = viewModel,
                    onMovieClick = { movie ->
                        navController.navigate(Screen.MovieDetail.createRoute(movie.id))
                    },
                    onFavoriteClick = { movie ->
                        scope.launch {
                            viewModel.toggleFavorite(movie)
                        }
                    }
                )
            }
            
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    onMovieClick = { movie ->
                        navController.navigate(Screen.MovieDetail.createRoute(movie.id))
                    }
                )
            }
            
            composable(
                route = Screen.MovieDetail.route,
                arguments = listOf(
                    navArgument("movieId") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getInt("movieId") ?: return@composable
                val movie = viewModel.state.value.movies.find { it.id == movieId }
                
                if (movie != null) {
                    MovieDetailScreen(
                        movie = movie,
                        onBackClick = { navController.navigateUp() }
                    )
                }
            }
        }
    }
}
