package com.jie.ondot.feature.trace.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.feature.home.toRelativeTime
import com.jie.ondot.model.Status

@Composable
fun TraceLazyColumn(
    historyList: List<Status>,
    modifier: Modifier = Modifier
){
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        items(historyList) { status ->
            TraceItem(status = status)
        }
    }
}

@Composable
fun TraceItem(
    modifier: Modifier = Modifier,
    status: Status
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ODText(
            text = status.emoji ?: "",
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            ODText(
                text = "점을 찍었어요",
                fontSize = 16.sp
            )
            status.sentAt?.let {
                ODText(
                    text = it.toRelativeTime(),
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
            }
        }
    }
}
