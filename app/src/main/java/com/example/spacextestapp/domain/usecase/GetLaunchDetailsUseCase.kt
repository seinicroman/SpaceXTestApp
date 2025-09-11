package com.example.spacextestapp.domain.usecase


import com.example.spacextestapp.domain.LaunchDetails
import com.example.spacextestapp.domain.LaunchRepository
import javax.inject.Inject

class GetLaunchDetailsUseCase @Inject constructor(
    private val repo: LaunchRepository
) {
    suspend operator fun invoke(id: String): Result<LaunchDetails> = repo.getLaunchDetails(id)
}