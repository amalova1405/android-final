package ru.nto.guestmanagement.mobile.task.a1
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassDetails
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * A1. Карточка владельца: ФИО, организация, срок действия, лимит проходов.
 * Подробности и теги — в README.md и в техническом задании.
 */
private val dateFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale("ru"))

private val timeFormatter =
    DateTimeFormatter.ofPattern("HH:mm", Locale("ru"))

private fun entryWord(number: Int): String {
    val lastTwo = number % 100
    val last = number % 10

    return when {
        lastTwo in 11..14 -> "проходов"
        last == 1 -> "проход"
        last in 2..4 -> "прохода"
        else -> "проходов"
    }
}

@Composable
fun PassHolderCard(
    pass: PassDetails,
    modifier: Modifier = Modifier
) {
    val from = pass.validFrom
    val to = pass.validTo

    val period = if (from.toLocalDate() == to.toLocalDate()) {
        "Действует ${from.format(dateFormatter)}, " +
                "${from.format(timeFormatter)}–${to.format(timeFormatter)}"
    } else {
        "Действует с ${from.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale("ru")))} " +
                "по ${to.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale("ru")))}"
    }

    val entriesText = if (pass.maxEntries == 1) {
        "Разовый пропуск"
    } else {
        "Лимит: ${pass.maxEntries} ${entryWord(pass.maxEntries)}"
    }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = pass.visitor.fullName,
                modifier = Modifier.testTag("pass_holder")
            )

            val organization = pass.visitor.organization

            if (!organization.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = organization,
                    modifier = Modifier.testTag("pass_organization")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = period,
                modifier = Modifier.testTag("pass_valid_period")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = entriesText,
                modifier = Modifier.testTag("pass_entries_limit")
            )
        }
    }
}
