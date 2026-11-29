package com.ilhmarrw.news.data.mapper

import com.ilhmarrw.news.data.local.entity.SourceEntity
import com.ilhmarrw.news.data.remote.dto.SourceDto
import com.ilhmarrw.news.domain.model.Source

fun SourceDto.toEntity(category: String, cachedAt: Long) =
  SourceEntity(
    id = id,
    name = name,
    description = description.orEmpty(),
    url = url.orEmpty(),
    category = category,
    language = language.orEmpty(),
    country = country.orEmpty(),
    cachedAt = cachedAt,
  )

fun SourceEntity.toDomain() =
  Source(
    id = id,
    name = name,
    description = description,
    url = url,
    language = language,
    country = country,
  )
