package com.ilhmarrw.news.data.local.base

import androidx.room.Insert
import androidx.room.OnConflictStrategy

abstract class BaseDao<T> {
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  abstract suspend fun insertAll(entities: List<T>)
}
