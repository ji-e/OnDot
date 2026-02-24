package com.jie.ondot.feature.home

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.model.StatusEmoji

data class HomeUiState(
    val statusEmoji: Emoji? = null,
//    val emojiList: List<Emoji> = emptyList(),
//    val familyMemberList: List<FamilyMember> = emptyList(),
    val partnerUid: String = "",
    val partnerName: String = "",
) : BaseUiState {
    val emojiList = StatusEmoji.emojiList
    val familyMemberList = listOf(
        FamilyMember(
            uid = "1",
            name = "아빠",
            status = Status(emoji = "😊")
        ),
        FamilyMember(
            uid = "2",
            name = "엄마",
        ),
        FamilyMember(
            uid = "3",
            name = "동생",
            status = Status(emoji = "●")
        )
    )
}
