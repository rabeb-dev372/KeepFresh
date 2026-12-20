package com.rabeb.keepfresh.data.local

enum class ProductStatus {
    ACTIVE,
    CONSUMED,
    WASTED
}

enum class ExpiryType {
    DLC, // Date limite de consommation (sécurité)
    DDM  // Date de durabilité minimale (qualité)
}
data class Product (
    val id: Long = 0L,
    val barcode: String? = null,
    val name: String,
    val imageUrl: String? = null,
    val quantity: Int = 1,
    val expiryDateMillis: Long,
    val expiryType: ExpiryType = ExpiryType.DLC,
    val alertDaysBefore: Int = 3,
    val status: ProductStatus = ProductStatus.ACTIVE
)
