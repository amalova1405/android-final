package ru.nto.guestmanagement.mobile.task.a3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.nto.guestmanagement.mobile.model.PassScreenState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * A3. Индикатор загрузки, ошибка с кнопкой «Повторить»,
 * кнопка «Обновить», надпись «Нет связи».
 */
@Composable
fun PassLoadControls(
    state: PassScreenState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        when (state) {
            PassScreenState.InitialLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.testTag("pass_loading")
                )
            }

            is PassScreenState.InitialError -> {
                Text(
                    text = state.message,
                    modifier = Modifier.testTag("pass_error")
                )

                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag("pass_retry")
                ) {
                    Text("Повторить")
                }
            }

            is PassScreenState.Content -> {
                if (state.isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.testTag("pass_loading")
                    )

                    Button(
                        onClick = onRefresh,
                        enabled = false,
                        modifier = Modifier.testTag("pass_refresh")
                    ) {
                        Text("Обновить")
                    }
                } else {
                    Button(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("pass_refresh")
                    ) {
                        Text("Обновить")
                    }

                    if (state.isOffline) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Нет связи",
                            modifier = Modifier.testTag("pass_offline")
                        )
                    }
                }
            }
        }
    }
}
