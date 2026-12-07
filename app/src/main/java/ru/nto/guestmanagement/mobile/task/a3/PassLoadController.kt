package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.model.PassData

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState =
        MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)

    val state: StateFlow<PassScreenState> = mutableState

    private var hasStarted = false
    private var isRequestInProgress = false

    fun start() {
        if (hasStarted || isRequestInProgress) return
        if (mutableState.value != PassScreenState.InitialLoading) return

        hasStarted = true
        loadInitially()
    }

    fun retry() {
        if (isRequestInProgress) return
        if (mutableState.value !is PassScreenState.InitialError) return

        mutableState.value = PassScreenState.InitialLoading
        loadInitially()
    }

    fun refresh() {
        if (isRequestInProgress) return

        val previousContent =
            mutableState.value as? PassScreenState.Content ?: return

        if (previousContent.isRefreshing) return

        isRequestInProgress = true
        mutableState.value = previousContent.copy(isRefreshing = true)

        scope.launch {
            try {
                val result = loadPass()

                mutableState.value = result.fold(
                    onSuccess = { data ->
                        PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false
                        )
                    },
                    onFailure = {
                        previousContent.copy(
                            isRefreshing = false,
                            isOffline = true
                        )
                    }
                )
            } finally {
                isRequestInProgress = false
            }
        }
    }

    private fun loadInitially() {
        isRequestInProgress = true

        scope.launch {
            try {
                val result = loadPass()

                mutableState.value = result.fold(
                    onSuccess = { data ->
                        PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false
                        )
                    },
                    onFailure = { error ->
                        PassScreenState.InitialError(
                            error.message
                                ?.takeIf { it.isNotBlank() }
                                ?: "Не удалось загрузить пропуск"
                        )
                    }
                )
            } finally {
                isRequestInProgress = false
            }
        }
    }

    private suspend fun loadPass(): Result<PassData> {
        return try {
            repository.load()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
    }
}
