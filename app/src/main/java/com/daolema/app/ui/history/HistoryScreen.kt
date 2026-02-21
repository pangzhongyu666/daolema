package com.daolema.app.ui.history

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.components.InfoChip
import com.daolema.app.ui.components.MoodIndicator
import com.daolema.app.ui.components.TagChip
import com.daolema.app.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    val presetTags = listOf("睡前", "午后", "清晨", "周末")

    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgPrimary)
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = 120.dp, y = (-60).dp)
                .align(Alignment.TopEnd)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(AppColors.AccentTertiary.copy(alpha = 0.18f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedTopBar(isScrolled = isScrolled)

            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::search
            )

            Spacer(Modifier.height(12.dp))

            TagFilterRow(
                tags = presetTags,
                selected = uiState.selectedTag,
                onSelect = { tag ->
                    viewModel.filterByTag(if (uiState.selectedTag == tag) null else tag)
                }
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (uiState.records.isEmpty()) {
                    item { EmptyState() }
                } else {
                    itemsIndexed(uiState.records, key = { _, r -> r.id }) { index, record ->
                        val enterDelay = (index * 40).coerceAtMost(300)
                        AnimatedRecordCard(
                            record = record,
                            dateFormat = dateFormat,
                            enterDelay = enterDelay,
                            onDelete = { viewModel.deleteRecord(record) }
                        )
                    }
                }
                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun AnimatedTopBar(isScrolled: Boolean) {
    val headerHeight by animateDpAsState(
        targetValue = if (isScrolled) 56.dp else 96.dp,
        animationSpec = tween(300, easing = EaseInOutCubic),
        label = "header_height"
    )
    val titleSize by animateFloatAsState(
        targetValue = if (isScrolled) 18f else 28f,
        animationSpec = tween(300),
        label = "title_size"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = "导管记录",
                fontSize = titleSize.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
                letterSpacing = (-0.5).sp
            )
            AnimatedVisibility(
                visible = !isScrolled,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = "记录每一次的状态与感受",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.BgSecondary)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.Search,
            contentDescription = null,
            tint = AppColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        BasicSearchTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = "搜索备注或标签...",
            modifier = Modifier.weight(1f)
        )
        AnimatedVisibility(visible = query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "清除",
                    tint = AppColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun BasicSearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(
            color = AppColors.TextPrimary,
            fontSize = 15.sp
        ),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(placeholder, color = AppColors.TextSecondary, fontSize = 15.sp)
                }
                inner()
            }
        },
        modifier = modifier
    )
}

@Composable
private fun TagFilterRow(
    tags: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            TagChip(text = "全部", isSelected = selected == null, onClick = { onSelect(null) })
        }
        items(tags) { tag ->
            TagChip(
                text = tag,
                isSelected = selected == tag,
                onClick = { onSelect(tag) }
            )
        }
    }
}

@Composable
private fun AnimatedRecordCard(
    record: Record,
    dateFormat: SimpleDateFormat,
    enterDelay: Int,
    onDelete: () -> Unit
) {
    val r = record

    var showDelete by remember { mutableStateOf(false) }
    val mood = r.mood ?: 3
    val moodColor = when (mood) {
        1 -> AppColors.MoodVeryBad
        2 -> AppColors.MoodBad
        3 -> AppColors.MoodNeutral
        4 -> AppColors.MoodGood
        5 -> AppColors.MoodVeryGood
        else -> AppColors.MoodNeutral
    }

    val scale by animateFloatAsState(
        targetValue = if (showDelete) 0.99f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.BgSecondary),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showDelete = !showDelete },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(moodColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            MoodIndicator(mood = mood, size = 24.dp)
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dateFormat.format(Date(r.timestamp)),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                r.duration?.let {
                                    InfoChip(
                                        icon = Icons.Rounded.AccessTime,
                                        label = "$it min",
                                        color = AppColors.AccentPrimary
                                    )
                                }
                                r.tags?.let {
                                    InfoChip(
                                        icon = Icons.Rounded.Label,
                                        label = it,
                                        color = AppColors.Warning
                                    )
                                }
                            }
                        }

                        Icon(
                            imageVector = if (showDelete) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = AppColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (r.note?.isNotEmpty() == true) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppColors.BgPrimary)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = r.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.TextPrimary.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showDelete,
                        enter = fadeIn() + expandVertically(animationSpec = tween(200)),
                        exit = fadeOut() + shrinkVertically(animationSpec = tween(200))
                    ) {
                        Column {
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = AppColors.BorderDefault, thickness = 0.8.dp)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        onDelete()
                                        showDelete = false
                                    },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = AppColors.Danger
                                    )
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("删除记录", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(11.dp),
            tint = color
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyState() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .graphicsLayer(scaleX = pulse, scaleY = pulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AppColors.AccentTertiary.copy(alpha = 0.15f), AppColors.AccentTertiary.copy(alpha = 0.04f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.History,
                contentDescription = null,
                tint = AppColors.AccentTertiary.copy(alpha = 0.6f),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "暂无记录",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "完成一次导管后，\n记录将会在这里展示",
            fontSize = 13.sp,
            color = AppColors.TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}
