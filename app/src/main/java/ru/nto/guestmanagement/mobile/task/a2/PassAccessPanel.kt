package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.statusColor

/** A2. Метка статуса и QR-код (или заглушка «QR-код недоступен»). */
@Composable
fun PassAccessPanel(
    data: PassData,
    timeProvider: TimeProvider,
    modifier: Modifier = Modifier
) {
    val now = timeProvider.now()

    val status = calculatePassStatus(
        pass = data.pass,
        scans = data.scans,
        now = now
    )

    val statusText = when (status) {
        PassStatus.ACTIVE -> "Активен"
        PassStatus.NOT_STARTED -> "Ещё не действует"
        PassStatus.EXPIRED -> "Истёк"
        PassStatus.EXHAUSTED -> "Лимит проходов исчерпан"
        PassStatus.BLOCKED -> "Заблокирован"
    }

    val statusTint = colorResource(
        id = when (status) {
            PassStatus.ACTIVE -> R.color.status_active
            PassStatus.NOT_STARTED -> R.color.status_not_started
            PassStatus.EXPIRED -> R.color.status_expired
            PassStatus.EXHAUSTED -> R.color.status_exhausted
            PassStatus.BLOCKED -> R.color.status_blocked
        }
    )

    Column(modifier = modifier) {
        Text(
            text = statusText,
            modifier = Modifier
                .statusColor(statusTint)
                .testTag("pass_status")
        )

        if (status == PassStatus.ACTIVE) {
            PassQr(content = data.pass.qrCode)
        } else {
            Text(
                text = "QR-код недоступен",
                modifier = Modifier.testTag("pass_qr_hidden")
            )
        }
    }
}
