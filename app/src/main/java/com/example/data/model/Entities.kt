package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trip_items")
data class TripEntity(
    @PrimaryKey val placeId: Long,
    val name: String,
    val location: String,
    val type: String,
    val description: String,
    val imageUrl: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "checklist_items")
data class ChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val isChecked: Boolean = false,
    val isCustom: Boolean = false
)
