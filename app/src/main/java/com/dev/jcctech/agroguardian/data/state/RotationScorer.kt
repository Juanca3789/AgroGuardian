package com.dev.jcctech.agroguardian.data.state

import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.db.entity.WeatherEntity

object RotationScorer {
    fun soilScore(crop: CropEntity, soil: SoilConditionEntity?): Double {
        return if (soil != null && crop.type.contains(soil.type, ignoreCase = true)) 1.0 else 0.5
    }

    fun rotationScore(crop: CropEntity, recentCrops: List<CropEntity>): Double {
        return if (recentCrops.any { it.type == crop.type }) 0.3 else 1.0
    }

    fun weatherScore(crop: CropEntity, weather: List<WeatherEntity>): Double {
        val avgProb = weather.map { it.precipitationProbability }.average()
        return 1.0 - (avgProb / 100.0)
    }

    fun parcelScore(parcel: ParcelStateEntity?): Double {
        return when (parcel?.practice?.lowercase()) {
            "abono verde" -> 1.0
            "barbecho" -> 0.7
            else -> 0.5
        }
    }

    fun timeScore(crop: CropEntity, targetStart: Long, targetEnd: Long?): Double {
        val diff = kotlin.math.abs(crop.startDate - targetStart)
        return if (diff < 30L * 24 * 60 * 60 * 1000) 1.0 else 0.5
    }
}