package com.ilhmarrw.news.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
  entities = [SourceEntity::class, ArticleEntity::class, ArticleRemoteKeyEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class NewsDatabase : RoomDatabase() {
  abstract fun sourceDao(): SourceDao

  abstract fun articleDao(): ArticleDao
}
