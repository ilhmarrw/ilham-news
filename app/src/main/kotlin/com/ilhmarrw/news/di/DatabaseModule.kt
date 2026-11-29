package com.ilhmarrw.news.di

import android.content.Context
import androidx.room.Room
import com.ilhmarrw.news.data.local.NewsDatabase
import com.ilhmarrw.news.data.local.dao.ArticleDao
import com.ilhmarrw.news.data.local.dao.SourceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
  @Provides
  @Singleton
  fun provideDatabase(@ApplicationContext context: Context): NewsDatabase =
    Room.databaseBuilder(context, NewsDatabase::class.java, "news.db")
      // Everything in it can be fetched again, so a schema change just drops the cache.
      .fallbackToDestructiveMigration(dropAllTables = true)
      .build()

  @Provides fun provideSourceDao(database: NewsDatabase): SourceDao = database.sourceDao()

  @Provides fun provideArticleDao(database: NewsDatabase): ArticleDao = database.articleDao()
}
