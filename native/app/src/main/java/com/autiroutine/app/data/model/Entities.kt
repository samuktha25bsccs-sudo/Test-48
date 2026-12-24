package com.autiroutine.app.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long = System.currentTimeMillis(),
    val resetCode: String? = null,
    val resetCodeExpiry: Long = 0L
)

@Entity(tableName = "children", indices = [Index("parentId")])
data class ChildProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long,
    val name: String,
    val age: Int,
    val photoPath: String? = null,
    val language: String = "English",
    val preferences: String = "Gentle transitions|Visual first",
    val starPoints: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "picture_cards", indices = [Index("parentId")])
data class PictureCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long,
    val title: String,
    val description: String = "",
    val iconKey: String = PictureIconKey.CUSTOM.name,
    val imagePath: String? = null,
    val isBuiltIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activities", indices = [Index("childId"), Index("period")])
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val title: String,
    val description: String = "",
    val iconKey: String = PictureIconKey.CUSTOM.name,
    val cardId: Long? = null,
    val imagePath: String? = null,
    val period: String = RoutinePeriod.MORNING.name,
    val durationMinutes: Int = 10,
    val steps: String = "",
    val orderIndex: Int = 0,
    val transitionAlertSeconds: Int = 30,
    val alertEnabled: Boolean = true,
    val reminderHour: Int = -1,
    val reminderMinute: Int = -1
)

@Entity(tableName = "completions", indices = [Index("childId"), Index("date")])
data class ActivityCompletion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val activityId: Long,
    val titleSnapshot: String,
    val date: String,
    val completedAt: Long = System.currentTimeMillis(),
    val starsEarned: Int = 1,
    val stepStates: String = ""
)

@Entity(tableName = "rewards", indices = [Index("childId")])
data class RewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long,
    val childId: Long,
    val title: String,
    val description: String = "",
    val icon: String = "⭐",
    val starsCost: Int = 5,
    val redeemedCount: Int = 0
)

@Entity(tableName = "templates", indices = [Index("parentId")])
data class RoutineTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long,
    val name: String,
    val description: String = "",
    val icon: String = "📋",
    val activitiesJson: String = "[]"
)

@Entity(tableName = "notes", indices = [Index("childId")])
data class CareNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val author: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class TemplateActivity(
    val title: String,
    val description: String = "",
    val iconKey: String = PictureIconKey.CUSTOM.name,
    val period: String = RoutinePeriod.MORNING.name,
    val durationMinutes: Int = 10,
    val steps: String = ""
)
