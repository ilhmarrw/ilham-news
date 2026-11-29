package com.ilhmarrw.news.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sources", indices = [Index("category")])
data class SourceEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String,
  val url: String,
  val category: String,
  val language: String,
  val country: String,
  val cachedAt: Long,
)
