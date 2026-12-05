 package ru.nto.guestmanagement.mobile.task.a2

import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.model.Scan
import ru.nto.guestmanagement.mobile.model.ScanDirection
import java.time.LocalDateTime

/** A2. Чистая функция: статус пропуска на момент [now] по правилу из технического задания. */
fun calculatePassStatus(pass: PassDetails, scans: List<Scan>, now: LocalDateTime): PassStatus {
    // 1. Проверка на блокировку
    if (pass.revokedAt != null) {
        return PassStatus.BLOCKED
    }

// 2. Пропуск еще не начал действовать
    if (now < pass.validFrom) {
        return PassStatus.NOT_STARTED
    }

// 3. Срок действия истек
    if (now > pass.validTo) {
        return PassStatus.EXPIRED
    }

// 4. Считаем, сколько раз уже прошли по пропуску
    val entriesUsed = scans.count {
        it.direction == ScanDirection.ENTRY && it.scannedAt <= now
    }

// Если проходов столько же или больше, чем лимит
    if (entriesUsed >= pass.maxEntries) {
        return PassStatus.EXHAUSTED
    }

// 5. Если ничего не сработало — пропуск активен
    return PassStatus.ACTIVE
}
