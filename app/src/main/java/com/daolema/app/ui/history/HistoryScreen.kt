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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.theme.TextPrimary
import java.text.SimpleDateFormat
import java.util.*

// ─── Design Tokens ────────────────────────────────────────────────────────────

private val SurfaceCard      = Color(0xFF1E1E2A)
private val AccentTeal       = Color(0xFF2EC4B6)
private val AccentAmber      = Color(0xFFFF9F1C)
private val AccentRose       = Color(0xFFFF4D6D)
private val NeutralMid       = Color(0xFF6B6B80)
private val TextDark         = Color(0xFFEAE8F0)
private val DividerColor     = Color(0xFF2A2A3A)
private val BackgroundPage   = Color(0xFF13131C)

private val moodColors = mapOf(
    1 to AccentRose,
    2 to Color(0xFFFF6B8A),
    3 to AccentAmber,
    4 to AccentTeal,
    5 to Color(0xFF06D6A0)
)

private val moodLabels = mapOf(
    1 to "😰", 2 to "😟", 3 to "😐", 4 to "🙂", 5 to "😌"
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    val presetTags = listOf("睡前", "午后", "清晨", "周末")

    // Collapse header on scroll
    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPage)
    ) {
        // Decorative ambient blob (top-right)
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = 120.dp, y = (-60).dp)
                .align(Alignment.TopEnd)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentTeal.copy(alpha = 0.18f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Collapsible Header ──────────────────────────────────────────
            AnimatedTopBar(isScrolled = isScrolled)

            // ── Search Bar ─────────────────────────────────────────────────
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::search
            )

            Spacer(Modifier.height(12.dp))

            // ── Tag Filter Row ─────────────────────────────────────────────
            TagFilterRow(
                tags = presetTags,
                selected = uiState.selectedTag,
                onSelect = { tag ->
                    viewModel.filterByTag(if (uiState.selectedTag == tag) null else tag)
                }
            )

            Spacer(Modifier.height(16.dp))

            // ── Records ────────────────────────────────────────────────────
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

// ─── Animated Top Bar ─────────────────────────────────────────────────────────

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
                color = TextDark,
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
                    color = NeutralMid,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

// ─── Search Bar ───────────────────────────────────────────────────────────────

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.Search,
            contentDescription = null,
            tint = NeutralMid,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        BasicSearchTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = "搜索备注或标签…",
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
                    tint = NeutralMid,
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
            color = TextDark,
            fontSize = 15.sp
        ),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(placeholder, color = NeutralMid, fontSize = 15.sp)
                }
                inner()
            }
        },
        modifier = modifier
    )
}

// ─── Tag Filter Row ───────────────────────────────────────────────────────────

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
            TagChip(label = "全部", isSelected = selected == null, onClick = { onSelect(null) })
        }
        items(tags) { tag ->
            TagChip(
                label = tag,
                isSelected = selected == tag,
                onClick = { onSelect(tag) }
            )
        }
    }
}

@Composable
private fun TagChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) AccentTeal else SurfaceCard,
        animationSpec = tween(200),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else NeutralMid,
        animationSpec = tween(200),
        label = "chip_text"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// ─── Record Card ──────────────────────────────────────────────────────────────

@Composable
private fun AnimatedRecordCard(
    record: Any, // Replace with your actual record type
    dateFormat: SimpleDateFormat,
    enterDelay: Int,
    onDelete: () -> Unit
) {
    // Cast to your actual data class fields
    val r = record as Record  // adjust import as needed

    var showDelete by remember { mutableStateOf(false) }
    val mood = r.mood ?: 3
    val moodColor = moodColors[mood] ?: AccentAmber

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
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column {
                // Colored accent strip at top
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(moodColor.copy(alpha = 0.8f), moodColor.copy(alpha = 0.2f))
                            )
                        )
                )

                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showDelete = !showDelete },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mood Badge
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(moodColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = moodLabels[mood] ?: "😐",
                                fontSize = 20.sp
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dateFormat.format(Date(r.timestamp)),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetaChip(
                                    icon = Icons.Rounded.AccessTime,
                                    label = "${r.duration ?: 0} min",
                                    color = AccentTeal
                                )
                                if (r.tags != null) {
                                    MetaChip(
                                        icon = Icons.Rounded.Label,
                                        label = r.tags,
                                        color = AccentAmber
                                    )
                                }
                            }
                        }

                        // Expand indicator
                        Icon(
                            imageVector = if (showDelete) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = NeutralMid,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Note
                    if (r.note?.isNotEmpty() == true) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0D0D15))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = r.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextDark.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Delete Panel
                    AnimatedVisibility(
                        visible = showDelete,
                        enter = fadeIn() + expandVertically(animationSpec = tween(200)),
                        exit = fadeOut() + shrinkVertically(animationSpec = tween(200))
                    ) {
                        Column {
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = DividerColor, thickness = 0.8.dp)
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
                                        contentColor = AccentRose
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

// ─── Meta Chip ────────────────────────────────────────────────────────────────

@Composable
private fun MetaChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color
) {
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

// ─── Empty State ──────────────────────────────────────────────────────────────

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Animated circle with icon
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

        Box(
            modifier = Modifier
                .size(88.dp)
                .graphicsLayer(scaleX = pulse, scaleY = pulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentTeal.copy(alpha = 0.15f), AccentTeal.copy(alpha = 0.04f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.History,
                contentDescription = null,
                tint = AccentTeal.copy(alpha = 0.6f),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "暂无记录",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "完成一次导管护理后，\n记录将会在这里展示",
            fontSize = 13.sp,
            color = NeutralMid,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}