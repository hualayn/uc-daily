package com.ucdaily.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ucdaily.R
import com.ucdaily.data.BLOOD_LABELS
import com.ucdaily.data.BRISTOL_LABELS
import com.ucdaily.data.DailyNote
import com.ucdaily.data.DailySymptom
import com.ucdaily.data.MealRecord
import com.ucdaily.data.MedRecord
import com.ucdaily.data.PAIN_LOCATION_LABELS
import java.io.File
import java.time.LocalDate

/**
 * 记录汇总页：全时段某一类记录的明细列表（我的→统计信息→点数量块进入，
 * 覆盖在统计页之上，返回回到统计页）。
 * 记录按 年 → 月 → 日 三级分级展示（设计稿 #12）：
 * - 底部悬浮框三个按钮"年 / 月 / 日"：
 *   年 = 全部收起，只展示年份（点年份展开其月份）；
 *   月 = 展开全部月份（点月份展开该月日期记录）；
 *   日 = 完全展开到日期记录。
 * - 年 / 月行也可手动点击展开 / 收起；
 * - 日期组：虚线分隔 + 加粗日期头 + 左色条明细行。
 * - 饮食记录页顶部搜索框：按食物标签名实时过滤（命中标签高亮、搜索时回到顶部）。
 */
@Composable
fun RecordListScreen(
    state: MealUiState,
    type: ExportType,
    onBack: () -> Unit,
    /** 点击饮食明细行的 📷 徽标：打开全屏照片查看（照片集 = 该条记录的照片） */
    onOpenPhotos: (List<String>) -> Unit
) {
    val title = when (type) {
        ExportType.MEAL -> stringResource(R.string.list_title_meal)
        ExportType.BOWEL -> stringResource(R.string.list_title_bowel)
        ExportType.MED -> stringResource(R.string.list_title_med)
        ExportType.NOTE -> stringResource(R.string.list_title_note)
    }
    // 饮食记录搜索词（仅饮食页提供搜索）：按食物标签名实时过滤，空 = 不过滤
    var query by remember(type) { mutableStateOf("") }
    val keyword = query.trim()
    // 搜索过滤后的饮食记录（搜索词为空 = 全部）
    val meals = if (keyword.isEmpty()) {
        state.allMeals
    } else {
        state.allMeals.filter { r -> r.tags.any { it.contains(keyword, ignoreCase = true) } }
    }

    // 全时段条数（顶栏右侧说明；饮食页搜索时 = 匹配条数）
    val totalCount = when (type) {
        ExportType.MEAL -> meals.size
        ExportType.BOWEL -> state.allSymptoms.size
        ExportType.MED -> state.allMeds.size
        ExportType.NOTE -> state.allNotes.size
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // 顶部标题栏（统一样式 + 右侧全时段说明胶囊）
        SecondaryTopBar(
            onBack = onBack,
            title = title,
            trailing = stringResource(R.string.list_all_time_count, totalCount)
        )

        // 饮食记录搜索框（与耐受快速调整页同款样式）：图标 + 输入框 + 清除按钮
        if (type == ExportType.MEAL && state.allMeals.isNotEmpty()) {
            MealSearchBar(query = query, onQueryChange = { query = it })
        }

        when (type) {
            ExportType.MEAL -> {
                if (keyword.isNotEmpty() && meals.isEmpty()) {
                    // 搜索无结果
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔍", style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.list_meal_no_match),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val groups = groupByDate(
                        meals.sortedWith(
                            compareByDescending<MealRecord> { it.date }.thenBy { it.time }
                        ),
                        { it.date }
                    )
                    RecordHierarchy(groups, stringResource(R.string.list_empty_meal), keyword) { record ->
                        MealRow(record, keyword) { onOpenPhotos(it) }
                    }
                }
            }
            ExportType.BOWEL -> {
                val groups = groupByDate(
                    state.allSymptoms.sortedWith(
                        compareByDescending<DailySymptom> { it.date }
                            .thenBy { it.time.ifEmpty { "99:99" } }
                    ),
                    { it.date }
                )
                RecordHierarchy(groups, stringResource(R.string.list_empty_bowel)) { BowelRow(it) }
            }
            ExportType.MED -> {
                val groups = groupByDate(
                    state.allMeds.sortedWith(
                        compareByDescending<MedRecord> { it.date }.thenBy { it.time }
                    ),
                    { it.date }
                )
                RecordHierarchy(groups, stringResource(R.string.list_empty_med)) { MedRow(it) }
            }
            ExportType.NOTE -> {
                RecordHierarchy(
                    groupByDate(state.allNotes) { it.date },
                    stringResource(R.string.list_empty_note)
                ) { NoteRow(it) }
            }
        }
    }
}

