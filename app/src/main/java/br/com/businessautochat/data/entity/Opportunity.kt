package br.com.businessautochat.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Oportunidade de veículo; não representa item de catálogo. */
@Entity(tableName = "opportunities")
data class Opportunity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicle: String,
    val modelYear: String,
    val overdueInstallments: Int,
    val settlementAmount: Double,
    val lender: String,
    val ownerName: String,
    val ownerPhone: String,
    val status: String = "nova",
    val clientId: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
