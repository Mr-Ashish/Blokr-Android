package com.microapplab.blokr.data.mappers

import com.microapplab.blokr.data.database.entities.BlockedAppEntity
import com.microapplab.blokr.data.database.entities.BlockingScheduleEntity
import com.microapplab.blokr.data.database.entities.FocusSessionEntity
import com.microapplab.blokr.domain.models.BlockedApp
import com.microapplab.blokr.domain.models.BlockingSchedule
import com.microapplab.blokr.domain.models.FocusSession
import com.microapplab.blokr.domain.models.SessionType

/**
 * Extension functions to map between database entities and domain models
 */

// BlockedApp mappers
fun BlockedAppEntity.toDomainModel(): BlockedApp {
    return BlockedApp(
        packageName = packageName,
        displayName = displayName,
        isBlocked = isBlocked,
        iconUri = iconUri,
        addedTimestamp = addedTimestamp,
        category = category
    )
}

fun BlockedApp.toEntity(): BlockedAppEntity {
    return BlockedAppEntity(
        packageName = packageName,
        displayName = displayName,
        isBlocked = isBlocked,
        iconUri = iconUri,
        addedTimestamp = addedTimestamp,
        category = category
    )
}

// BlockingSchedule mappers
fun BlockingScheduleEntity.toDomainModel(): BlockingSchedule {
    return BlockingSchedule(
        id = id,
        name = name,
        daysOfWeek = daysOfWeek,
        startTime = startTime,
        endTime = endTime,
        blockedApps = blockedApps,
        isActive = isActive,
        createdTimestamp = createdTimestamp,
        description = description
    )
}

fun BlockingSchedule.toEntity(): BlockingScheduleEntity {
    return BlockingScheduleEntity(
        id = id,
        name = name,
        daysOfWeek = daysOfWeek,
        startTime = startTime,
        endTime = endTime,
        blockedApps = blockedApps,
        isActive = isActive,
        createdTimestamp = createdTimestamp,
        description = description
    )
}

// FocusSession mappers
fun FocusSessionEntity.toDomainModel(): FocusSession {
    return FocusSession(
        id = id,
        startTime = startTime,
        plannedEndTime = plannedEndTime,
        actualEndTime = actualEndTime,
        appsBlocked = appsBlocked,
        sessionType = SessionType.valueOf(sessionType.name),
        isCompleted = isCompleted,
        completionRate = completionRate,
        scheduleId = scheduleId,
        interruptionCount = interruptionCount,
        notes = notes
    )
}

fun FocusSession.toEntity(): FocusSessionEntity {
    return FocusSessionEntity(
        id = id,
        startTime = startTime,
        plannedEndTime = plannedEndTime,
        actualEndTime = actualEndTime,
        appsBlocked = appsBlocked,
        sessionType = com.microapplab.blokr.data.database.entities.SessionType.valueOf(sessionType.name),
        isCompleted = isCompleted,
        completionRate = completionRate,
        scheduleId = scheduleId,
        interruptionCount = interruptionCount,
        notes = notes
    )
}