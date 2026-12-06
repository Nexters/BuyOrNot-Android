package com.sseotdabwa.buyornot.core.data.repository

import com.sseotdabwa.buyornot.core.data.datasource.RemoteConfigDataSource
import com.sseotdabwa.buyornot.domain.model.AppUpdateInfo
import com.sseotdabwa.buyornot.domain.model.FeedCategory
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals

class HomeTabConfigRepositoryImplTest {
    private fun repository(raw: String) =
        HomeTabConfigRepositoryImpl(
            object : RemoteConfigDataSource {
                override suspend fun fetchAppUpdateConfig(): AppUpdateInfo = error("not used")

                override suspend fun fetchExtraHomeTabs(): String = raw
            },
        )

    @Test
    fun `설정_순서대로_카테고리를_돌려주고_공백과_빈_칸은_건너뛴다`() =
        runTest {
            assertEquals(
                listOf(FeedCategory.FOOD, FeedCategory.CHIIKAWA),
                repository(" FOOD , ,CHIIKAWA,").getExtraHomeTabCategories(),
            )
        }

    @Test
    fun `카테고리가_아닌_이름과_중복은_뺀다`() =
        runTest {
            assertEquals(
                listOf(FeedCategory.CHIIKAWA),
                repository("HOT,chiikawa,CHIIKAWA,UNKNOWN,CHIIKAWA").getExtraHomeTabCategories(),
            )
        }

    @Test
    fun `빈_값이면_빈_목록이다`() =
        runTest {
            assertEquals(emptyList(), repository("").getExtraHomeTabCategories())
        }
}
