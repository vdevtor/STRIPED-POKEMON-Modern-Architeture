package com.vitorthemyth.data.repository

import com.vitorthemyth.data.mapper.toDomain
import com.vitorthemyth.data.remote.datasource.PokemonRemoteDataSource
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

internal class PokemonRepositoryImp(
    private val remoteDataSource: PokemonRemoteDataSource
) : PokemonRepository {
    override fun observePokemonPage(
        offset: Int,
        limit: Int
    ): Flow<PokemonPage> {
        return flow {
            val response  = remoteDataSource.getPokemonPage(
                offset = offset,
                limit = limit
            )

            emit(
                response.toDomain(
                    currentOffset = offset,
                    limit = limit
                )
            )
        }
    }
}

// we emit flow here cause if we decide to add room here it will emit many times
//without changing the domain contract
//we don't need dispatcher que retrofit already deals with it asynchronously