package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    val state: MutableStateFlow<PassScreenState> = MutableStateFlow(PassScreenState.InitialLoading)
    fun start() {
        if (state.value !is PassScreenState.InitialLoading) return

        scope.launch {
            val result = repository.load()
            result.fold(
                onSuccess = { data ->
                    state.value = PassScreenState.Content(data = data, isRefreshing = false, isOffline = false)
                },
                onFailure = { error ->
                    state.value = PassScreenState.InitialError(message = error.message ?: "Ошибка")
                }
            )
        }
    }

    fun refresh() {
        val currentState = state.value
        if (currentState is PassScreenState.Content && !currentState.isRefreshing) {
            state.value = currentState.copy(isRefreshing = true)
            scope.launch {
                val result = repository.load()
                result.fold(
                    onSuccess = { data ->
                        state.value = PassScreenState.Content(data = data, isRefreshing = false, isOffline = false)
                    },
                    onFailure = {
                        state.value = currentState.copy(isRefreshing = false, isOffline = true)
                    }
                )
            }
        }
    }

    fun retry() {
        if (state.value is PassScreenState.InitialError) {
            state.value = PassScreenState.InitialLoading
            start() // Вызываем start, чтобы заново запустить загрузку
        }
    }
}
