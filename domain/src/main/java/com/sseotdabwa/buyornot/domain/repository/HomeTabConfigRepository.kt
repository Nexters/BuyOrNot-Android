package com.sseotdabwa.buyornot.domain.repository

interface HomeTabConfigRepository {
    /** 홈에 노출할 탭 이름(`FEED`, `HOT`, `CHIIKAWA`, `MY_FEED`). 원격 설정을 받지 못하면 기본 목록을 돌려준다. */
    suspend fun getVisibleHomeTabs(): Set<String>
}
