package com.ilhmarrw.news.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class ArticleDao {
  @Query("SELECT * FROM articles WHERE sourceId = :sourceId AND query = :query ORDER BY position")
  abstract fun pagingSource(sourceId: String, query: String): PagingSource<Int, ArticleEntity>

  @Query("SELECT * FROM remote_keys WHERE sourceId = :sourceId AND query = :query")
  abstract suspend fun remoteKey(sourceId: String, query: String): ArticleRemoteKeyEntity?

  /** Refresh: the list becomes exactly page 1, in one step so the UI never sees it empty. */
  @Transaction
  open suspend fun replaceWithFirstPage(articles: List<ArticleEntity>, key: ArticleRemoteKeyEntity) {
    deleteArticles(key.sourceId, key.query)
    insertArticles(articles)
    upsertKey(key)
  }

  @Transaction
  open suspend fun appendPage(articles: List<ArticleEntity>, key: ArticleRemoteKeyEntity) {
    insertArticles(articles)
    upsertKey(key)
  }

  @Query("DELETE FROM articles WHERE sourceId = :sourceId AND query = :query")
  protected abstract suspend fun deleteArticles(sourceId: String, query: String)

  // REPLACE: NewsAPI can repeat an article on the next page; keep one row.
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  protected abstract suspend fun insertArticles(articles: List<ArticleEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  abstract suspend fun upsertKey(key: ArticleRemoteKeyEntity)
}
