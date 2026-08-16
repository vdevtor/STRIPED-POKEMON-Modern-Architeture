package com.vitorthemyth.domain.usecase

import kotlinx.coroutines.flow.Flow

class FlowUseCaseFake(
    private val resultFlow : Flow<String>
) : FlowUseCase<Unit, String>() {
    override fun execute(params: Unit): Flow<String> {
        return resultFlow
    }
}