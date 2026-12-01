package com.viniciusgrp.lume.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

/**
 * Converters para tipos personalizados no Room
 */
class Converters {
    
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? {
        return value?.toPlainString()
    }
    
    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? {
        return value?.let { BigDecimal(it) }
    }
}
