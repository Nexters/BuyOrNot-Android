package com.sseotdabwa.buyornot.core.data.repository

import com.sseotdabwa.buyornot.core.data.datasource.RemoteConfigDataSource
import com.sseotdabwa.buyornot.domain.repository.HomeTabConfigRepository
import javax.inject.Inject

class HomeTabConfigRepositoryImpl @Inject constructor(
    private val remoteConfigDataSource: RemoteConfigDataSource,
) : HomeTabConfigRepository {
    override suspend fun getVisibleHomeTabs(): Set<String> = remoteConfigDataSource.fetchVisibleHomeTabs()
}
