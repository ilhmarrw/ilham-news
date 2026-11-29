package com.ilhmarrw.news.data

import com.ilhmarrw.news.data.local.ItemDao
import com.ilhmarrw.news.data.local.ItemEntity
import com.ilhmarrw.news.data.remote.ItemApi
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

interface DataRepository {
  val data: Flow<List<String>>
}

class DefaultDataRepository @Inject constructor(
  private val itemDao: ItemDao,
  private val itemApi: ItemApi,
) : DataRepository {
  override val data: Flow<List<String>> = itemDao.observeTitles().onStart {
    runCatching { itemDao.upsertAll(itemApi.items().map { ItemEntity(it.id, it.title) }) }.onFailure { error ->
      if (error is CancellationException) throw error
      if (itemDao.count() == 0) itemDao.upsertAll(listOf(ItemEntity(1, "Android")))
    }
  }
}
