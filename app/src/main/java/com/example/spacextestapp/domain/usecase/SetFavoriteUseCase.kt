package com.example.spacextestapp.domain.usecase

import com.example.spacextestapp.domain.LaunchRepository
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val repo: LaunchRepository
) {
    suspend operator fun invoke(id: String, isFavorite: Boolean) = repo.setFavorite(id, isFavorite)
}