/**
 * 饮食记录搜索框（与耐受快速调整页同款样式）：搜索图标 + 输入框 + 清除按钮，
 * 按食物标签名实时过滤饮食记录。
 */
@Composable
private fun MealSearchBar(query: String, onQueryChange: (String) -> Unit) {
    val p = ucPalette()
    val focusRequester = remember { FocusRequester() }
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
                    onQueryChange(it)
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
                // foundation 版 BasicTextField 无 placeholder 参数：
                // 用 decorationBox 在文本为空时绘制占位提示
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.list_meal_search_placeholder),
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
                            onQueryChange("")
                            focusRequester.requestFocus()
                        },
                    tint = p.text2
                )
            }
        }
    }
}

/** 按日期分组（输入列表须已按日期倒序，组内保持列表顺序） */
private fun <T> groupByDate(
    list: List<T>,
    dateOf: (T) -> String
): List<Pair<String, List<T>>> {
    val groups = LinkedHashMap<String, MutableList<T>>()
    list.forEach { groups.getOrPut(dateOf(it)) { mutableListOf() }.add(it) }
    return groups.map { (d, v) -> d to v }
}

// ------------------------- 年 / 月 / 日 三级分级 -------------------------

private data class DayGroup<T>(val date: String, val items: List<T>)

private data class MonthGroup<T>(val month: Int, val days: List<DayGroup<T>>) {
    val count: Int get() = days.sumOf { it.items.size }
}

private data class YearGroup<T>(val year: Int, val months: List<MonthGroup<T>>) {
    val count: Int get() = months.sumOf { it.count }
}

/** 从日期分组（倒序输入）构建 年 → 月 → 日 层级（输出同样倒序） */
private fun <T> buildHierarchy(groups: List<Pair<String, List<T>>>): List<YearGroup<T>> {
    val byYear = LinkedHashMap<Int, LinkedHashMap<Int, MutableList<DayGroup<T>>>>()
    groups.forEach { (date, items) ->
        val y = date.substring(0, 4).toIntOrNull() ?: return@forEach
        val m = date.substring(5, 7).toIntOrNull() ?: return@forEach
        byYear.getOrPut(y) { LinkedHashMap() }
            .getOrPut(m) { mutableListOf() }
            .add(DayGroup(date, items))
    }
    return byYear.map { (y, months) ->
        YearGroup(y, months.map { (m, days) -> MonthGroup(m, days) })
    }
}

/** 展平列表的节点（LazyColumn 不支持可变深度嵌套，把树展平为节点序列） */
private sealed interface Node<T> {
    data class Year(val year: Int, val count: Int, val expanded: Boolean) : Node<Nothing>
    data class Month(val year: Int, val month: Int, val count: Int, val expanded: Boolean) : Node<Nothing>
    data class Day<T>(val date: String, val items: List<T>) : Node<T>
}

/**
 * 年 → 月 → 日 三级层级列表 + 底部悬浮层级切换框。
 * level：0 = 年（全收起）1 = 月（展开所有月份）2 = 日（完全展开），默认日（与旧版一致）。
 * searchKeyword 非空时：搜索词变化滚回顶部（快速定位首个匹配）。
 */
