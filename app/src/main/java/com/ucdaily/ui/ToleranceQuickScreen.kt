package com.ucdaily.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ucdaily.R
import com.ucdaily.data.FoodTag
import com.ucdaily.data.FoodTolerance
import kotlin.math.roundToInt

/**
 * 快速调整页（耐受 Tab → 快速调整，二级全屏页）：
 * - 布局与耐受页一致：三个类别框（绿=可耐受 / 红=不耐受 / 黄=尝试），框内为食物标签；
 * - 点某个食物标签 → 类别快捷按钮弹出在标签正上方（绘制在该类别框之内，图层位于框内、被框裁剪）：
 *   其它两个类别（不含当前类别）的纯色圆点，点哪个把该食物移入哪个类别；
 * - 长按某个食物标签 → 标签右上角出现 X 角标（与耐受页同款），点角标删除该标签；
 * - 顶部搜索框按食物名实时过滤（匹配片段高亮、搜索时回到顶部，快速定位）。
 */
@Composable
fun ToleranceQuickScreen(
    state: MealUiState,
    onSetTolerance: (String, FoodTolerance) -> Unit,
    onDeleteFood: (String) -> Unit,
    onBack: () -> Unit
) {
    val p = ucPalette()
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()
    /** 当前选中的食物标签（其正上方显示类别快捷按钮）；null = 未选中 */
    var selectedName by remember { mutableStateOf<String?>(null) }
    /** 长按进入"待删除"的标签（右上角显示 X 角标）；null = 无 */
    var armedName by remember { mutableStateOf<String?>(null) }
    /** 各标签的 LayoutCoordinates 实例（位置就地更新）——供类别框计算选中标签的框内相对位置 */
    val chipCoords = remember { mutableMapOf<String, LayoutCoordinates>() }

    // 过滤：名称包含搜索词（忽略大小写）；搜索词为空 = 全部
    val keyword = query.trim()
    val filtered: List<FoodTag> = if (keyword.isEmpty()) {
        state.foodTags
    } else {
        state.foodTags.filter { it.name.contains(keyword, ignoreCase = true) }
    }

    // 快速定位：搜索词变化且有匹配时回到顶部——过滤后第一个匹配项就在列表最上方
    LaunchedEffect(keyword) {
        if (keyword.isNotEmpty() && filtered.isNotEmpty()) {
            scrollState.animateScrollTo(0)
        }
    }

    // 选中的标签被删除或被搜索过滤掉后收起快捷按钮/删除角标
    LaunchedEffect(filtered) {
        val sel = selectedName
        if (sel != null && filtered.none { it.name == sel }) selectedName = null
        val armed = armedName
        if (armed != null && filtered.none { it.name == armed }) armedName = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部标题栏（统一样式）：返回 + 标题 + 右侧食物总数
            SecondaryTopBar(
                onBack = onBack,
                title = stringResource(R.string.tolerance_quick_title),
                trailing = stringResource(R.string.tolerance_types_count, state.foodTags.size)
            )

            // 搜索框：图标 + 输入框 + 清除按钮
            val searchShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 10.dp)
                    .softShadow(elevation = 2.dp, shape = searchShape)
                    .clip(searchShape)
                    .background(p.surface)
                    .border(1.dp, p.ring, searchShape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.tolerance_quick_search),
                        modifier = Modifier.size(18.dp),
                        tint = p.text2
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            // 点清除按钮后再输入：保持键盘/焦点在输入框上
                            focusRequester.requestFocus()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .padding(vertical = 13.dp),
                        singleLine = true,
                        cursorBrush = SolidColor(p.primary),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = p.text,
                            fontSize = 14.sp
                        ),
                        // 本工程的 foundation 版 BasicTextField 无 placeholder 参数：
                        // 用 decorationBox 在文本为空时绘制占位提示
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.tolerance_quick_search_placeholder),
                                        fontSize = 14.sp,
                                        color = p.text2
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    if (query.isNotEmpty()) {
                        // 清除按钮：清空搜索词（输入框保持焦点，可继续输入）
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.tolerance_quick_clear),
                            modifier = Modifier
                                .size(20.dp)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(p.surface2)
                                .clickable {
                                    query = ""
                                    focusRequester.requestFocus()
                                },
                            tint = p.text2
                        )
                    }
                }
            }

            // 底部提示
            Text(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                text = stringResource(R.string.tolerance_quick_hint),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 三个类别框（与耐受页同款分区卡；普通 Column+verticalScroll，与耐受页一致）
            // 本工程的 foundation 版 Column 无 contentPadding 参数：改为在滚动区内加内边距
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.foodTags.isEmpty()) {
                    // 还没有任何食物
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🥗", style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.tolerance_empty_title),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.tolerance_empty_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (filtered.isEmpty()) {
                    // 搜索无结果
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔍", style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.tolerance_quick_no_result),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    // 三个分区：可耐受 / 不耐受 / 尝试（状态色分区卡片，区内为对应 tag）
                    TOLERANCE_ORDER.forEach { tol ->
                        val tags = filtered.filter {
                            FoodTolerance.fromValue(it.tolerance) == tol
                        }
                        QuickSection(
                            tolerance = tol,
                            tags = tags,
                            counts = state.foodTagCounts,
                            keyword = keyword,
                            selectedName = selectedName,
                            armedName = armedName,
                            chipCoords = chipCoords,
                            onChipPositioned = { name, coords -> chipCoords[name] = coords },
                            onChipTap = { name ->
                                if (armedName == name) {
                                    // 角标已显示时再点标签 = 收起角标
                                    armedName = null
                                } else {
                                    // 再点同一个标签 = 收起快捷按钮；点其它标签 = 切换
                                    armedName = null
                                    selectedName = if (selectedName == name) null else name
                                }
                            },
                            onChipLongPress = { name ->
                                // 长按 = 删除模式：右上角出现 X 角标（再长按同一个 = 收起）；同时收起快捷按钮
                                selectedName = null
                                armedName = if (armedName == name) null else name
                            },
                            onSet = { name, t ->
                                selectedName = null
                                onSetTolerance(name, t)
                            },
                            onDelete = { name ->
                                armedName = null
                                onDeleteFood(name)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 快速调整页的类别分区：与耐受页同款卡片（状态色浅底 + 同色描边 + 色点标题 + 数量），
 * 区内食物标签可点选；选中标签的类别快捷按钮绘制在本卡片之内（图层位于框内，被圆角裁剪）。
 */
@Composable
private fun QuickSection(
    tolerance: FoodTolerance,
    tags: List<FoodTag>,
    counts: Map<String, Int>,
    keyword: String,
    selectedName: String?,
    /** 长按进入"待删除"的标签名（右上角显示 X 角标） */
    armedName: String?,
    /** 各标签的 LayoutCoordinates 实例（位置就地更新） */
    chipCoords: Map<String, LayoutCoordinates>,
    onChipPositioned: (String, LayoutCoordinates) -> Unit,
    onChipTap: (String) -> Unit,
    onChipLongPress: (String) -> Unit,
    onSet: (String, FoodTolerance) -> Unit,
    onDelete: (String) -> Unit
) {
    val color = toleranceColor(tolerance)
    val p = ucPalette()
    val shape = RoundedCornerShape(16.dp)
    /** 本卡片自己的 LayoutCoordinates 实例（位置就地更新）——计算标签在框内的相对位置 */
    val cardCoords = remember { mutableStateOf<LayoutCoordinates?>(null) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(elevation = 2.dp, shape = shape)
            .clip(shape)
            .background(toleranceSoft(tolerance))
            .border(1.dp, color, shape)
            .onGloballyPositioned { cardCoords.value = it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 分区标题：色点 + 名称 + 数量
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(tolerance.labelRes),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.tolerance_types_count, tags.size),
                    fontSize = 10.5.sp,
                    color = p.text2
                )
            }
            if (tags.isEmpty()) {
                Text(
                    text = stringResource(R.string.tolerance_empty_section),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                TagFlowRow(
                    hSpacing = 8.dp,
                    vSpacing = 8.dp
                ) {
                    tags.forEach { tag ->
                        key(tag.name) {
                            QuickChip(
                                tag = tag,
                                count = counts[tag.name] ?: 0,
                                keyword = keyword,
                                selected = selectedName == tag.name,
                                showDelete = armedName == tag.name,
                                onPositioned = { coords -> onChipPositioned(tag.name, coords) },
                                onTap = { onChipTap(tag.name) },
                                onLongPress = { onChipLongPress(tag.name) },
                                onDelete = { onDelete(tag.name) }
                            )
                        }
                    }
                }
            }
        }

        // 快捷按钮：绘制在本类别框之内（图层位于框内，被卡片圆角裁剪），
        // 位置 = 选中标签相对卡片的位置（标签正上方 8dp，水平与标签中心对齐）
        val sel = selectedName
        if (sel != null) {
            val card = cardCoords.value
            val chip = chipCoords[sel]
            val tag = tags.firstOrNull { it.name == sel }
            if (card != null && chip != null && tag != null) {
                val chipLocal = chip.localToRoot(Offset.Zero) - card.localToRoot(Offset.Zero)
                QuickActionPopup(
                    current = FoodTolerance.fromValue(tag.tolerance),
                    chipLocal = chipLocal,
                    chipWidth = chip.size.width,
                    onSet = { t -> onSet(sel, t) }
                )
            }
        }
    }
}

/**
 * 快速调整页的食物标签（药丸 + 名称 + 计数，与耐受页 tag 同款）：
 * - 轻点 = 选中（标签正上方弹出类别快捷按钮）；选中态 = 加粗描边 + 状态浅色底；
 * - 长按 = 删除模式，标签右上角出现 X 角标（与耐受页同款），点角标删除。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickChip(
    tag: FoodTag,
    count: Int,
    keyword: String,
    selected: Boolean,
    /** 长按进入"待删除"：右上角显示 X 角标 */
    showDelete: Boolean,
    onPositioned: (LayoutCoordinates) -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onDelete: () -> Unit
) {
    val p = ucPalette()
    val haptics = LocalHapticFeedback.current
    val tol = FoodTolerance.fromValue(tag.tolerance)
    val color = toleranceColor(tol)
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .onGloballyPositioned { coords -> onPositioned(coords) }
            .combinedClickable(
                onClick = onTap,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
    ) {
        // 药丸视觉（裁剪在内部，角标可超出药丸范围绘制）
        Box(
            modifier = Modifier
                .clip(shape)
                .border(if (selected) 2.dp else 1.5.dp, color, shape)
                .background(if (selected) toleranceSoft(tol) else p.surface)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = highlightedFoodName(tag.name, keyword),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
                if (count > 0) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "×$count",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = color.copy(alpha = 0.65f)
                    )
                }
            }
        }
        // 右上角 X 角标（长按待删除状态，与耐受页同款）
        if (showDelete) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-4).dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .border(1.dp, MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.common_delete),
                    modifier = Modifier.size(10.dp),
                    tint = Color.White
                )
            }
        }
    }
}

