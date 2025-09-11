package com.example.spacextestapp.domain.usecase

import com.example.spacextestapp.domain.LaunchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFavoriteIdsUseCase @Inject constructor(
    private val repo: LaunchRepository
) {
    operator fun invoke(): Flow<Result<Set<String>>> = repo.observeFavoriteIds()
}