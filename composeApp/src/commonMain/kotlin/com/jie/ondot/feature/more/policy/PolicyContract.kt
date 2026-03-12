package com.jie.ondot.feature.more.policy

import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.base.UiState

data class PolicyUiState(
    val url: String =
//        "https://google.com"
        "https://unruly-amphibian-e61.notion.site/Ondot-32032a39c95f80149651f97d43b49d2b?source=copy_link" // Placeholder URL
) : UiState

sealed interface PolicySideEffect : UiSideEffect {
    data object NavigateBack : PolicySideEffect
}
