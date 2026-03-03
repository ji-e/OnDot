package com.jie.ondot

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController(senderUid: String? = null) = ComposeUIViewController { 
    App(initialSenderUid = senderUid) 
}