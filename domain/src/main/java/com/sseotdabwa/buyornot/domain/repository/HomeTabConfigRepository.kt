package com.sseotdabwa.buyornot.domain.repository

interface HomeTabConfigRepository {
    /** 핫플 투표와 내 투표 사이에 노출할 탭 이름(예: `CHIIKAWA`)을 설정 순서대로 돌려준다. 원격 설정을 받지 못하면 빈 목록이다. */
    suspend fun getExtraHomeTabs(): List<String>
}
