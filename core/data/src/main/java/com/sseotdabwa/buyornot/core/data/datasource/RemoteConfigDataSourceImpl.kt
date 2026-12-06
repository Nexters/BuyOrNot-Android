package com.sseotdabwa.buyornot.core.data.datasource

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.sseotdabwa.buyornot.domain.model.AppUpdateInfo
import com.sseotdabwa.buyornot.domain.model.UpdateStrategy
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteConfigDataSourceImpl @Inject constructor() : RemoteConfigDataSource {
    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    private val configureMutex = Mutex()
    private var isConfigured = false

    override suspend fun fetchAppUpdateConfig(): AppUpdateInfo {
        fetchAndActivate()

        val latestVersion = remoteConfig.getLong(KEY_LATEST_VERSION).toInt()
        val minimumVersion = remoteConfig.getLong(KEY_MINIMUM_VERSION).toInt()
        val strategyRaw = remoteConfig.getString(KEY_UPDATE_STRATEGY)
        val updateStrategy =
            runCatching { UpdateStrategy.valueOf(strategyRaw) }.getOrDefault(UpdateStrategy.NONE)

        Timber.tag(TAG).d(
            "Remote Config values — " +
                "latestVersion=$latestVersion, " +
                "minimumVersion=$minimumVersion, " +
                "strategyRaw=$strategyRaw, " +
                "resolvedStrategy=$updateStrategy",
        )

        return AppUpdateInfo(
            latestVersion = latestVersion,
            minimumVersion = minimumVersion,
            updateStrategy = updateStrategy,
        )
    }

    override suspend fun fetchExtraHomeTabs(): List<String> {
        fetchAndActivate()
        val raw = remoteConfig.getString(KEY_HOME_EXTRA_TABS)
        Timber.tag(TAG).d("Remote Config values — homeExtraTabs=$raw")
        return raw
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    private suspend fun fetchAndActivate() {
        configureMutex.withLock {
            if (!isConfigured) {
                val settings =
                    FirebaseRemoteConfigSettings
                        .Builder()
                        .setMinimumFetchIntervalInSeconds(FETCH_INTERVAL_SECONDS)
                        .build()
                remoteConfig.setConfigSettingsAsync(settings).await()
                remoteConfig
                    .setDefaultsAsync(
                        mapOf(
                            KEY_LATEST_VERSION to DEFAULT_VERSION,
                            KEY_MINIMUM_VERSION to DEFAULT_VERSION,
                            KEY_UPDATE_STRATEGY to UpdateStrategy.NONE.name,
                            KEY_HOME_EXTRA_TABS to DEFAULT_HOME_EXTRA_TABS,
                        ),
                    ).await()
                isConfigured = true
            }
        }

        val activated =
            runCatching { remoteConfig.fetchAndActivate().await() }
                .onFailure { Timber.tag(TAG).w(it, "fetchAndActivate failed, using cached/default values") }
                .getOrDefault(false)
        Timber.tag(TAG).d("fetchAndActivate: activated=$activated")
    }

    companion object {
        private const val TAG = "RemoteConfig"
        private const val KEY_LATEST_VERSION = "android_latest_version"
        private const val KEY_MINIMUM_VERSION = "android_minimum_version"
        private const val KEY_UPDATE_STRATEGY = "android_update_strategy"
        private const val KEY_HOME_EXTRA_TABS = "android_home_extra_tabs"
        private const val DEFAULT_VERSION = 1L

        // 콘솔에서 켜기 전까지는 고정 탭 사이에 끼우는 탭(치이카와 등)을 숨긴다.
        private const val DEFAULT_HOME_EXTRA_TABS = ""
        private const val FETCH_INTERVAL_SECONDS = 3600L
    }
}
