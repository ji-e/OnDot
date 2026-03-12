package com.jie.ondot.feature.more.component

enum class MoreEnum(
    val displayName: String,
) {
    MANAGEMENT_MEMBER(
        displayName = "구성원 관리",
    ),
    SETTING_NOTIFICATION(
        displayName = "알림 설정",
    ),
    NOTICE(
        displayName = "공지사항",
    ),
    FAQ(
        displayName = "문의하기",
    ),
    POLICY(
        displayName = "약관 및 정책",
    ),
    MY_SETTING(
        displayName = "계정 설정",
    ),
    ;

    companion object {
        val member: List<MoreEnum>
            get() = listOf(
                MANAGEMENT_MEMBER,
            )

        val help: List<MoreEnum>
            get() = listOf(
                NOTICE,
//                FAQ,
                POLICY
            )

        val setting: List<MoreEnum>
            get() = listOf(
                MY_SETTING,
                SETTING_NOTIFICATION
            )
    }
}