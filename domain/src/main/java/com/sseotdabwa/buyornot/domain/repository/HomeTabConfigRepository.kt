package com.sseotdabwa.buyornot.domain.repository

import com.sseotdabwa.buyornot.domain.model.FeedCategory

interface HomeTabConfigRepository {
    /**
     * 홈의 핫플 투표와 내 투표 사이에 탭으로 노출할 카테고리를 설정 순서대로 돌려준다.
     * 카테고리가 아닌 이름과 중복은 빼고, 원격 설정을 받지 못하면 빈 목록이다.
     */
    suspend fun getExtraHomeTabCategories(): List<FeedCategory>
}