@Composable
private fun <T> RecordHierarchy(
    groups: List<Pair<String, List<T>>>,
    emptyText: String,
    searchKeyword: String = "",
    row: @Composable (T) -> Unit
) {
    val years = remember(groups) { buildHierarchy(groups) }

    if (years.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val allYears = years.map { it.year }
    val allMonths = years.flatMap { y -> y.months.map { m -> y.year to m.month } }

    var level by remember { mutableIntStateOf(2) }
    var expandedYears by remember { mutableStateOf(allYears.toSet()) }
    var expandedMonths by remember { mutableStateOf(allMonths.toSet()) }

    // 悬浮框按钮：展开 / 收起至指定层级（重复点击 = 恢复该层级的完全展开）
    fun selectLevel(l: Int) {
        level = l
        when (l) {
            0 -> {
                expandedYears = emptySet()
                expandedMonths = emptySet()
            }
            1 -> {
                expandedYears = allYears.toSet()
                expandedMonths = emptySet()
            }
            else -> {
                expandedYears = allYears.toSet()
                expandedMonths = allMonths.toSet()
            }
        }
    }

    val nodes = buildList {
        years.forEach { y ->
            val yOpen = y.year in expandedYears
            add(Node.Year(y.year, y.count, yOpen))
            if (yOpen) {
                y.months.forEach { m ->
                    val key = y.year to m.month
                    val mOpen = key in expandedMonths
                    add(Node.Month(y.year, m.month, m.count, mOpen))
                    if (mOpen) {
                        m.days.forEach { d -> add(Node.Day(d.date, d.items)) }
                    }
                }
            }
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(searchKeyword) {
        if (searchKeyword.isNotEmpty()) listState.animateScrollToItem(0)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // 底部多留空间，避免最后一行被悬浮框挡住
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                nodes,
                key = { node ->
                    when (node) {
                        is Node.Year -> "y${node.year}"
                        is Node.Month -> "m${node.year}-${node.month}"
                        is Node.Day -> "d${node.date}"
                    }
                }
            ) { node ->
                when (node) {
                    is Node.Year -> YearHeader(
                        year = node.year,
                        count = node.count,
                        expanded = node.expanded,
                        onClick = {
                            expandedYears =
                                if (node.year in expandedYears) expandedYears - node.year
                                else expandedYears + node.year
                        }
                    )
                    is Node.Month -> MonthHeader(
                        month = node.month,
                        count = node.count,
                        expanded = node.expanded,
                        onClick = {
                            val key = node.year to node.month
                            expandedMonths =
                                if (key in expandedMonths) expandedMonths - key
                                else expandedMonths + key
                        }
                    )
                    is Node.Day -> DayCard(node.date, node.items, row)
                }
            }
        }

        // 底部悬浮层级切换框：年 / 月 / 日
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 56.dp, vertical = 14.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LevelButton(stringResource(R.string.list_level_year), level == 0) { selectLevel(0) }
                LevelButton(stringResource(R.string.list_level_month), level == 1) { selectLevel(1) }
                LevelButton(stringResource(R.string.list_level_day), level == 2) { selectLevel(2) }
            }
        }
    }
}

/** 年份头行（设计稿 .year：加粗大字 + 条数徽章 + 箭头，点击展开 / 收起该年月份） */
@Composable
private fun YearHeader(year: Int, count: Int, expanded: Boolean, onClick: () -> Unit) {
    val p = ucPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.list_year_header, year),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = p.text
        )
        Spacer(modifier = Modifier.width(8.dp))
        CountBadge(text = stringResource(R.string.list_total_count, count))
        Spacer(modifier = Modifier.weight(1f))
        ExpandChevron(expanded)
    }
}

/** 月份头行（设计稿 .month：加粗 + 条数，点击展开 / 收起该月日期记录） */
@Composable
private fun MonthHeader(month: Int, count: Int, expanded: Boolean, onClick: () -> Unit) {
    val p = ucPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.list_month_header, month),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = p.text2
        )
        Spacer(modifier = Modifier.width(8.dp))
        CountBadge(text = stringResource(R.string.common_items_count, count))
        Spacer(modifier = Modifier.weight(1f))
        ExpandChevron(expanded)
    }
}

/** 头行右侧箭头：展开时旋转 90° 朝下 */
@Composable
private fun ExpandChevron(expanded: Boolean) {
    val angle by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(200),
        label = "chevron"
    )
    Icon(
        imageVector = Icons.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = ucPalette().text2,
        modifier = Modifier
            .size(20.dp)
            .graphicsLayer { rotationZ = angle }
    )
}

/** 悬浮框层级按钮：选中时高亮（设计稿 .lv） */
@Composable
private fun LevelButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = ucPalette()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) p.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else p.text2
        )
    }
}

/**
 * 日期组（设计稿 .dgroup）：虚线分隔 + 加粗日期头（含条数），组内每条记录一行。
 */
@Composable
private fun <T> DayCard(
    date: String,
    dayItems: List<T>,
    row: @Composable (T) -> Unit
) {
    val p = ucPalette()
    Column {
        // 虚线分隔
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .drawBehind {
                    val dash = 5.dp.toPx()
                    val gap = 4.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = p.ring,
                            start = Offset(x, 0f),
                            end = Offset(minOf(x + dash, size.width), 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                        x += dash + gap
                    }
                }
                .padding(top = 6.dp)
        )
        // 日期头
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateLabel(date),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = p.text
            )
            Spacer(modifier = Modifier.width(8.dp))
            CountBadge(text = stringResource(R.string.common_items_count, dayItems.size))
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            dayItems.forEach { item -> row(item) }
        }
    }
}

/** "yyyy-MM-dd" → 本地化 "M月d日 周X"（解析失败原样显示） */
@Composable
private fun dateLabel(d: String): String {
    val ld = runCatching { LocalDate.parse(d) }.getOrNull() ?: return d
    return stringResource(
        R.string.list_day_header,
        ld.monthValue,
        ld.dayOfMonth,
        stringResource(weekdayRes(ld.dayOfWeek.value))
    )
}

