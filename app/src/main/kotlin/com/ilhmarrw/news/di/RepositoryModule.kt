package com.ilhmarrw.news.di

import com.ilhmarrw.news.core.ConnectivityNetworkMonitor
import com.ilhmarrw.news.core.NetworkMonitor
import com.ilhmarrw.news.data.repository.ArticleRepositoryImpl
import com.ilhmarrw.news.data.repository.SourceRepositoryImpl
import com.ilhmarrw.news.domain.repository.ArticleRepository
import com.ilhmarrw.news.domain.repository.SourceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
  @Binds abstract fun bindSourceRepository(impl: SourceRepositoryImpl): SourceRepository

  @Binds abstract fun bindArticleRepository(impl: ArticleRepositoryImpl): ArticleRepository

  @Binds abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor
}
