package com.sseotdabwa.buyornot.feature.home.ui

import com.sseotdabwa.buyornot.domain.model.FeedCategory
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
    fun `원격_설정이_고른_카테고리_탭을_설정_순서대로_핫플_투표와_내_투표_사이에_끼운다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(listOf("FOOD", "CHIIKAWA")))

        assertEquals(
            listOf(HomeTab.Feed, HomeTab.Hot, HomeTab.Category(FeedCategory.FOOD), HomeTab.Category(FeedCategory.CHIIKAWA), HomeTab.MyFeed),
            viewModel.uiState.value.visibleTabs,
        )
    }

    @Test
    fun `원격_설정을_받지_못하면_고정_탭만_노출한다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(extraTabs = null))

        assertEquals(listOf(HomeTab.Feed, HomeTab.Hot, HomeTab.MyFeed), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `원격_설정에_카테고리가_아닌_이름이나_중복이_있으면_무시한다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(listOf("MY_FEED", "UNKNOWN", "CHIIKAWA", "HOT", "CHIIKAWA")))

        assertEquals(
            listOf(HomeTab.Feed, HomeTab.Hot, HomeTab.Category(FeedCategory.CHIIKAWA), HomeTab.MyFeed),
            viewModel.uiState.value.visibleTabs,
        )
    }

    @Test
    fun `숨긴_탭을_고르면_투표_피드를_보여준다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(emptyList()))
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Hot))

        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.CHIIKAWA)))

        assertEquals(HomeTab.Feed, viewModel.uiState.value.selectedTab)
    }
}
