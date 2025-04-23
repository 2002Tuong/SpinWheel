package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.database.dao.DareDao
import com.example.database.dao.OptionDao
import com.example.database.dao.RouletteDao
import com.example.database.entity.DareEntity
import com.example.database.entity.OptionEntity
import com.example.database.entity.RouletteEntity

@Database(
    entities = [DareEntity::class, OptionEntity::class, RouletteEntity::class],
    version = 1,
    exportSchema = true
)


abstract class AppDatabase: RoomDatabase() {
    abstract fun dareDao(): DareDao
    abstract fun optionDao(): OptionDao
    abstract fun rouletteDao(): RouletteDao

    companion object {
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(context = context, klass = AppDatabase::class.java, name = "spinwheel-cache-database")
                .fallbackToDestructiveMigration()
                .build()
        }
    }

}