package com.example.presentation.search

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DomainError
import com.example.presentation.R
import com.example.presentation.ui.components.CategoryChip
import com.example.presentation.ui.components.PointBottomSheet
import com.example.presentation.ui.components.PointCard
import com.example.presentation.ui.components.PrimaryButton
import com.example.presentation.ui.components.color
import com.example.presentation.ui.components.iconRes
import com.example.presentation.ui.components.labelRes
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.Spacing

/**
 * Быстрый фильтр. Добавляет слово к тексту запроса, фильтрует сервер через разбор текста.
 * allowedTypes: типы, для которых фильтр доступен.
 */
enum class QuickFilter(
    @StringRes val labelRes: Int,
    val queryWord: String,
    private val allowedTypes: Set<TypeFilter>,
) {
    FREE(
        R.string.filter_free,
        "бесплатно",
        setOf(TypeFilter.TOILET, TypeFilter.DRINKING_WATER, TypeFilter.CHANGING_TABLE),
    ),
    HAS_PAPER(
        R.string.filter_paper,
        "с бумагой",
        setOf(TypeFilter.TOILET),
    ),
    IN_SHADE(
        R.string.filter_shade,
        "в тени",
        setOf(TypeFilter.BENCH),
    ),
    ;

    /** Доступен ли фильтр для выбранного типа. Без типа недоступен. */
    fun isAvailableFor(type: TypeFilter?): Boolean = type != null && type in allowedTypes
}

/** Фильтр по типу точки. Слово добавляется к тексту запроса, разбирает его сервер. */
enum class TypeFilter(
    @StringRes val labelRes: Int,
    val queryWord: String,
) {
    TOILET(R.string.type_toilet, "туалет"),
    BENCH(R.string.type_bench, "лавка"),
    TRASH_BIN(R.string.type_trash_bin, "урна"),
    DRINKING_WATER(R.string.type_drinking_water, "фонтанчик"),
    CHANGING_TABLE(R.string.type_changing_table, "пеленальный столик"),
    RAMP(R.string.type_ramp, "пандус"),
}

/** Экран «Ближайшие туалеты» по макету Search. */
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf(setOf<QuickFilter>()) }
    var selectedType by rememberSaveable { mutableStateOf<TypeFilter?>(null) }
    var selectedPointId by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit(
        text: String,
        filters: Set<QuickFilter>,
        type: TypeFilter?,
    ) {
        val full =
            (listOf(text.trim(), type?.queryWord.orEmpty()) + filters.map { it.queryWord })
                .filter { it.isNotBlank() }
                .joinToString(" ")
        viewModel.search(full)
    }

    Scaffold(
        modifier = modifier,
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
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
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = stringResource(R.string.search_clear),
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit(query, selected, selectedType) }),
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                QuickFilter.entries.forEach { filter ->
                    CategoryChip(
                        label = stringResource(filter.labelRes),
                        selected = filter in selected,
                        enabled = filter.isAvailableFor(selectedType),
                        onClick = {
                            if (filter.isAvailableFor(selectedType)) {
                                selected = if (filter in selected) selected - filter else selected + filter
                                submit(query, selected, selectedType)
                            }
                        },
                    )
                }
                TypeFilter.entries.forEach { type ->
                    CategoryChip(
                        label = stringResource(type.labelRes),
                        selected = selectedType == type,
                        onClick = {
                            selectedType = if (selectedType == type) null else type
                            // Снимаем быстрые фильтры, которые не подходят новому типу
                            selected = selected.filter { it.isAvailableFor(selectedType) }.toSet()
                            submit(query, selected, selectedType)
                        },
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (val current = state) {
                    SearchUiState.Idle -> CenterText(R.string.search_hint)

                    SearchUiState.Loading ->
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                        )

                    SearchUiState.Empty -> CenterText(R.string.search_nothing_found)

                    is SearchUiState.Content -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (current.isFromCache) {
                                Text(
                                    text = stringResource(R.string.offline_banner),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                )
                            }
                            Text(
                                text =
                                    stringResource(
                                        R.string.search_found_count,
                                        current.points.size,
                                    ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                            ) {
                                items(current.points, key = { it.id }) { point ->
                                    PointCard(
                                        point = point,
                                        onClick = { selectedPointId = point.id },
                                    )
                                }
                            }
                        }
                        val selectedPoint = current.points.firstOrNull { it.id == selectedPointId }
                        selectedPoint?.let { point ->
                            val dark = isSystemInDarkTheme()
                            val typeName = stringResource(point.type.labelRes())
                            val hasName = point.name.isNotBlank()
                            val distanceText = stringResource(R.string.point_distance, point.distanceMeters)
                            PointBottomSheet(
                                onDismiss = { selectedPointId = null },
                                title = if (hasName) point.name else typeName,
                                subtitle = if (hasName) "$distanceText · $typeName" else distanceText,
                                iconRes = point.type.iconRes(),
                                iconColor = point.type.color(dark),
                                verifiedText = null,
                            )
                        }

                    }

                    is SearchUiState.Error ->
                        Column(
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

            Button(
                onClick = viewModel::emergency,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(ComponentSize.emergencyHeight),
                shape = CircleShape,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
            ) {
                Text(
                    text = stringResource(R.string.search_emergency),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun CenterText(
    @StringRes textRes: Int,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun errorText(error: DomainError): String =
    stringResource(
        when (error) {
            DomainError.NoNetwork -> R.string.search_error_network
            DomainError.Timeout -> R.string.search_error_timeout
            is DomainError.Server -> R.string.search_error_server
            is DomainError.InvalidInput -> R.string.search_error_input
            DomainError.LocationUnavailable -> R.string.search_error_location
            DomainError.Unauthorized, DomainError.NotFound, DomainError.Unknown -> R.string.search_error_unknown
        },
    )