/** 星期 → 多语言文案资源 id（周一开头） */
private fun weekdayRes(dayOfWeekValue: Int): Int = when (dayOfWeekValue) {
    1 -> R.string.week_mon
    2 -> R.string.week_tue
    3 -> R.string.week_wed
    4 -> R.string.week_thu
    5 -> R.string.week_fri
    6 -> R.string.week_sat
    else -> R.string.week_sun
}

/** 饮食明细行（设计稿 .rrow：左色条 + 时间列 + 内容；📷 徽标可点击打开全屏照片查看） */
@Composable
private fun MealRow(
    r: MealRecord,
    keyword: String,
    onPhotoClick: (List<String>) -> Unit
) {
    val p = ucPalette()
    ListRowCard(kind = RecordKind.MEAL, time = r.time.ifEmpty { "—" }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(r.mealType.labelRes),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.text,
                modifier = Modifier.weight(1f)
            )
            if (r.photos.isNotEmpty()) {
                // 照片徽标：点击弹出全屏查看（左右滑动切换 / 双击放大缩小）；
                // 只把仍存在的照片传给查看器（文件被系统清理后徽标不可点）
                val existing = r.photos.filter { File(it).exists() }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(
                            enabled = existing.isNotEmpty()
                        ) { onPhotoClick(existing) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "📷 ${r.photos.size}",
                        fontSize = 10.5.sp,
                        color = if (existing.isNotEmpty()) p.primary else p.text2
                    )
                }
            }
        }
        if (r.tags.isNotEmpty()) {
            // 标签文本：命中搜索词的标签主色加粗高亮（未搜索时普通样式）
            val tagText = buildAnnotatedString {
                var start = 0
                r.tags.forEachIndexed { i, tag ->
                    if (i > 0) {
                        append("、")
                        start += 1
                    }
                    val matched = keyword.isNotEmpty() && tag.contains(keyword, ignoreCase = true)
                    append(tag)
                    if (matched) {
                        addStyle(
                            SpanStyle(color = p.primary, fontWeight = FontWeight.Bold),
                            start,
                            start + tag.length
                        )
                    }
                    start += tag.length
                }
            }
            Text(text = tagText, fontSize = 11.sp)
        }
        if (r.note.isNotBlank()) {
            Text(text = r.note, fontSize = 11.sp, color = p.text)
        }
    }
}

/** 排便明细行：次数 + 便级 / 症状标记 / 其他不适 */
@Composable
private fun BowelRow(s: DailySymptom) {
    val p = ucPalette()
    val flags = buildList {
        if (s.blood > 0) add(stringResource(R.string.flag_blood, stringResource(BLOOD_LABELS[s.blood])))
        if (s.mucus) add(stringResource(R.string.symptom_mucus))
        if (s.urgency) add(stringResource(R.string.symptom_urgency))
        if (s.nightDiarrhea) add(stringResource(R.string.symptom_night_diarrhea))
        if (s.painScore > 0) {
            val loc = if (s.painLocation in 1..4) stringResource(PAIN_LOCATION_LABELS[s.painLocation]) else ""
            add(stringResource(R.string.flag_pain, s.painScore, loc))
        }
    }
    ListRowCard(kind = RecordKind.BOWEL, time = s.time.ifEmpty { "—" }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.summary_bowel, s.bowelCount),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.text,
                modifier = Modifier.weight(1f)
            )
            if (s.bristolType in 1..7) {
                Text(
                    text = stringResource(
                        R.string.bristol_label,
                        s.bristolType,
                        stringResource(BRISTOL_LABELS[s.bristolType - 1])
                    ),
                    fontSize = 10.5.sp,
                    color = p.text2
                )
            }
        }
        if (flags.isNotEmpty()) {
            Text(
                text = flags.joinToString(" · "),
                fontSize = 11.sp,
                color = p.text2
            )
        }
        if (s.note.isNotBlank()) {
            Text(text = s.note, fontSize = 11.sp, color = p.text)
        }
    }
}

/** 服药明细行：药名（+ 剂量） */
@Composable
private fun MedRow(m: MedRecord) {
    val p = ucPalette()
    ListRowCard(kind = RecordKind.MED, time = m.time) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = m.name,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.text,
                modifier = Modifier.weight(1f)
            )
            if (m.dose.isNotBlank()) {
                Text(
                    text = m.dose,
                    fontSize = 10.5.sp,
                    color = p.text2
                )
            }
        }
    }
}

/** 感受明细行：全文（一天一条） */
@Composable
private fun NoteRow(n: DailyNote) {
    val p = ucPalette()
    ListRowCard(kind = RecordKind.NOTE, time = "") {
        Text(
            text = n.text,
            fontSize = 11.5.sp,
            color = p.text,
            lineHeight = 18.sp
        )
    }
}
