package com.jie.ondot.feature.more.notice

import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.base.UiState

data class NoticeUiState(
    val url: String = "https://unruly-amphibian-e61.notion.site/32132a39c95f80e7bdd0e809653dd400?source=copy_link"
) : UiState

sealed interface NoticeSideEffect : UiSideEffect {
    data object NavigateBack : NoticeSideEffect
}
