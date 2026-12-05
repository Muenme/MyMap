package com.example.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DomainError
import com.example.domain.model.SearchText
import com.example.presentation.R
import com.example.presentation.ui.components.PointCard
import com.example.presentation.ui.components.PrimaryButton
import com.example.presentation.ui.theme.Spacing

/** Экран поиска: текст, кнопка режима отчаяния, результаты и все состояния. */
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val canSearch = SearchText.from(query) != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = Spacing.md),
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_input_hint)) },
            singleLine = true,
        )

        PrimaryButton(
            text = stringResource(R.string.search_button),
            onClick = { viewModel.search(query) },
            modifier = Modifier.fillMaxWidth(),
            enabled = canSearch,
        )

        Button(
            onClick = viewModel::emergency,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) {
            Text(
                text = stringResource(R.string.search_emergency),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val current = state) {
                SearchUiState.Idle -> Text(
                    text = stringResource(R.string.search_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center),
                )

                SearchUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )

                SearchUiState.Empty -> Text(
                    text = stringResource(R.string.search_nothing_found),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center),
                )

                is SearchUiState.Content -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    items(current.points, key = { it.id }) { point ->
                        PointCard(point = point)
                    }
                }

                is SearchUiState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Text(
                        text = errorText(current.error),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    PrimaryButton(
                        text = stringResource(R.string.search_retry),
                        onClick = viewModel::retry,
                    )
                }
            }
        }
    }
}

@Composable
private fun errorText(error: DomainError): String = stringResource(
    when (error) {
        DomainError.NoNetwork -> R.string.search_error_network
        DomainError.Timeout -> R.string.search_error_timeout
        is DomainError.Server -> R.string.search_error_server
        is DomainError.InvalidInput -> R.string.search_error_input
        DomainError.LocationUnavailable -> R.string.search_error_location
        DomainError.Unauthorized, DomainError.NotFound, DomainError.Unknown -> R.string.search_error_unknown
    },
)