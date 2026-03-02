package com.jie.ondot.feature.trace.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.feature.home.toRelativeTime
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.utils.default

@Composable
fun TraceLazyColumn(
    name: String,
    historyList: List<Status>,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    Column(modifier = modifier.fillMaxSize()) {
        ODText(
            text = "${name}의 흔적",
            modifier = Modifier.padding(horizontal = 32.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (historyList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ODText(
                    text = "흔적이 없어요",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ColorGray.Gray_500
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(start = 32.dp, end = 32.dp, bottom = 32.dp)
            ) {
                items(historyList) { status ->
                    TraceItem(status = status)
                }
            }
        }
    }
}

@Composable
fun TraceItem(
    modifier: Modifier = Modifier,
    status: Status,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ODText(
            text = status.emoji.default(),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            status.sentAt?.let {
                ODText(
                    text = it.toRelativeTime(),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}
