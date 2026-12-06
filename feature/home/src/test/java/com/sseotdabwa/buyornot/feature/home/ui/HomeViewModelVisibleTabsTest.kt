package com.sseotdabwa.buyornot.feature.home.ui

import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class HomeViewModelVisibleTabsTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(config: FakeHomeTabConfigRepository) =
        HomeViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            feedRepository = FakeFeedRepository(listOf(testFeed(feedId = 1))),
            commentRepository = FakeCommentRepository(),
            userRepository = FakeUserRepository(),
            notificationRepository = FakeNotificationRepository(),
            analytics = FakeAnalytics(),
            performance = FakePerformance(),
            createNudgeSession = FeedCreateNudgeSession(),
            homeTabConfigRepository = config,
        )

    @Test
    fun `원격_설정이_고른_탭을_핫플_투표와_내_투표_사이에_끼운다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(listOf("CHIIKAWA")))

        assertEquals(listOf(HomeTab.FEED, HomeTab.HOT, HomeTab.CHIIKAWA, HomeTab.MY_FEED), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `원격_설정을_받지_못하면_고정_탭만_노출한다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(extraTabs = null))

        assertEquals(listOf(HomeTab.FEED, HomeTab.HOT, HomeTab.MY_FEED), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `원격_설정에_고정_탭이나_모르는_이름이_있어도_고정_탭은_한_번씩_제자리에_둔다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(listOf("MY_FEED", "UNKNOWN", "CHIIKAWA", "HOT", "CHIIKAWA")))

        assertEquals(listOf(HomeTab.FEED, HomeTab.HOT, HomeTab.CHIIKAWA, HomeTab.MY_FEED), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `숨긴_탭을_고르면_투표_피드를_보여준다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(emptyList()))
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.HOT))

        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.CHIIKAWA))

        assertEquals(HomeTab.FEED, viewModel.uiState.value.selectedTab)
    }
}
