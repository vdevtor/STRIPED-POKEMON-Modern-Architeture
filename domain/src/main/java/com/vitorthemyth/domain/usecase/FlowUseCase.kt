package com.vitorthemyth.domain.usecase

import com.vitorthemyth.domain.result.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

abstract class FlowUseCase<P, R> {

    operator fun invoke(params: P): Flow<Resource<R>> {
        return execute(params)
            .map<R, Resource<R>> { data ->
                Resource.Success(data)
            }
            .onStart {
                emit(Resource.Loading)
            }
            .catch { throwable ->
                emit(Resource.Error(throwable))
            }
    }
    protected abstract fun execute(params: P): Flow<R>
}