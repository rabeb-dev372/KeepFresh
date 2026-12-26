package com.rabeb.keepfresh.data.local

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    barcode = barcode,
    name = name,
    imageUrl = imageUrl,
    quantity = quantity,
    expiryDateMillis = expiryDateMillis,
    expiryType = expiryType,
    alertDaysBefore = alertDaysBefore,
    status = status
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    barcode = barcode,
    name = name,
    imageUrl = imageUrl,
    quantity = quantity,
    expiryDateMillis = expiryDateMillis,
    expiryType = expiryType,
    alertDaysBefore = alertDaysBefore,
    status = status
)
