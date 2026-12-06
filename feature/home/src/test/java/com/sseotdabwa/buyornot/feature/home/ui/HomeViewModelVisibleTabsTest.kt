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
    fun `원격_설정에_치이카와가_있으면_앱_순서대로_치이카와_탭을_노출한다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(setOf("MY_FEED", "CHIIKAWA", "HOT", "FEED")))

        assertEquals(listOf(HomeTab.FEED, HomeTab.HOT, HomeTab.CHIIKAWA, HomeTab.MY_FEED), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `원격_설정을_받지_못하면_치이카와_탭을_숨긴다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(tabs = null))

        assertEquals(listOf(HomeTab.FEED, HomeTab.HOT, HomeTab.MY_FEED), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `원격_설정에_투표_피드가_없어도_기본_탭이라_노출한다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(setOf("HOT")))

        assertEquals(listOf(HomeTab.FEED, HomeTab.HOT), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `숨긴_탭을_고르면_투표_피드를_보여준다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(setOf("FEED", "HOT", "MY_FEED")))
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.HOT))

        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.CHIIKAWA))

        assertEquals(HomeTab.FEED, viewModel.uiState.value.selectedTab)
    }
}
