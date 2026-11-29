package com.ilhmarrw.news.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ilhmarrw.news.data.local.base.BaseDao
import com.ilhmarrw.news.data.local.entity.ArticleEntity
import com.ilhmarrw.news.data.local.entity.ArticleRemoteKeyEntity

@Dao
abstract class ArticleDao : BaseDao<ArticleEntity>() {
  @Query("SELECT * FROM articles WHERE sourceId = :sourceId AND `query` = :query ORDER BY position")
  abstract fun pagingSource(sourceId: String, query: String): PagingSource<Int, ArticleEntity>

  @Query("SELECT * FROM remote_keys WHERE sourceId = :sourceId AND `query` = :query")
  abstract suspend fun remoteKey(sourceId: String, query: String): ArticleRemoteKeyEntity?

  /** Refresh: the list becomes exactly page 1, in one step so the UI never sees it empty. */
  @Transaction
  open suspend fun replaceWithFirstPage(articles: List<ArticleEntity>, key: ArticleRemoteKeyEntity) {
    deleteArticles(key.sourceId, key.query)
    insertAll(articles)
    upsertKey(key)
  }

  @Transaction
  open suspend fun appendPage(articles: List<ArticleEntity>, key: ArticleRemoteKeyEntity) {
    insertAll(articles)
    upsertKey(key)
  }

  @Query("DELETE FROM articles WHERE sourceId = :sourceId AND `query` = :query")
  protected abstract suspend fun deleteArticles(sourceId: String, query: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  abstract suspend fun upsertKey(key: ArticleRemoteKeyEntity)
}