/**
 * 选中食物标签正上方的类别快捷按钮（绘制在类别框内，被卡片圆角裁剪）：
 * 其它两个类别（不含当前类别）的纯色圆点、无文字，点哪个把食物移入哪个；
 * 水平方向与标签中心对齐；垂直方向固定在标签上方 8dp 处（距框顶至少 2dp）。
 * chipLocal / chipWidth 为标签相对卡片的左上位置与宽度（px）。
 */
@Composable
private fun QuickActionPopup(
    current: FoodTolerance,
    chipLocal: Offset,
    chipWidth: Int,
    onSet: (FoodTolerance) -> Unit
) {
    val p = ucPalette()
    val d = LocalDensity.current
    /** 快捷按钮实测宽高（0 = 首帧未测） */
    var popupW by remember { mutableStateOf(0f) }
    var popupH by remember { mutableStateOf(0f) }
    // 首帧估算：2 个 22dp 圆点 + 1 个 6dp 间距 + 8dp 内边距 + 2dp 描边 = 60dp
    val w = if (popupW > 0f) popupW else with(d) { 60.dp.toPx() }
    val h = if (popupH > 0f) popupH else with(d) { 34.dp.toPx() }
    val gap = with(d) { 8.dp.toPx() }
    val centerX = chipLocal.x + chipWidth / 2f
    // 标签正上方：水平方向与标签中心对齐
    val x = centerX - w / 2f
    val y = (chipLocal.y - h - gap).coerceAtLeast(with(d) { 2.dp.toPx() })

    Box(
        modifier = Modifier
            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
            .onGloballyPositioned { c ->
                popupW = c.size.width.toFloat()
                popupH = c.size.height.toFloat()
            }
    ) {
        Row(
            modifier = Modifier
                .softShadow(elevation = 6.dp, shape = RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(p.surface)
                .border(1.dp, p.ring, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 其它两个类别（不含当前）：纯色圆点（无文字），点哪个移入哪个
            TOLERANCE_ORDER.filter { it != current }.forEach { tol ->
                QuickColorDot(
                    tol = tol,
                    onClick = { onSet(tol) }
                )
            }
        }
    }
}

/** 类别色点：纯色圆形（不显示文字），点一下把食物移入该类别；无障碍描述用类别名 */
@Composable
private fun QuickColorDot(
    tol: FoodTolerance,
    onClick: () -> Unit
) {
    val desc = stringResource(tol.labelRes)
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(toleranceColor(tol))
            .clickable(onClick = onClick)
            .semantics { contentDescription = desc }
    )
}

/**
 * 食物名 + 搜索高亮：匹配片段（第一个）主色加粗；未搜索或无匹配时普通样式。
 * 返回 AnnotatedString 直接交给 Text（Text 的 text 参数本身接受 AnnotatedString）。
 */
@Composable
private fun highlightedFoodName(name: String, keyword: String) =
    buildAnnotatedString {
        append(name)
        if (keyword.isNotEmpty()) {
            name.indexOf(keyword, ignoreCase = true)
                .takeIf { it >= 0 }
                ?.let { start ->
                    addStyle(
                        SpanStyle(
                            color = ucPalette().primary,
                            fontWeight = FontWeight.Bold
                        ),
                        start,
                        start + keyword.length
                    )
                }
        }
    }
