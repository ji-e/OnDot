package com.jie.ondot.feature.home

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.FamilyMember

data class HomeUiState(
    val statusEmoji: Emoji? = null,
    val emojiList: List<Emoji> = emptyList(),
    val familyMemberList: List<FamilyMember> = emptyList(),
    val partnerUid: String = "",
    val partnerName: String = "",
) : BaseUiState
