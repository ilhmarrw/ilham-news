package com.ilhmarrw.news.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class SourceDao {
  // SQLite LIKE is case-insensitive for ASCII; the query arrives already normalized.
  @Query(
    """
    SELECT * FROM sources
    WHERE category = :category
      AND (:query = '' OR name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
    ORDER BY name COLLATE NOCASE
    """
  )
  abstract fun pagingSource(category: String, query: String): PagingSource<Int, SourceEntity>

  @Query("SELECT MIN(cachedAt) FROM sources WHERE category = :category")
  abstract suspend fun oldestCachedAt(category: String): Long?

  @Transaction
  open suspend fun replaceCategory(category: String, sources: List<SourceEntity>) {
    deleteCategory(category)
    insertAll(sources)
  }

  @Query("DELETE FROM sources WHERE category = :category")
  protected abstract suspend fun deleteCategory(category: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  protected abstract suspend fun insertAll(sources: List<SourceEntity>)
}
