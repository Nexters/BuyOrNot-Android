package com.sseotdabwa.buyornot.feature.home.ui

import com.sseotdabwa.buyornot.domain.model.FeedCategory
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class HomeViewModelCategoryTabTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        feedRepository: FakeFeedRepository,
        homeTabConfigRepository: FakeHomeTabConfigRepository = FakeHomeTabConfigRepository(),
    ) = HomeViewModel(
        userPreferencesRepository = FakeUserPreferencesRepository(),
        feedRepository = feedRepository,
        commentRepository = FakeCommentRepository(),
        userRepository = FakeUserRepository(),
        notificationRepository = FakeNotificationRepository(),
        analytics = FakeAnalytics(),
        performance = FakePerformance(),
        createNudgeSession = FeedCreateNudgeSession(),
        homeTabConfigRepository = homeTabConfigRepository,
    )

    @Test
    fun `카테고리_탭을_고르면_피드_목록을_그_카테고리로만_불러온다`() {
        val feedRepository = FakeFeedRepository(listOf(testFeed(feedId = 3)))
        val viewModel = createViewModel(feedRepository)

        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.CHIIKAWA)))

        assertEquals(HomeTab.Category(FeedCategory.CHIIKAWA), viewModel.uiState.value.selectedTab)
        assertEquals(
            FeedListRequest(cursor = null, feedStatus = null, category = listOf("CHIIKAWA")),
            feedRepository.feedListRequests.last(),
        )
        assertEquals(
            listOf("3"),
            viewModel.uiState.value.feeds
                .map { it.id },
        )
    }

    @Test
    fun `카테고리_탭의_다음_페이지도_그_카테고리로_불러온다`() {
        val feedRepository = FakeFeedRepository(listOf(testFeed(feedId = 9)))
        feedRepository.feedListNextCursor = 9L
        val viewModel = createViewModel(feedRepository)
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.CHIIKAWA)))

        viewModel.handleIntent(HomeIntent.LoadNextPage)

        assertEquals(FeedListRequest(cursor = 9L, feedStatus = null, category = listOf("CHIIKAWA")), feedRepository.feedListRequests.last())
    }

    @Test
    fun `카테고리_탭에서는_투표_상태_필터를_열거나_적용하지_않는다`() {
        val feedRepository = FakeFeedRepository(emptyList())
        val viewModel = createViewModel(feedRepository)
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.CHIIKAWA)))
        val requestCount = feedRepository.feedListRequests.size

        viewModel.handleIntent(HomeIntent.ShowSortSheet)
        viewModel.handleIntent(HomeIntent.OnFilterSelected(FilterChip.ENDED))

        assertFalse(viewModel.uiState.value.showSortSheet)
        assertEquals(FilterChip.ALL, viewModel.uiState.value.selectedFilter)
        assertEquals(requestCount, feedRepository.feedListRequests.size)
    }

    @Test
    fun `새로고침해도_그_카테고리로_다시_불러온다`() {
        val feedRepository = FakeFeedRepository(emptyList())
        val viewModel = createViewModel(feedRepository)
        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.CHIIKAWA)))

        viewModel.handleIntent(HomeIntent.Refresh)

        assertEquals(listOf("CHIIKAWA"), feedRepository.feedListRequests.last().category)
    }

    @Test
    fun `원격_설정이_고른_어떤_카테고리든_탭으로_만들어_그_카테고리로_불러온다`() {
        val feedRepository = FakeFeedRepository(emptyList())
        val viewModel = createViewModel(feedRepository, FakeHomeTabConfigRepository(listOf(FeedCategory.FOOD)))

        viewModel.handleIntent(HomeIntent.OnTabSelected(HomeTab.Category(FeedCategory.FOOD)))

        assertEquals(HomeTab.Category(FeedCategory.FOOD), viewModel.uiState.value.selectedTab)
        assertEquals(listOf("FOOD"), feedRepository.feedListRequests.last().category)
    }
}
