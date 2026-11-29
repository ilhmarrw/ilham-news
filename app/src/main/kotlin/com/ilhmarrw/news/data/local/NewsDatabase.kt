package com.ilhmarrw.news.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SourceEntity::class], version = 1, exportSchema = false)
abstract class NewsDatabase : RoomDatabase() {
  abstract fun sourceDao(): SourceDao
}
