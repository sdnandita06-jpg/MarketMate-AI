package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        BusinessProfileEntity::class,
        ProductEntity::class,
        GeneratedContentEntity::class,
        CampaignEntity::class,
        CustomerInsightEntity::class,
        PromotionalOfferEntity::class,
        CampaignPerformanceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MarketMateDatabase : RoomDatabase() {
    abstract fun marketMateDao(): MarketMateDao

    companion object {
        @Volatile
        private var INSTANCE: MarketMateDatabase? = null

        fun getInstance(context: Context): MarketMateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MarketMateDatabase::class.java,
                    "marketmate_ai_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
