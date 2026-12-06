package com.sseotdabwa.buyornot.feature.home.ui

import androidx.compose.runtime.Immutable
import com.sseotdabwa.buyornot.core.designsystem.components.FeedCommentPreview
import com.sseotdabwa.buyornot.core.designsystem.components.ImageAspectRatio
import com.sseotdabwa.buyornot.core.designsystem.icon.IconResource
import com.sseotdabwa.buyornot.core.designsystem.image.ImageModel
import com.sseotdabwa.buyornot.domain.model.FeedCategory
import com.sseotdabwa.buyornot.domain.model.GUEST_AUTHOR_USER_ID
import com.sseotdabwa.buyornot.domain.model.UserType

/**
 * 홈 화면의 탭. 투표 피드·핫플 투표·내 투표는 고정이고, 그 사이에 원격 설정이 고른 카테고리 탭을 끼운다.
 */
@Immutable
sealed interface HomeTab {
    /** 화면 전환 인자에 싣는 이름. 고정 탭은 탭 이름, 카테고리 탭은 카테고리 이름이다. */
    val routeKey: String

    data object Feed : HomeTab {
        override val routeKey = "FEED"
    }

    data object Hot : HomeTab {
        override val routeKey = "HOT"
    }

    data class Category(
        val category: FeedCategory,
    ) : HomeTab {
        override val routeKey: String get() = category.name
    }

    data object MyFeed : HomeTab {
        override val routeKey = "MY_FEED"
    }

    /** 핫플 투표는 진행 중인 투표만, 카테고리 탭은 한 카테고리만 모아 보여줘 상태 필터가 없다. */
    val hasStatusFilter: Boolean
        get() = this == Feed || this == MyFeed

    /** 카테고리 탭은 카테고리가 고정이라 상태 필터·카테고리 칩을 담은 필터 행을 두지 않는다. */
    val showsFilterRow: Boolean
        get() = this !is Category

    /** 등록 넛지는 웹과 같이 상태·인기순으로 거르지 않은 목록을 보여주는 탭에서만 띄운다. */
    val showsCreateNudge: Boolean
        get() = this == Feed || this is Category

    companion object {
        // 탭 객체가 이 companion보다 늦게 초기화될 수 있어 값으로 두지 않고 쓸 때마다 만든다.
        private val fixedLeading: List<HomeTab> get() = listOf(Feed, Hot)
        private val fixedTrailing: List<HomeTab> get() = listOf(MyFeed)

        /** 원격 설정을 받기 전에는 고정 탭만 노출한다. */
        val initialVisible: List<HomeTab> get() = fixedLeading + fixedTrailing

        /** 고정 탭 사이에 원격 설정이 고른 카테고리를 설정 순서대로 끼운다. 카테고리가 아닌 이름은 무시한다. */
        fun visibleOf(categoryNames: List<String>): List<HomeTab> =
            fixedLeading +
                categoryNames
                    .mapNotNull { name -> FeedCategory.entries.find { it.name == name } }
                    .distinct()
                    .map(::Category) +
                fixedTrailing

        fun fromRouteKey(key: String?): HomeTab =
            (fixedLeading + fixedTrailing).find { it.routeKey == key }
                ?: FeedCategory.entries.find { it.name == key }?.let(::Category)
                ?: Feed
    }
}

/**
 * 필터 칩의 종류
 */
enum class FilterChip(
    val label: String,
) {
    ALL("전체"),
    IN_PROGRESS("진행중 투표"),
    ENDED("마감된 투표"),
}

/**
 * 피드 아이템 데이터 모델
 */
@Immutable
data class FeedItem(
    val id: String,
    val profileImage: ImageModel?,
    val nickname: String,
    val category: String,
    val createdAt: String,
    val title: String,
    val content: String,
    val productImages: List<ImageModel>,
    val price: String,
    val imageAspectRatios: List<ImageAspectRatio>,
    val isVoteEnded: Boolean,
    val userVotedOptionIndex: Int?,
    val buyVoteCount: Int,
    val maybeVoteCount: Int,
    val totalVoteCount: Int,
    val isOwner: Boolean,
    val authorUserId: Long,
    val productLink: String? = null,
    val commentCount: Int = 0,
    /** 댓글이 없으면 null — 카드의 thread 라인과 미리보기를 숨긴다. */
    val latestComment: FeedCommentPreview? = null,
    /** 투표 마감 시각(epoch ms). 서버가 내려주지 않으면 null이고 타이머를 띄우지 않는다. */
    val voteClosedAtMillis: Long? = null,
) {
    /** 비회원 작성 글. 차단 대상 유저가 없다 — [GUEST_AUTHOR_USER_ID] 참고. */
    val isGuestAuthor: Boolean get() = authorUserId == GUEST_AUTHOR_USER_ID

    /** 서버가 아직 마감 처리하지 않았어도 [nowMillis]에 마감 시각이 지났으면 마감으로 본다. */
    fun isVoteEndedAt(nowMillis: Long): Boolean = isVoteEnded || (voteClosedAtMillis != null && nowMillis >= voteClosedAtMillis)
}

