package com.example.spacextestapp.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalFavoritesDataSource @Inject constructor(
    private val dao: FavoritesDao
) {
    fun observeFavoriteIds(): Flow<Set<String>> =
        dao.observeIds().map { it.toSet() }

    suspend fun setFavorite(id: String, isFavorite: Boolean) {
        if (isFavorite) dao.upsert(FavoriteEntity(id))
        else dao.delete(id)
    }

    suspend fun allIds(): Set<String> = dao.all().map { it.launchId }.toSet()

    suspend fun isFavorite(id: String): Boolean = dao.isFavorite(id)
}