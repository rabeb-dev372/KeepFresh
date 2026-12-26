package com.rabeb.keepfresh.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val barcode: String? = null,
    val name: String,
    @ColumnInfo(name = "image_url")
    val imageUrl: String? = null,
    val quantity: Int = 1,
    @ColumnInfo(name = "expiry_date_millis")
    val expiryDateMillis: Long,
    @ColumnInfo(name = "expiry_type")
    val expiryType: ExpiryType = ExpiryType.DLC,
    @ColumnInfo(name = "alert_days_before")
    val alertDaysBefore: Int = 3,
    val status: ProductStatus = ProductStatus.ACTIVE
)
