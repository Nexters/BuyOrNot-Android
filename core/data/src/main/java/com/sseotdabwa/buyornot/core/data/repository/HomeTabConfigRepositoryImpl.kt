package com.sseotdabwa.buyornot.core.data.repository

import com.sseotdabwa.buyornot.core.data.datasource.RemoteConfigDataSource
import com.sseotdabwa.buyornot.domain.model.FeedCategory
import com.sseotdabwa.buyornot.domain.repository.HomeTabConfigRepository
import javax.inject.Inject

class HomeTabConfigRepositoryImpl @Inject constructor(
    private val remoteConfigDataSource: RemoteConfigDataSource,
) : HomeTabConfigRepository {
    override suspend fun getExtraHomeTabCategories(): List<FeedCategory> =
        remoteConfigDataSource
            .fetchExtraHomeTabs()
            .split(",")
            .map { it.trim() }
            .mapNotNull { name -> FeedCategory.entries.find { it.name == name } }
            .distinct()
}
