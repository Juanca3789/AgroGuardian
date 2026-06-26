package com.dev.jcctech.agroguardian.data.state

import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.db.entity.WeatherEntity
import kotlin.math.abs

object RotationScorer {

    /** Adecuación suelo-cultivo */
    fun soilScore(crop: CropEntity, soil: SoilConditionEntity?): Double {
        if (soil == null) return 0.5
        val typeMatch = when (soil.type) {
            "Franco" -> if (crop.type in listOf("Cereal", "Leguminosa", "Hortaliza")) 1.0 else 0.7
            "Arcilloso" -> if (crop.type == "Tubérculo") 1.0 else 0.6
            "Arenoso" -> if (crop.type == "Frutal") 1.0 else 0.6
            else -> 0.5
        }
        val phScore = soil.ph?.let { if (it in 6.0..7.5) 1.0 else 0.7 } ?: 0.5
        val drainageScore = when (soil.drainage) {
            "Bueno" -> 1.0
            "Medio" -> 0.7
            "Malo" -> 0.4
            else -> 0.5
        }
        return (typeMatch + phScore + drainageScore) / 3.0
    }

    /** Diversidad de rotación */
    fun rotationScore(crop: CropEntity, recentCrops: List<CropEntity>): Double {
        return if (recentCrops.any { it.type == crop.type }) 0.3 else 1.0
    }

    /** Riesgo climático */
    fun weatherScore(crop: CropEntity, weather: List<WeatherEntity>): Double {
        if (weather.isEmpty()) return 0.5
        val avgProb = weather.map { it.precipitationProbability }.average()
        val avgTemp = weather.map { it.temperature }.average()
        val probScore = 1.0 - (avgProb / 100.0)
        val tempScore = if (avgTemp in 18.0..28.0) 1.0 else 0.7
        return (probScore + tempScore) / 2.0
    }

    /** Estado de parcela */
    fun parcelScore(parcel: ParcelStateEntity?): Double {
        if (parcel == null) return 0.5
        val practiceScore = when (parcel.practice) {
            "Riego" -> 0.8
            "Fertilización" -> 0.9
            "Abono verde" -> 1.0
            "Barbecho" -> 0.7
            else -> 0.5
        }
        val diagnosisPenalty = when (parcel.diagnosis) {
            "Plaga" -> 0.4
            "Enfermedad" -> 0.5
            "Condición del suelo" -> 0.6
            "Otro" -> 0.7
            else -> 1.0
        }
        return (practiceScore + diagnosisPenalty) / 2.0
    }

    /** Compatibilidad temporal */
    fun timeScore(crop: CropEntity, targetStart: Long, targetEnd: Long?): Double {
        val diff = abs(crop.startDate - targetStart)
        val monthMillis = 30L * 24 * 60 * 60 * 1000
        return if (diff < monthMillis) 1.0 else 0.6
    }
}