/**
 * 홈 화면의 UI 상태 (MVI State)
 *
 * @property userType 로그인 상태. 저장된 값을 읽기 전과 로그아웃 직후에는 [UserType.NOT_LOGGED_IN]다.
 * @property selectedTab 현재 선택된 탭
 * @property selectedFilter 현재 선택된 필터 칩
 * @property feeds 피드 목록
 * @property isLoading 로딩 상태
 * @property isNextPageLoading 다음 페이지 로딩 상태
 * @property hasNextPage 다음 페이지 존재 여부
 * @property nextCursor 다음 페이지를 위한 커서. 핫플 투표는 복합 커서 문자열이고, 나머지 탭은 feedId를 문자열로 담는다.
 * @property hasError 에러 발생 여부
 * @property showCreateNudge 투표 등록 넛지 바텀시트 표시 여부
 */
@Immutable
data class HomeUiState(
    val userType: UserType = UserType.NOT_LOGGED_IN,
    val selectedTab: HomeTab = HomeTab.Feed,
    val visibleTabs: List<HomeTab> = HomeTab.initialVisible,
    val selectedFilter: FilterChip = FilterChip.ALL,
    val voterProfileImage: ImageModel? = null,
    val allFeeds: List<FeedItem> = emptyList(),
    val selectedCategories: Set<FeedCategory> = emptySet(),
    val feeds: List<FeedItem> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isNextPageLoading: Boolean = false,
    val hasNextPage: Boolean = false,
    val nextCursor: String? = null,
    val hasError: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val deletingFeedId: String? = null,
    val showBlockDialog: Boolean = false,
    val blockingNickname: String? = null,
    val blockingUserId: Long? = null,
    val showSortSheet: Boolean = false,
    val unreadNotificationCount: Int = 0,
    val showCreateNudge: Boolean = false,
)

/**
 * 홈 화면에서 발생하는 사용자 액션 (MVI Intent)
 */
sealed interface HomeIntent {
    /** 네비게이션으로 받은 초기 탭. 같은 [requestId]는 한 번만 적용한다. */
    data class ApplyInitialTab(
        val tab: HomeTab,
        val requestId: Long,
    ) : HomeIntent

    data class OnTabSelected(
        val tab: HomeTab,
    ) : HomeIntent

    data class OnFilterSelected(
        val filter: FilterChip,
    ) : HomeIntent

    /** 투표 피드의 등록 넛지 경계가 스크롤로 화면에 들어왔다. */
    data object OnCreateNudgeAnchorReached : HomeIntent

    data object DismissCreateNudge : HomeIntent

    data object OnCreateNudgeRegisterClicked : HomeIntent

    data class OnVoteClicked(
        val feedId: String,
        val optionIndex: Int,
    ) : HomeIntent

    data class ShowDeleteDialog(
        val feedId: String,
    ) : HomeIntent

    data object DismissDeleteDialog : HomeIntent

    data class OnDeleteConfirmed(
        val feedId: String,
    ) : HomeIntent

    data class OnReportClicked(
        val feedId: String,
    ) : HomeIntent

    /** 카드의 댓글 수·최신 댓글 미리보기 탭 */
    data class OnCommentClicked(
        val feedId: String,
    ) : HomeIntent

    data class OnShareClicked(
        val feedId: String,
        val isOwner: Boolean,
    ) : HomeIntent

    data object LoadFeeds : HomeIntent

    data object RefreshUnreadCount : HomeIntent

    data object LoadNextPage : HomeIntent

    data object Refresh : HomeIntent

    data class ShowBlockDialog(
        val feedId: String,
    ) : HomeIntent

    data object DismissBlockDialog : HomeIntent

    data object OnBlockConfirmed : HomeIntent

    data class OnCategoryToggled(
        val category: FeedCategory,
    ) : HomeIntent

    data object OnAllCategorySelected : HomeIntent

    data object ShowSortSheet : HomeIntent

    data object DismissSortSheet : HomeIntent

    data class OnFeedScreenEntered(
        val firstVisibleItemIndex: Int,
    ) : HomeIntent

    data class OnFeedScreenExited(
        val lastVisibleItemIndex: Int,
        val timeSpentSeconds: Float,
    ) : HomeIntent
}

/**
 * 홈 화면의 일회성 이벤트 (MVI SideEffect)
 */
sealed interface HomeSideEffect {
    data class ShowSnackbar(
        val message: String,
        val icon: IconResource? = null,
    ) : HomeSideEffect

    data object NavigateToNotification : HomeSideEffect

    data object NavigateToProfile : HomeSideEffect

    data object NavigateToUpload : HomeSideEffect

    /**
     * 투표 완료 스낵바 — [의견 남기기]를 누르면 댓글 입력창으로 이동한다.
     */
    data class ShowVoteCompletedSnackbar(
        val feedId: Long,
        val image: ImageModel?,
    ) : HomeSideEffect

    data class NavigateToFeedComments(
        val feedId: Long,
        val focusCommentInput: Boolean,
    ) : HomeSideEffect
}
