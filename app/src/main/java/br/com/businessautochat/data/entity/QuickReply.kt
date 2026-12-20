package br.com.businessautochat.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quick_replies")
data class QuickReply(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val keyword: String = "",
    val body: String,
    val isWelcome: Boolean = false,
    val isAway: Boolean = false,
    val isFollowUp: Boolean = false,
    val isPostSale: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
