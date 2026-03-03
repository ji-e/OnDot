package com.jie.ondot.feature.trace

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.trace.component.Calendar
import com.jie.ondot.feature.trace.component.TraceHeader
import com.jie.ondot.feature.trace.component.TraceLazyColumn
import com.jie.ondot.model.Status
import com.jie.ondot.theme.OnDotTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun TraceScreen(
    navController: NavController,
    viewModel: TraceViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
    ) { uiState ->
        TraceScreenContent(
            uiState = uiState,
            onPrevMonth = { /* ViewModel action if needed */ },
            onNextMonth = { /* ViewModel action if needed */ }
        )
    }
}

@Composable
fun TraceScreenContent(
    uiState: TraceUiState,
    initialMonth: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()).let {
        LocalDate(it.year, it.month, 1)
    },
    onPrevMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
) {
    var currentMonth by remember(initialMonth) {
        mutableStateOf(initialMonth)
    }
    var selectedDate by remember {
        mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault()))
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var isProgrammaticScrolling by remember { mutableStateOf(false) }

    LaunchedEffect(listState, uiState.historyList) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { index ->
                if (!isProgrammaticScrolling && index in uiState.historyList.indices) {
                    uiState.historyList[index].sentAt?.let { timestamp ->
                        val date = Instant.fromEpochMilliseconds(timestamp)
                            .toLocalDateTime(TimeZone.currentSystemDefault())
                            .date
                        if (selectedDate != date) {
                            selectedDate = date
                            if (currentMonth.month != date.month || currentMonth.year != date.year) {
                                currentMonth = LocalDate(date.year, date.month, 1)
                            }
                        }
                    }
                }
            }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(bottom = 80.dp)
    ) {
        ODTopBar(
            title = TopBarItem.Title(""),
            readingItem = null,
            trailingCustomItem = TopBarItem.TrailingCustomItem {
                TraceHeader(
                    modifier = Modifier.padding(end = 20.dp),
                    currentMonth = currentMonth,
                    historyList = uiState.historyList,
                    onPrevMonth = {
                        currentMonth = currentMonth.minus(1, DateTimeUnit.MONTH)
                        onPrevMonth()
                    },
                    onNextMonth = {
                        currentMonth = currentMonth.plus(1, DateTimeUnit.MONTH)
                        onNextMonth()
                    }
                )
            }
        )

        Calendar(
            currentMonth = currentMonth,
            historyList = uiState.historyList,
            selectedDate = selectedDate,
            onDateSelected = { date ->
                selectedDate = date
                val index = uiState.historyList.indexOfFirst { status ->
                    status.sentAt?.let { timestamp ->
                        Instant.fromEpochMilliseconds(timestamp)
                            .toLocalDateTime(TimeZone.currentSystemDefault())
                            .date == date
                    } ?: false
                }
                if (index != -1) {
                    scope.launch {
                        isProgrammaticScrolling = true
                        listState.animateScrollToItem(index)
                        isProgrammaticScrolling = false
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        TraceLazyColumn(
            name = "나",
            historyList = uiState.historyList,
            listState = listState
        )
    }
}

@Preview
@Composable
fun TraceScreenPreview() {
    val timeZone = TimeZone.currentSystemDefault()
    val previewMonth = LocalDate(2026, 2, 25)
    val now = previewMonth.atStartOfDayIn(timeZone)

    val mockHistory = listOf(
        Status(emoji = "😊", sentAt = now.toEpochMilliseconds()),
        Status(
            emoji = "😴",
            sentAt = now.minus(1, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        ),
        Status(
            emoji = "😐",
            sentAt = now.minus(2, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        ),
        Status(
            emoji = "•",
            sentAt = now.minus(4, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        ),
    )

    OnDotTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            TraceScreenContent(
                uiState = TraceUiState(historyList = mockHistory),
                initialMonth = previewMonth
            )
        }
    }
}
