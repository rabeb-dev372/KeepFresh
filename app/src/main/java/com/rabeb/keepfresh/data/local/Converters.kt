package com.rabeb.keepfresh.data.local

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromExpiryType(value: ExpiryType): String = value.name

    @TypeConverter
    fun toExpiryType(value: String): ExpiryType = ExpiryType.valueOf(value)

    @TypeConverter
    fun fromProductStatus(value: ProductStatus): String = value.name

    @TypeConverter
    fun toProductStatus(value: String): ProductStatus = ProductStatus.valueOf(value)
}
