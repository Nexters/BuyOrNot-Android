package com.sseotdabwa.buyornot.feature.home.ui

import com.sseotdabwa.buyornot.domain.model.FeedCategory
import kotlinx.coroutines.CompletableDeferred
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
        val viewModel = createViewModel(FakeHomeTabConfigRepository(listOf(FeedCategory.FOOD, FeedCategory.CHIIKAWA)))

        assertEquals(
            listOf(HomeTab.Feed, HomeTab.Hot, HomeTab.Category(FeedCategory.FOOD), HomeTab.Category(FeedCategory.CHIIKAWA), HomeTab.MyFeed),
            viewModel.uiState.value.visibleTabs,
        )
    }

    @Test
    fun `원격_설정을_받지_못하면_고정_탭만_노출한다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(categories = null))

        assertEquals(listOf(HomeTab.Feed, HomeTab.Hot, HomeTab.MyFeed), viewModel.uiState.value.visibleTabs)
    }

    @Test
    fun `원격_설정이_늦게_와도_사용자가_고른_탭을_유지한다`() {
        val response = CompletableDeferred<Unit>()
        val viewModel = createViewModel(FakeHomeTabConfigRepository(listOf(FeedCategory.CHIIKAWA), response))
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Hot))

        response.complete(Unit)

        assertEquals(HomeTab.Hot, viewModel.uiState.value.selectedTab)
        assertEquals(HomeTab.Category(FeedCategory.CHIIKAWA), viewModel.uiState.value.visibleTabs[2])
    }

    @Test
    fun `숨긴_탭을_고르면_투표_피드를_보여준다`() {
        val viewModel = createViewModel(FakeHomeTabConfigRepository(emptyList()))
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Hot))

        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.CHIIKAWA)))

        assertEquals(HomeTab.Feed, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun `화면_전환_인자로는_고정_탭만_열고_모르는_값은_투표_피드로_연다`() {
        assertEquals(HomeTab.MyFeed, HomeTab.fromRouteKey(HomeTab.MyFeed.routeKey))
        assertEquals(HomeTab.Feed, HomeTab.fromRouteKey(FeedCategory.CHIIKAWA.name))
        assertEquals(HomeTab.Feed, HomeTab.fromRouteKey(null))
    }
}
