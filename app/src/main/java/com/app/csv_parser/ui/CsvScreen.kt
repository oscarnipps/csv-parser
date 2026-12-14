package com.app.csv_parser.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.app.csv_parser.R
import com.app.csv_parser.domain.model.SyncError
import kotlinx.coroutines.flow.flowOf

private const val HEADER_KEY = "header"
private const val CONTENT_TYPE_HEADER = "header"
private const val CONTENT_TYPE_ITEM = "item"

@Composable
fun CsvScreen(
    modifier: Modifier = Modifier,
    viewModel: CsvViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val items = viewModel.items.collectAsLazyPagingItems()

    CsvScreenContent(
        state = state,
        items = items,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvScreenContent(
    state: UiState,
    items: LazyPagingItems<CsvUiModel>,
    onEvent: (UiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.screen_title)) }) },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        val onRetry = { onEvent(UiEvent.Retry) }

        val hasRows = items.itemCount > 0

        val firstPageLoading = !hasRows && items.loadState.refresh is LoadState.Loading

        when {
            hasRows -> CsvItemsList(
                state = state,
                items = items,
                onRetry = onRetry,
                modifier = contentModifier
            )

            firstPageLoading || state is UiState.Loading -> LoadingScreen(modifier = contentModifier)

            state is UiState.Error -> ErrorScreen(
                error = state.error,
                onRetry = onRetry,
                modifier = contentModifier
            )

            else -> IdleScreen(
                onFetch = { onEvent(UiEvent.FetchContent) },
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun IdleScreen(onFetch: () -> Unit, modifier: Modifier = Modifier) {
    CenteredColumn(modifier) {
        Text(text = stringResource(R.string.idle_message), textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onFetch) { Text(stringResource(R.string.fetch_content)) }
    }
}

@Composable
private fun LoadingScreen(modifier: Modifier = Modifier) {
    CenteredColumn(modifier) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.loading_message))
    }
}

@Composable
private fun ErrorScreen(error: SyncError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    CenteredColumn(modifier) {
        Text(
            text = stringResource(error.messageRes()),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(R.string.try_again)) }
    }
}

@Composable
private fun CenteredColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}


@Composable
private fun CsvItemsList(
    state: UiState,
    items: LazyPagingItems<CsvUiModel>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (state is UiState.Loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

        if (state is UiState.Error) InlineError(error = state.error, onRetry = onRetry)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item(key = HEADER_KEY, contentType = CONTENT_TYPE_HEADER) {
                Header(
                    rowCount = items.itemCount,
                    skippedRows = (state as? UiState.Content)?.skippedRows ?: 0,
                )
            }
            items(
                count = items.itemCount,
                key = items.itemKey { csvItem -> csvItem.id },
                contentType = items.itemContentType { CONTENT_TYPE_ITEM },
            ) { index ->
                val item = items[index]
                if (item != null) CsvItem(uiModel = item) else CsvRowPlaceholder()
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun Header(rowCount: Int, skippedRows: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = stringResource(R.string.header_rows, rowCount),
            style = MaterialTheme.typography.titleMedium
        )
        if (skippedRows > 0) {
            Text(
                text = stringResource(R.string.header_skipped, skippedRows),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InlineError(error: SyncError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            /*text = stringResource(
                R.string.partial_load_message,
                stringResource(error.messageRes())
            ),*/
            text = stringResource(error.messageRes()),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) { Text(stringResource(R.string.try_again)) }
    }
}

@Composable
private fun CsvItem(uiModel: CsvUiModel, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(
            imageUrl = uiModel.imageUrl,
            contentDescription = stringResource(R.string.avatar_description, uiModel.fullName)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = uiModel.fullName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.date_of_birth, uiModel.dateOfBirth),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(R.string.issue_count, uiModel.issueCount),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun Avatar(imageUrl: String?, contentDescription: String, modifier: Modifier = Modifier) {
    val placeholderColor = MaterialTheme.colorScheme.surfaceVariant

    val placeholder = remember(placeholderColor) { ColorPainter(placeholderColor) }

    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape),
    )
}

@Composable
private fun CsvRowPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
    )
}

private fun SyncError.messageRes(): Int = when (this) {
    SyncError.NETWORK -> R.string.error_network

    SyncError.SERVER -> R.string.error_server

    SyncError.INVALID_FILE -> R.string.error_invalid_file

    SyncError.STORAGE -> R.string.error_storage

    SyncError.UNKNOWN -> R.string.error_unknown
}


private val items = listOf(
    CsvUiModel(
        id = 2,
        fullName = "Theo Jansen",
        dateOfBirth = "Jan 2, 1978",
        issueCount = 5,
        imageUrl = null
    ),
    CsvUiModel(
        id = 3,
        fullName = "Fiona de Vries",
        dateOfBirth = "Nov 12, 1950",
        issueCount = 7,
        imageUrl = null
    ),
)

@Composable
private fun previewItems(items: List<CsvUiModel>): LazyPagingItems<CsvUiModel> =
    remember(items) { flowOf(PagingData.from(items)) }.collectAsLazyPagingItems()

@Preview(showBackground = true)
@Composable
private fun IdlePreview() = MaterialTheme {
    CsvScreenContent(
        state = UiState.Idle,
        items = previewItems(emptyList()),
        onEvent = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() = MaterialTheme {
    CsvScreenContent(
        state = UiState.Error(SyncError.NETWORK),
        items = previewItems(emptyList()),
        onEvent = {})
}

@Preview(showBackground = true)
@Composable
private fun ListWithErrorPreview() = MaterialTheme {
    CsvScreenContent(
        state = UiState.Error(SyncError.NETWORK),
        items = previewItems(items),
        onEvent = {})
}

@Preview(showBackground = true)
@Composable
private fun ListCompletedPreview() = MaterialTheme {
    CsvScreenContent(
        state = UiState.Content(skippedRows = 3),
        items = previewItems(items),
        onEvent = {})
}