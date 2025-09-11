package com.example.spacextestapp.domain.usecase


import com.example.spacextestapp.domain.Launch
import com.example.spacextestapp.domain.LaunchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePastLaunchesUseCase @Inject constructor(
    private val repo: LaunchRepository
) {
    operator fun invoke(): Flow<Result<List<Launch>>> = repo.observePastLaunches()
}