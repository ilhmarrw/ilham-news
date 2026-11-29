package com.ilhmarrw.news.data

import com.ilhmarrw.news.data.local.ItemDao
import com.ilhmarrw.news.data.local.ItemEntity
import com.ilhmarrw.news.data.remote.ItemApi
import com.ilhmarrw.news.data.remote.ItemDto
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultDataRepositoryTest {
  @Test
  fun refreshesFromApi() = runTest {
    val dao = FakeItemDao()
    val repository = DefaultDataRepository(dao, FakeItemApi { listOf(ItemDto(1, "First"), ItemDto(2, "Second")) })

    repository.data.first()

    assertEquals(listOf("First", "Second"), dao.observeTitles().first())
  }

  @Test
  fun keepsCacheWhenOffline() = runTest {
    val dao = FakeItemDao()
    dao.upsertAll(listOf(ItemEntity(1, "Cached")))
    val repository = DefaultDataRepository(dao, FakeItemApi { throw IOException("offline") })

    val titles = repository.data.first { it.isNotEmpty() }

    assertEquals(listOf("Cached"), titles)
  }

  @Test
  fun seedsSampleRowWhenOfflineAndEmpty() = runTest {
    val repository = DefaultDataRepository(FakeItemDao(), FakeItemApi { throw IOException("offline") })

    val titles = repository.data.first { it.isNotEmpty() }

    assertEquals(listOf("Android"), titles)
  }
}

private class FakeItemDao : ItemDao {
  private val items = MutableStateFlow<List<ItemEntity>>(emptyList())

  override fun observeTitles() = items.map { list -> list.sortedBy { it.id }.map { it.title } }

  override suspend fun upsertAll(items: List<ItemEntity>) {
    this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
  }

  override suspend fun count() = items.value.size
}

private class FakeItemApi(private val response: () -> List<ItemDto>) : ItemApi {
  override suspend fun items() = response()
}
