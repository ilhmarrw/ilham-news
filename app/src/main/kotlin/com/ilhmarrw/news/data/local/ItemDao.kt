package com.ilhmarrw.news.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
  @Query("SELECT title FROM items ORDER BY id")
  fun observeTitles(): Flow<List<String>>

  @Upsert
  suspend fun upsertAll(items: List<ItemEntity>)

  @Query("SELECT COUNT(*) FROM items")
  suspend fun count(): Int
}
