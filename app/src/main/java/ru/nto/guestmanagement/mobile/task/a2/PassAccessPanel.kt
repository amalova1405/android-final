package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.statusColor
import ru.nto.guestmanagement.mobile.R

/** A2. Метка статуса и QR-код (или заглушка «QR-код недоступен»). */
@Composable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    // 1. Получаем текущее время из TimeProvider и считаем статус
    val now = timeProvider.now()
    val status = calculatePassStatus(data.pass, data.scans, now)

// 2. Настраиваем текст и цвет для каждого статуса
    val statusText = when (status) {
        PassStatus.BLOCKED -> "Заблокирован"
        PassStatus.NOT_STARTED -> "Ещё не действует"
        PassStatus.EXPIRED -> "Истёк"
        PassStatus.EXHAUSTED -> "Лимит проходов исчерпан"
        PassStatus.ACTIVE -> "Активен"
    }

    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        // Сначала вычисляем нужный цвет
        val statusColorValue = when (status) {
            PassStatus.BLOCKED -> androidx.compose.ui.res.colorResource(R.color.status_blocked)
            PassStatus.NOT_STARTED -> androidx.compose.ui.res.colorResource(R.color.status_not_started)
            PassStatus.EXPIRED -> androidx.compose.ui.res.colorResource(R.color.status_expired)
            PassStatus.EXHAUSTED -> androidx.compose.ui.res.colorResource(R.color.status_exhausted)
            PassStatus.ACTIVE -> androidx.compose.ui.res.colorResource(R.color.status_active)
        }

        // Теперь выводим текст и передаем в модификатор уже готовый цвет
        androidx.compose.material3.Text(
            text = statusText,
            modifier = Modifier.statusColor(statusColorValue)
        )


        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // 3. Показываем QR-код, если пропуск АКТИВЕН
        if (status == PassStatus.ACTIVE) {
            PassQr(content = data.pass.qrCode, modifier = Modifier.testTag("pass_qr"))
        } else {
            // Если не активен - показываем заглушку
            androidx.compose.material3.Text(
                text = "QR-код недоступен",
                modifier = Modifier.testTag("pass_qr_hidden")
            )
        }
    }
}
