package ru.nto.guestmanagement.mobile.task.a3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.nto.guestmanagement.mobile.model.PassScreenState

/** A3. Индикатор загрузки, ошибка с кнопкой «Повторить», кнопка «Обновить», надпись «Нет связи». */
@Composable
fun PassLoadControls(
    state: PassScreenState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
// 1. Идет загрузка (первый запуск)
        is PassScreenState.InitialLoading -> {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = modifier
            )
        }

                // 2. Ошибка загрузки
                is PassScreenState.InitialError -> {
            androidx.compose.foundation.layout.Column(
                modifier = modifier,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                androidx.compose.material3.Text(text = state.message)
                androidx.compose.material3.Button(onClick = onRetry) {
                    androidx.compose.material3.Text(text = "Повторить")
                }
            }
        }

        // 3. Данные загружены
        is PassScreenState.Content -> {
            androidx.compose.foundation.layout.Column(
                modifier = modifier,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                if (state.isRefreshing) {
                    androidx.compose.material3.CircularProgressIndicator()
                } else {
                    androidx.compose.material3.Button(onClick = onRefresh) {
                        androidx.compose.material3.Text(text = "Обновить")
                    }
                }

                if (state.isOffline) {
                    androidx.compose.material3.Text(
                        text = "Нет связи",
                        color = androidx.compose.ui.graphics.Color.Red
                    )
                }
            }
        }
    }
}
