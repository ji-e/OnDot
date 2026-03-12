package com.jie.ondot.model

import kotlinx.serialization.Serializable

@Serializable
data class AppVersionConfig(
    val latestVersion: String = "",
    val minVersion: String = "",
    val storeUrl: String = ""
)
