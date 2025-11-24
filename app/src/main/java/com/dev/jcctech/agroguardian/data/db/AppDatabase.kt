package com.dev.jcctech.agroguardian.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dev.jcctech.agroguardian.data.db.dao.CropDao
import com.dev.jcctech.agroguardian.data.db.dao.DiagnosisRecordDao
import com.dev.jcctech.agroguardian.data.db.dao.ForumDao
import com.dev.jcctech.agroguardian.data.db.dao.ParcelStateDao
import com.dev.jcctech.agroguardian.data.db.dao.RotationPlanDao
import com.dev.jcctech.agroguardian.data.db.dao.SoilConditionDao
import com.dev.jcctech.agroguardian.data.db.dao.WeatherDao
import com.dev.jcctech.agroguardian.data.db.entity.AnswerEntity
import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecordEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.QuestionEntity
import com.dev.jcctech.agroguardian.data.db.entity.RotationPlanEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.db.entity.WeatherEntity

@Database(
    entities = [
        WeatherEntity::class,
        QuestionEntity::class,
        AnswerEntity::class,
        CropEntity::class,
        ParcelStateEntity::class,
        RotationPlanEntity::class,
        SoilConditionEntity::class,
        DiagnosisRecordEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
    abstract fun forumDao(): ForumDao
    abstract fun cropDao(): CropDao
    abstract fun parcelStateDao(): ParcelStateDao
    abstract fun rotationPlanDao(): RotationPlanDao
    abstract fun soilConditionDao(): SoilConditionDao
    abstract fun diagnosisRecordDao(): DiagnosisRecordDao
}