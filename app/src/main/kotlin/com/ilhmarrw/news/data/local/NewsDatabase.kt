package com.ilhmarrw.news.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ilhmarrw.news.data.local.dao.ArticleDao
import com.ilhmarrw.news.data.local.dao.SourceDao
import com.ilhmarrw.news.data.local.entity.ArticleEntity
import com.ilhmarrw.news.data.local.entity.ArticleRemoteKeyEntity
import com.ilhmarrw.news.data.local.entity.SourceEntity

@Database(
  entities = [SourceEntity::class, ArticleEntity::class, ArticleRemoteKeyEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class NewsDatabase : RoomDatabase() {
  abstract fun sourceDao(): SourceDao

  abstract fun articleDao(): ArticleDao
}
