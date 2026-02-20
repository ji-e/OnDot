package com.jie.ondot.utils

fun String?.formatWithCommas(): String {
    if (this.isNullOrEmpty()) return ""

    // 음수 부호 확인
    val isNegative = this.startsWith("-")
    val numberWithoutSign = if (isNegative) this.substring(1) else this

    if (numberWithoutSign.isEmpty()) return ""

    // 콤마 추가
    val reversed = numberWithoutSign.reversed()
    val withCommas = reversed.chunked(3).joinToString(",")
    val formatted = withCommas.reversed()

    // 음수면 부호 다시 붙이기
    return if (isNegative) "-$formatted" else formatted
}

fun String.formatRemoveCommas(): String {
    return replace(",", "")
}
