package ru.nto.guestmanagement.mobile.task.a2

import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.model.Scan
import java.time.LocalDateTime
import ru.nto.guestmanagement.mobile.model.ScanDirection
/** A2. Чистая функция: статус пропуска на момент [now] по правилу из технического задания. */
fun calculatePassStatus(
    pass: PassDetails,
    scans: List<Scan>,
    now: LocalDateTime
): PassStatus {

    val entriesUsed = scans.count { scan ->
        scan.direction == ScanDirection.ENTRY &&
                scan.scannedAt <= now
    }

    return when {
        pass.revokedAt != null ->
            PassStatus.BLOCKED

        now.isBefore(pass.validFrom) ->
            PassStatus.NOT_STARTED

        now.isAfter(pass.validTo) ->
            PassStatus.EXPIRED

        entriesUsed >= pass.maxEntries ->
            PassStatus.EXHAUSTED

        else ->
            PassStatus.ACTIVE
    }
}
