package com.example.spacextestapp.domain

import com.example.spacextestapp.db.LocalFavoritesDataSource
import com.example.spacextestapp.domain.mapper.toDomain
import com.example.spacextestapp.network.RemoteDataSource
import com.example.spacextestapp.network.http.NetworkResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LaunchRepositoryImpl @Inject constructor(
    private val remote: RemoteDataSource,
    private val localFavs: LocalFavoritesDataSource,
    @IoDispatcher private val io: CoroutineDispatcher
) : LaunchRepository {

    private val launchesCache = MutableStateFlow<List<Launch>?>(null)

    override fun observePastLaunches(): Flow<Result<List<Launch>>> {
        val remoteFlow: Flow<Result<List<Launch>>> = flow {
            if (launchesCache.value == null) {
                when (val res = remote.launches()) {
                    is NetworkResult.Success -> {
                        val favIds = localFavs.allIds()
                        val mapped = res.data
                            .filter { !it.upcoming }
                            .sortedByDescending { it.dateUtc }.map {
                                it.toDomain(isFavorite = it.id in favIds)
                            }
                        launchesCache.value = mapped
                        emit(Result.success(mapped))
                    }

                    is NetworkResult.Empty -> {
                        launchesCache.value = emptyList()
                        emit(Result.success(emptyList()))
                    }

                    is NetworkResult.HttpFailure ->
                        emit(Result.failure(RuntimeException("HTTP ${res.code}: ${res.error?.readable ?: "error"}")))

                    is NetworkResult.NetworkFailure ->
                        emit(Result.failure(res.throwable))
                }
            } else {
                emit(Result.success(launchesCache.value!!))
            }
        }

        return combine(
            remoteFlow,
            localFavs.observeFavoriteIds().map { Result.success(it) }
                .onStart { emit(Result.success(emptySet())) }
        ) { listRes, favRes ->
            val list = listRes.getOrNull()
            val favs = favRes.getOrNull()
            if (list != null && favs != null) {
                val updated = list.map { it.copy(isFavorite = it.id in favs) }
                launchesCache.value = updated
                Result.success(updated)
            } else {
                listRes.fold(
                    onSuccess = { favRes.map { _ -> it } },
                    onFailure = { Result.failure(it) }
                )
            }
        }.flowOn(io)
    }

    override suspend fun getLaunchDetails(launchId: String): Result<LaunchDetails> =
        withContext(io) {
            val baseLaunch: Launch? =
                launchesCache.value?.firstOrNull { it.id == launchId } ?: run {
                    when (val res = remote.launches()) {
                        is NetworkResult.Success -> {
                            val favIds = localFavs.allIds()
                            val mapped = res.data
                                .filter { !it.upcoming }
                                .sortedByDescending { it.dateUtc }
                                .map { it.toDomain(isFavorite = it.id in favIds) }
                            launchesCache.value = mapped
                            mapped.firstOrNull { it.id == launchId }
                        }

                        is NetworkResult.Empty -> null
                        is NetworkResult.HttpFailure -> return@withContext Result.failure(
                            RuntimeException("HTTP ${res.code}: ${res.error?.readable ?: "error"}")
                        )

                        is NetworkResult.NetworkFailure -> return@withContext Result.failure(res.throwable)
                    }
                }

            if (baseLaunch == null) return@withContext Result.failure(NoSuchElementException("Launch not found"))

            val detailsRes = remote.launches()
            val dto = when (detailsRes) {
                is NetworkResult.Success -> detailsRes.data.firstOrNull { it.id == launchId }
                is NetworkResult.Empty -> null
                is NetworkResult.HttpFailure -> return@withContext Result.failure(
                    RuntimeException("HTTP ${detailsRes.code}: ${detailsRes.error?.readable ?: "error"}")
                )

                is NetworkResult.NetworkFailure -> return@withContext Result.failure(detailsRes.throwable)
            } ?: return@withContext Result.failure(NoSuchElementException("Launch not found"))

            val rocketName: String? = dto.rocket?.let { rid ->
                when (val r = remote.rocket(rid)) {
                    is NetworkResult.Success -> r.data.name
                    else -> null
                }
            }

            val payloadMass: Double = dto.payloads.sumOf { pid ->
                when (val p = remote.payload(pid)) {
                    is NetworkResult.Success -> p.data.massKg ?: 0.0
                    else -> 0.0
                }
            }

            Result.success(
                LaunchDetails(
                    launch = baseLaunch,
                    rocketName = rocketName,
                    payloadMassKg = payloadMass
                )
            )
        }

    override suspend fun setFavorite(launchId: String, isFavorite: Boolean): Result<Unit> =
        withContext(io) {
            runCatching {
                localFavs.setFavorite(launchId, isFavorite)
                launchesCache.update { list -> list?.map { if (it.id == launchId) it.copy(isFavorite = isFavorite) else it } }
            }
        }

    override fun observeFavoriteIds(): Flow<Result<Set<String>>> =
        localFavs.observeFavoriteIds().map { Result.success(it) }.flowOn(io)
}