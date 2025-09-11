package com.example.spacextestapp.domain

import kotlinx.coroutines.flow.Flow

interface LaunchRepository {

    fun observePastLaunches(): Flow<Result<List<Launch>>>

    suspend fun getLaunchDetails(launchId: String): Result<LaunchDetails>

    suspend fun setFavorite(launchId: String, isFavorite: Boolean): Result<Unit>

    fun observeFavoriteIds(): Flow<Result<Set<String>>>
}

fun <T> err(error: AppError): Result<T> = Result.failure(RuntimeException(error.message, error.cause))