package com.xiaoliuren.app.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.MansionInfo
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.SixtyJiaziLookupEngine
import com.xiaoliuren.app.core.SmartChineseSearch
import com.xiaoliuren.app.core.TravelAlmanacEngine
import com.xiaoliuren.app.core.XiaoLiuRenCalculator
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
import com.xiaoliuren.app.core.YuXiaJiEngine
import com.xiaoliuren.app.ui.theme.ArtPaperBg
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.HighlightRowBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate
import kotlin.random.Random

// ==================== 1. 小六壬 · 报数 / 自选时辰起卦工作台 ====================

@Composable
fun CustomDivinationWorkbenchPage(
    cal: CalendarSnapshot,
    onSaveDivination: (String, String, XiaoLiuRenResult) -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 = 三数报数起卦, 1 = 自选农历月日时起卦
    var question by remember { mutableStateOf("") }
    var n1Str by remember { mutableStateOf("3") }
    var n2Str by remember { mutableStateOf("5") }
    var n3Str by remember { mutableStateOf("7") }

    var pickedSolarDate by remember(cal.effectiveDate) { mutableStateOf<LocalDate?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var lunarMonth by remember { mutableIntStateOf(cal.lunarDate.month) }
    var lunarDay by remember { mutableIntStateOf(cal.lunarDate.day) }
    var shichenNum by remember { mutableIntStateOf(cal.shichen.number) }

    val safeA = n1Str.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val safeB = n2Str.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val safeC = n3Str.toIntOrNull()?.coerceAtLeast(1) ?: 1

    if (showDatePicker) {
        MonthCalendarPickerDialog(
            selectedDate = pickedSolarDate ?: cal.effectiveDate,
            onSelectDate = { picked ->
                pickedSolarDate = picked
                val l = LunarCalendar.toLunar(picked)
                lunarMonth = l.month
                lunarDay = l.day
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    val effectiveSnap = remember(mode, pickedSolarDate, cal) {
        if (mode == 1 && pickedSolarDate != null) {
            LunarCalendar.snapshot(pickedSolarDate!!.atTime(12, 0), LateZiRule.MODERN_00)
        } else {
            cal
        }
    }

    val result = remember(mode, safeA, safeB, safeC, lunarMonth, lunarDay, shichenNum, effectiveSnap) {
        if (mode == 0) {
            XiaoLiuRenCalculator.calculateByThreeNumbers(safeA, safeB, safeC, cal.dateTime, cal.lateZiRule)
        } else {
            XiaoLiuRenCalculator.calculateFromLunar(effectiveSnap, lunarMonth, lunarDay, shichenNum, highlightCurrentShichen = false)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("三数报数起卦", fontSize = 12.sp) })
                        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("自选月/日/时起卦", fontSize = 12.sp) })
                    }

                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("心中所问事项（选填）", fontSize = 12.sp) },
                        placeholder = { Text("例如：这次面试能过吗？/ 钥匙丢在哪了？", fontSize = 12.5.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (mode == 0) {
                        Text("心诚默念所问之事，随心输入三个正整数（留空默认按 1 起数）：", fontSize = 11.5.sp, color = MutedInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = n1Str,
                                onValueChange = { n1Str = it.filter(Char::isDigit).take(4) },
                                label = { Text("第一数") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = n2Str,
                                onValueChange = { n2Str = it.filter(Char::isDigit).take(4) },
                                label = { Text("第二数") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = n3Str,
                                onValueChange = { n3Str = it.filter(Char::isDigit).take(4) },
                                label = { Text("第三数") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                n1Str = Random.nextInt(1, 99).toString()
                                n2Str = Random.nextInt(1, 99).toString()
                                n3Str = Random.nextInt(1, 99).toString()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("随机心念起三数", fontSize = 12.5.sp)
                        }
                    } else {
                        Text("支持直接点选公历日期同步农历与应期，或手动调月/日/时辰：", fontSize = 11.5.sp, color = MutedInk)
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pickedSolarDate?.let { "已同步公历 ${LunarCalendar.formatSolarDate(it)}（点此重选）" }
                                    ?: "按公历月历选日期（自动同步农历与真实应期）",
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StepperColumn("农历月", "${lunarMonth}月", { pickedSolarDate = null; if (lunarMonth > 1) lunarMonth-- }, { pickedSolarDate = null; if (lunarMonth < 12) lunarMonth++ })
                            StepperColumn("农历日", LunarCalendar.formatLunarDay(lunarDay), { pickedSolarDate = null; if (lunarDay > 1) lunarDay-- }, { pickedSolarDate = null; if (lunarDay < 30) lunarDay++ })
                            StepperColumn("时辰", LunarCalendar.getShichenByNumber(shichenNum).name, { shichenNum = if (shichenNum > 1) shichenNum - 1 else 12 }, { shichenNum = if (shichenNum < 12) shichenNum + 1 else 1 })
                        }
                    }
                }
            }
        }

        // Instant deterministic reading result
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (mode == 0) "报数卦象（$safeA · $safeB · $safeC）"
                        else "自选时辰卦象（农历${lunarMonth}月${LunarCalendar.formatLunarDay(lunarDay)} · ${LunarCalendar.getShichenByNumber(shichenNum).name}）",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = VermilionPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MiniPalaceBox(if (mode == 0) "初宫(起因)" else "月宫", result.monthPalace, Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MutedInk, modifier = Modifier.size(14.dp))
                        MiniPalaceBox(if (mode == 0) "中宫(过程)" else "日宫", result.dayPalace, Modifier.weight(1f), highlight = true)
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MutedInk, modifier = Modifier.size(14.dp))
                        MiniPalaceBox(if (mode == 0) "末宫(结果)" else "时宫", result.hourPalace, Modifier.weight(1f))
                    }

                    Surface(shape = RoundedCornerShape(10.dp), color = GoldBg, border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("【断事判词】${result.verdict}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("五行生克：${result.fiveElementRelation}", fontSize = 11.sp, color = MutedInk)
                        }
                    }

                    Text("【方位参考】${result.directionHint}", fontSize = 12.sp, color = InkText)
                    Text("【末宫歌诀】${result.hourPalace.displayName}：${result.hourPalace.poemJoined}", fontSize = 11.5.sp, lineHeight = 17.sp, color = MutedInk)
                    val respBasis = if (mode == 1 && pickedSolarDate != null) "按所选日起算应期" else "按今日起算参考应期"
                    Text(
                        text = "【$respBasis】${result.responseDates.joinToString(" ｜ ") { "+${it.offsetDays}天(${it.solarDateText})" }}",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MutedInk
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val method = if (mode == 0) "三数报数($safeA,$safeB,$safeC)"
                                else "自选(${lunarMonth}月${LunarCalendar.formatLunarDay(lunarDay)}${LunarCalendar.getShichenByNumber(shichenNum).name})"
                                onSaveDivination(method, question, result)
                                Toast.makeText(context, "已保存到「卦例复盘本」", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("存复盘本", fontSize = 12.5.sp, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                val qPart = if (question.isNotBlank()) "我所问之事为：「${question.trim()}」。" else "请帮我综合解卦。"
                                val basis = if (mode == 0) "三数报数($safeA,$safeB,$safeC)" else "自选农历${lunarMonth}月${LunarCalendar.formatLunarDay(lunarDay)}${LunarCalendar.getShichenByNumber(shichenNum).name}"
                                onAskAi("我刚用小六壬${basis}起得一卦，卦路为：${result.guaLuText}，五行${result.fiveElementRelation}。$qPart 请结合《玉匣记·李淳风六壬时课》原典歌诀，给我清晰、具体、接地气的断事分析与行动建议！")
                            },
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("让 AI 深度断事", fontSize = 12.5.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperColumn(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = MutedInk)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(shape = RoundedCornerShape(6.dp), color = GoldBg, modifier = Modifier.clickable { onMinus() }) {
                Text(" - ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
            }
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText)
            Surface(shape = RoundedCornerShape(6.dp), color = GoldBg, modifier = Modifier.clickable { onPlus() }) {
                Text(" + ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
            }
        }
    }
}

@Composable
private fun MiniPalaceBox(label: String, palace: Palace, modifier: Modifier, highlight: Boolean = false) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (highlight) HighlightRowBg else SoftCardBg,
        border = BorderStroke(1.dp, if (highlight) VermilionPrimary.copy(alpha = 0.5f) else SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = MutedInk)
            Text(palace.displayName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (palace.isAuspicious) JadeGood else CrimsonBad)
            Text("${palace.sixGod}·${palace.fiveElement}", fontSize = 10.5.sp, color = InkText)
        }
    }
}

// ==================== 2. 六十甲子全能速查台（卷一~卷三全融合） ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SixtyJiaziWorkbenchPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember { mutableIntStateOf(cal.dayGanZhi.index) }
    var search by remember { mutableStateOf("") }
    val allNames = remember { SixtyJiaziLookupEngine.all60Names() }
    val matchedIndices = remember(search) { SixtyJiaziLookupEngine.searchIndices(search) }
    val profile = remember(selectedIdx) { SixtyJiaziLookupEngine.profile(selectedIdx) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Detail profile card for selected Jiazi
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${profile.ganZhi.text}日（第${profile.index + 1}甲子 · ${profile.ganZhi.naYin}）",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = VermilionPrimary
                            )
                            if (selectedIdx != cal.dayGanZhi.index) {
                                Text(
                                    text = "点击回到今日「${cal.dayGanZhi.text}日」 ›",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = JadeGood,
                                    modifier = Modifier.clickable { selectedIdx = cal.dayGanZhi.index }
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (profile.xuZhenjunTag.contains("大吉")) JadeBg else if (profile.xuZhenjunTag.contains("大凶")) CrimsonBg else GoldBg
                        ) {
                            Text(
                                text = profile.xuZhenjunTag,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profile.xuZhenjunTag.contains("大吉")) JadeGood else if (profile.xuZhenjunTag.contains("大凶")) CrimsonBad else GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (profile.specialTags.isNotEmpty()) {
                        Text("神煞标签：${profile.specialTags.joinToString(" · ")}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = CrimsonBad)
                    }

                    Surface(shape = RoundedCornerShape(8.dp), color = GoldBg) {
                        Column(modifier = Modifier.padding(9.dp)) {
                            Text("《许真君玉匣记日期》作福吉凶原典（卷一 p.18-21）", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(profile.xuZhenjunText, fontSize = 12.sp, lineHeight = 18.sp, color = InkText)
                        }
                    }

                    Text("• 冲煞生肖：${profile.clashText}", fontSize = 12.sp, color = InkText)
                    Text("• 诸神方位：财神${profile.directions.wealthGod} ｜ 喜神${profile.directions.joyGod} ｜ 福神${profile.directions.fortuneGod} ｜ 避五鬼${profile.directions.avoidGhost}", fontSize = 12.sp, color = InkText)
                    Text("• 喜神情态：${profile.joyMood}", fontSize = 11.5.sp, color = MutedInk)
                    Text("• 贵人方位：日贵${profile.dayNoble} ｜ 夜贵${profile.nightNoble}", fontSize = 11.5.sp, color = MutedInk)
                    Text("• 鹤神日游：${profile.heShenDir}", fontSize = 11.5.sp, color = MutedInk)
                    HorizontalDivider(color = SubtleBorder)
                    Text("• 彭祖百忌：${profile.pengZuOriginal}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = InkText)
                    Text("💡 白话：${profile.pengZuPlain}", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                    OutlinedButton(
                        onClick = {
                            onAskAi("请结合《玉匣记》详细讲解「${profile.ganZhi.text}日」（纳音${profile.ganZhi.naYin}，许真君断语：${profile.xuZhenjunTag}）适合做什么、忌讳什么，以及现代日常生活怎么参考。")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("让 AI 深度解读「${profile.ganZhi.text}日」宜忌", fontSize = 12.sp)
                    }
                }
            }
        }

        // Quick search + all 60 Jiazi picker
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("搜干支、纳音或吉凶（如：甲子、海中金、大吉）", fontSize = 12.5.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "清空", tint = MutedInk, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VermilionPrimary,
                    unfocusedBorderColor = SubtleBorder,
                    focusedContainerColor = IvorySurface,
                    unfocusedContainerColor = IvorySurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("点选任意干支日（今日为「${cal.dayGanZhi.text}日」）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (matchedIndices.isEmpty()) {
                        EmptySearchState(
                            query = search,
                            hint = "可搜索如「甲子」「海中金」「大吉」「十恶」等词。",
                            onClear = { search = "" }
                        )
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            matchedIndices.forEach { idx ->
                                val name = allNames[idx]
                                FilterChip(
                                    selected = selectedIdx == idx,
                                    onClick = { selectedIdx = idx },
                                    label = {
                                        Text(
                                            text = if (idx == cal.dayGanZhi.index) "$name(今)" else name,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 3. 二十八宿名将原图典藏馆（全部28幅木刻插画 + 搜索 + 问AI） ====================

@Composable
fun TwentyEightMansionsGalleryPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var groupFilter by remember { mutableStateOf("全部") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMansion by remember { mutableStateOf<MansionInfo?>(null) }
    var zoomMansion by remember { mutableStateOf<MansionInfo?>(null) }

    val todayMansion = remember(cal.dayGanZhi.branchIndex, cal.effectiveDate.dayOfWeek) {
        YuXiaJiEngine.mansion(cal.dayGanZhi.branchIndex, cal.effectiveDate.dayOfWeek)
    }
    val allMansions = remember { YuXiaJiEngine.allMansionsInBookOrder() }
    val filtered = remember(groupFilter, searchQuery, allMansions) {
        val pool = if (groupFilter == "全部") allMansions else allMansions.filter { it.palaceGroup == groupFilter }
        val q = searchQuery.trim()
        if (q.isEmpty()) pool
        else pool.mapNotNull { m ->
            val sc = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = m.name,
                keywords = listOf(m.palaceGroup, if (m.isAuspicious) "吉" else "慎"),
                originalText = m.poemCouple,
                plainNote = m.plainMeaning
            )
            if (sc > 0) m to sc else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    if (zoomMansion != null) {
        val m = zoomMansion!!
        ZoomableAssetViewerDialog(
            title = "${m.name}（${m.palaceGroup} · ${if (m.isAuspicious) "吉" else "慎"}）",
            primaryAsset = YuXiaJiAssetRepository.mansionPortraitAsset(m.name),
            caption = "原诀：${m.poemCouple}\n白话：${m.plainMeaning}",
            onDismiss = { zoomMansion = null }
        )
    }

    if (selectedMansion != null) {
        val m = selectedMansion!!
        AlertDialog(
            onDismissRequest = { selectedMansion = null },
            containerColor = IvorySurface,
            title = { Text("${m.name}（${m.palaceGroup}）", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ArtPaperBg)
                            .clickable { zoomMansion = m },
                        contentAlignment = Alignment.Center
                    ) {
                        AssetBitmapImage(
                            assetPath = YuXiaJiAssetRepository.mansionPortraitAsset(m.name),
                            contentDescription = m.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                    }
                    Text("值日吉凶：${if (m.isAuspicious) "星宿吉" else "星宿慎"}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (m.isAuspicious) JadeGood else CrimsonBad)
                    Text("原书断诀：${m.poemCouple}", fontSize = 12.5.sp, color = InkText)
                    Text("💡 白话解读：${m.plainMeaning}", fontSize = 12.sp, lineHeight = 18.sp, color = MutedInk)
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedMansion = null
                    zoomMansion = m
                }) { Text("放大原画") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        selectedMansion = null
                        onAskAi("请详细讲解《玉匣记·卷一》中的「${m.name}」（${m.palaceGroup}）星宿值日吉凶、对应东汉云台二十八将典故以及现代生活参考。")
                    }) { Text("问 AI") }
                    TextButton(onClick = { selectedMansion = null }) { Text("关闭") }
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("搜二十八宿（如：角木蛟、青龙、招财、文昌、吉）", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "清空", tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VermilionPrimary,
                unfocusedBorderColor = SubtleBorder,
                focusedContainerColor = IvorySurface,
                unfocusedContainerColor = IvorySurface
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("全部", "东方青龙", "北方玄武", "西方白虎", "南方朱雀").forEach { g ->
                FilterChip(selected = groupFilter == g, onClick = { groupFilter = g }, label = { Text(g, fontSize = 12.sp) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Today's Mansion Hero Card with original woodblock illustration
            if (groupFilter == "全部" && searchQuery.isBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { zoomMansion = todayMansion },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldBg),
                        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ArtPaperBg)
                            ) {
                                AssetBitmapImage(
                                    assetPath = YuXiaJiAssetRepository.mansionPortraitAsset(todayMansion.name),
                                    contentDescription = todayMansion.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("今日值日星宿：${todayMansion.name}", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Text(todayMansion.poemCouple, fontSize = 11.5.sp, color = InkText)
                                Text("点此高清赏析原书东汉名将木刻画 ›", fontSize = 10.5.sp, color = JadeGood, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 2-column gallery of all 28 woodblock portraits
            if (filtered.isEmpty()) {
                item {
                    EmptySearchState(
                        query = searchQuery,
                        hint = "可搜索星宿名（如 角、房、尾、张）、四象（青龙/白虎/朱雀/玄武）或「吉」。",
                        onClear = { searchQuery = ""; groupFilter = "全部" }
                    )
                }
            } else {
                items(filtered.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { m ->
                            val isToday = m.name == todayMansion.name
                            Card(
                                modifier = Modifier.weight(1f).clickable { selectedMansion = m },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = if (isToday) HighlightRowBg else IvorySurface),
                                border = BorderStroke(1.dp, if (isToday) VermilionPrimary else SubtleBorder)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.25f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ArtPaperBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AssetBitmapImage(
                                            assetPath = YuXiaJiAssetRepository.mansionPortraitAsset(m.name),
                                            contentDescription = m.name,
                                            contentScale = ContentScale.Fit,
                                            sampleSize = 2,
                                            modifier = Modifier.fillMaxSize().padding(3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(m.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText)
                                        Text(
                                            text = if (m.isAuspicious) "吉" else "慎",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (m.isAuspicious) JadeGood else CrimsonBad
                                        )
                                    }
                                    Text(m.plainMeaning, fontSize = 10.sp, lineHeight = 14.sp, color = MutedInk, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ==================== 4. 诸佛神圣圣诞与准提十斋日完整年历（自动定位当前月 + 倒计时 + 民俗白话 + 问AI） ====================

private fun deityCulturalNote(title: String): String = when {
    title.contains("玉皇") -> "传统「天公生」大日子，民间讲究敬天祈福、许下新年顺遂心愿。"
    title.contains("观世音") || title.contains("观音") -> "观音菩萨三大香会日之一，民间素有吃素祈安、行善积福的温厚习俗。"
    title.contains("玄坛") || title.contains("财神") -> "传统迎财神吉辰，寓意诚实守信生财、事业进益顺遂。"
    title.contains("妈祖") || title.contains("天后") -> "海上护航圣母诞辰，沿海民俗祈愿出行平安、风调雨顺。"
    title.contains("关圣") || title.contains("关帝") -> "武圣关公圣诞，象征忠义守信与商道公正，传统商号多敬拜。"
    title.contains("灶君") || title.contains("祭灶") -> "传统小年祭灶习俗，整理厨灶辞旧迎新，祈愿家宅烟火安稳丰足。"
    title.contains("福德") || title.contains("土地") -> "土地公圣诞（二月初二亦称龙抬头），祈愿邻里和睦、家宅安康。"
    title.contains("上元") || title.contains("天官") -> "上元佳节（元宵）天官赐福之辰，传统赏灯团圆祈福。"
    title.contains("中元") || title.contains("地官") -> "中元节地官赦罪之辰，慎终追远、感念先辈的传统孝亲节。"
    title.contains("下元") || title.contains("水官") -> "下元节水官解厄之辰，寓意消灾解忧、迎接岁末安宁。"
    title.contains("释迦") || title.contains("浴佛") -> "佛教浴佛节，象征涤荡内心尘垢、保持清净平和心态。"
    title.contains("弥勒") -> "新春正月初一弥勒佛圣诞，寓意大肚能容、笑口常开迎新年。"
    title.contains("地藏") -> "传统缅怀祈福之辰，重在感恩长辈、积德行善。"
    title.contains("阿弥陀") -> "冬月佛诞吉日，传统以静心念善、平和安神为主。"
    title.contains("腊") -> "《玉匣记·卷一》道教五腊吉辰（天腊/地腊/道德腊/民岁腊/王侯腊），宜修身静心、感恩团聚。"
    title.contains("重阳") -> "九九重阳敬老登高之节，传统佩戴茱萸、关爱家中长辈。"
    title.contains("端午") -> "仲夏驱邪避疫传统佳节，宜佩艾草、吃粽子、注意防暑祛湿。"
    title.contains("中秋") -> "月满人团圆之辰，古代亦祭月祈愿家庭和美安康。"
    else -> "源自《绘图全本玉匣记·卷一》传统节俗年历，点此可让 AI 详解来历与典故。"
}

@Composable
fun DeityAndZhaiCalendarPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Auto-locate to CURRENT lunar month on open!
    var selectedMonth by remember(cal.lunarDate.month) { mutableIntStateOf(cal.lunarDate.month) }
    var categoryFilter by remember { mutableStateOf("全部") }
    var query by remember { mutableStateOf("") }

    val allDeities = remember { YuXiaJiAssetRepository.allDeities() }
    val tenZhaiDays = remember { listOf(1, 8, 14, 15, 18, 23, 24, 28, 29, 30) }
    val curM = cal.lunarDate.month
    val curD = cal.lunarDate.day
    val isTodayZhai = curD in tenZhaiDays
    val nextZhaiDay = remember(curD) { tenZhaiDays.firstOrNull { it > curD } ?: 1 }
    val daysToNextZhai = remember(curM, curD, cal.lunarDate.year) {
        if (isTodayZhai) 0
        else if (nextZhaiDay > curD) nextZhaiDay - curD
        else LunarCalendar.lunarMonthDays(cal.lunarDate.year, curM) - curD + 1
    }

    val todayFeasts = remember(curM, curD) {
        YuXiaJiAssetRepository.deitiesForLunarDate(curM, curD)
    }

    // Find exact next upcoming feast from today across the next 365 solar days
    val upcomingFeast = remember(cal.effectiveDate, allDeities) {
        var found: Pair<Int, com.xiaoliuren.app.core.DeityFeastRecord>? = null
        for (offset in 1..60) {
            val l = LunarCalendar.toLunar(cal.effectiveDate.plusDays(offset.toLong()))
            val hit = YuXiaJiAssetRepository.deitiesForLunarDate(l.month, l.day).firstOrNull()
            if (hit != null) {
                found = offset to hit
                break
            }
        }
        found
    }

    // If user types a query, search across all months automatically if current month has 0 hits
    val rawList = remember(query, selectedMonth) {
        val primary = YuXiaJiAssetRepository.searchDeities(query, selectedMonth)
        if (query.isNotBlank() && selectedMonth != 0 && primary.isEmpty()) {
            YuXiaJiAssetRepository.searchDeities(query, 0)
        } else {
            primary
        }
    }
    val list = remember(rawList, categoryFilter) {
        if (categoryFilter == "全部") rawList
        else rawList.filter { rec ->
            when (categoryFilter) {
                "三元五腊" -> rec.title.contains("元") || rec.title.contains("腊") || rec.category.contains("腊")
                "热门节俗" -> rec.title.contains("观") || rec.title.contains("财") || rec.title.contains("玉皇") ||
                    rec.title.contains("关圣") || rec.title.contains("妈祖") || rec.title.contains("灶") ||
                    rec.title.contains("土地") || rec.title.contains("佛") || rec.title.contains("端午") ||
                    rec.title.contains("中秋") || rec.title.contains("重阳")
                else -> true
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("搜神诞（支持「观音」「财神」「妈祖」「关公」「灶王」）", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "清空", tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VermilionPrimary,
                unfocusedBorderColor = SubtleBorder,
                focusedContainerColor = IvorySurface,
                unfocusedContainerColor = IvorySurface
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
        )

        // Month selector with current month highlighted first + Full Year
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            FilterChip(
                selected = selectedMonth == curM,
                onClick = { selectedMonth = curM },
                label = { Text("本月(${cal.lunarDate.monthText})", fontSize = 11.5.sp) }
            )
            FilterChip(
                selected = selectedMonth == 0,
                onClick = { selectedMonth = 0 },
                label = { Text("全年(${allDeities.size})", fontSize = 11.5.sp) }
            )
            val mLabels = listOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "十一月", "十二月")
            mLabels.forEachIndexed { i, ml ->
                val mNum = i + 1
                if (mNum != curM) {
                    FilterChip(
                        selected = selectedMonth == mNum,
                        onClick = { selectedMonth = mNum },
                        label = { Text(ml, fontSize = 11.5.sp) }
                    )
                }
            }
        }

        // Category sub-filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("全部", "热门节俗", "三元五腊").forEach { c ->
                FilterChip(selected = categoryFilter == c, onClick = { categoryFilter = c }, label = { Text(c, fontSize = 11.sp) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live Today + Ten-Zhai + Next Upcoming Feast Countdown Card
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldBg),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("今日 · ${cal.lunarDate.shortText}", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isTodayZhai) JadeGood else SoftCardBg
                            ) {
                                Text(
                                    text = if (isTodayZhai) "今日恰逢十斋日" else "距十斋日(${LunarCalendar.formatLunarDay(nextZhaiDay)}) ${daysToNextZhai}天",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTodayZhai) Color.White else InkText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (todayFeasts.isNotEmpty()) {
                            Surface(shape = RoundedCornerShape(8.dp), color = JadeBg) {
                                Text(
                                    text = "🕯️ 今日正值：${todayFeasts.joinToString("；") { it.title }}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = JadeGood,
                                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                                )
                            }
                        }

                        if (upcomingFeast != null) {
                            val (daysLeft, nextRec) = upcomingFeast
                            Text(
                                text = "⏰ 最近即将到来：还有 $daysLeft 天 → ${nextRec.dateLabel}「${nextRec.title}」",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkText
                            )
                        }

                        HorizontalDivider(color = SubtleBorder)
                        Text(
                            text = "准提十斋日（卷一 p.50）：初一、初八、十四、十五、十八、廿三、廿四、廿八、廿九、三十（古俗宜清淡素食、修心养气）。",
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                            color = MutedInk
                        )
                    }
                }
            }

            item {
                val scopeLabel = if (selectedMonth == 0) "全年" else "农历${selectedMonth}月"
                Text(
                    text = "当前显示：$scopeLabel · 共 ${list.size} 条（点击任意条目可让 AI 讲典故习俗）",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = JadeGood
                )
            }

            if (list.isEmpty()) {
                item {
                    EmptySearchState(
                        query = query,
                        hint = "试试搜「观音」「财神」「关公」「妈祖」或切换到「全年(${allDeities.size})」。",
                        onClear = {
                            query = ""
                            categoryFilter = "全部"
                            selectedMonth = 0
                        },
                        onAskAi = if (query.isNotBlank()) {
                            { onAskAi("请查《玉匣记·卷一》并介绍关于「${query.trim()}」的传统神诞日期与文化典故。") }
                        } else null
                    )
                }
            } else {
                items(list) { rec ->
                    val isToday = rec.month == curM && rec.day == curD
                    val isPastInCurrentMonth = rec.month == curM && rec.day < curD
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAskAi("请用通俗有趣的话给我讲讲《玉匣记·卷一》中「${rec.dateLabel} · ${rec.title}」的传统文化来历、典故故事与民间习俗。")
                            },
                        shape = RoundedCornerShape(11.dp),
                        color = if (isToday) HighlightRowBg else IvorySurface,
                        border = BorderStroke(if (isToday) 1.3.dp else 1.dp, if (isToday) VermilionPrimary else SubtleBorder)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(6.dp), color = if (isToday) VermilionPrimary else if (isPastInCurrentMonth) SoftCardBg else JadeBg) {
                                    Text(
                                        text = if (isToday) "${rec.dateLabel} · 今日" else rec.dateLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isToday) Color.White else if (isPastInCurrentMonth) MutedInk else JadeGood,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = rec.title,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = deityCulturalNote(rec.title),
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = MutedInk
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== 5. 卷二出行择吉全攻略（支持公历月历选日 + 上下同步 + 龙神会日核验 + 问AI） ====================

@Composable
fun TravelAlmanacPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lunarMonthLabels = remember {
        listOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "冬月", "腊月")
    }
    var selectedMonth by remember(cal.lunarDate.month) { mutableIntStateOf(cal.lunarDate.month) }
    var selectedDay by remember(cal.lunarDate.day) { mutableIntStateOf(cal.lunarDate.day) }
    var pickedSolarDate by remember { mutableStateOf<LocalDate?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedMonthText = lunarMonthLabels[(selectedMonth - 1).coerceIn(0, 11)]
    val isToday = selectedMonth == cal.lunarDate.month && selectedDay == cal.lunarDate.day

    val travel = remember(selectedMonth, selectedDay) {
        TravelAlmanacEngine.forMonthAndDay(selectedMonth, selectedDay, selectedMonthText)
    }
    val selectedDayText = LunarCalendar.formatLunarDay(selectedDay)
    val hitsDragonGod = remember(travel.dragonGodDays, selectedDayText) {
        travel.dragonGodDays.contains(selectedDayText)
    }
    var zoomPageAsset by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (showDatePicker) {
        MonthCalendarPickerDialog(
            selectedDate = pickedSolarDate ?: cal.effectiveDate,
            onSelectDate = { picked ->
                pickedSolarDate = picked
                val l = LunarCalendar.toLunar(picked)
                selectedMonth = l.month
                selectedDay = l.day
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (zoomPageAsset != null) {
        ZoomableAssetViewerDialog(
            title = zoomPageAsset!!.first,
            primaryAsset = zoomPageAsset!!.second,
            onDismiss = { zoomPageAsset = null }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick solar calendar date picker strip
        item {
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = pickedSolarDate?.let { "已选出行日：${LunarCalendar.formatSolarDate(it)}（${selectedMonthText}${selectedDayText} · 点此重选）" }
                        ?: "按公历月历选计划出行日期（当前：${selectedMonthText}${selectedDayText}）",
                    fontSize = 12.sp
                )
            }
        }

        item {
            ZhugeTravelInteractiveCard(
                lunarMonth = selectedMonth,
                lunarDay = selectedDay,
                onMonthDayChange = { m, d ->
                    pickedSolarDate = null
                    selectedMonth = m
                    selectedDay = d
                },
                isToday = isToday,
                onResetToday = {
                    pickedSolarDate = null
                    selectedMonth = cal.lunarDate.month
                    selectedDay = cal.lunarDate.day
                }
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("${travel.lunarMonthText}出行择吉总诀（卷二 p.115-119 · 已联动）", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text("• 逐月出行吉日：${travel.monthBestBranches}", fontSize = 12.5.sp, color = InkText)
                    Text("• 本月天翻地覆时（忌出行）：${travel.tianFanDiFuHours}", fontSize = 12.5.sp, color = CrimsonBad, fontWeight = FontWeight.Medium)
                    Text("• 《碧玉经》方位提示：${travel.biYuJingTaboo}", fontSize = 12.sp, color = InkText)
                    Text(
                        text = "• 许真君龙神会日（忌行船防风浪）：${travel.dragonGodDays}" + if (hitsDragonGod) "  ⚠️ 所选「$selectedDayText」恰逢龙神会日！" else "",
                        fontSize = 12.sp,
                        fontWeight = if (hitsDragonGod) FontWeight.Bold else FontWeight.Normal,
                        color = if (hitsDragonGod) CrimsonBad else MutedInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { zoomPageAsset = "诸葛武侯选择逐年出行图（p.115）" to "yuxiaji_pages/page_115.webp" },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("诸葛武侯出行图", fontSize = 11.5.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { zoomPageAsset = "出行紧急四纵五横护行法（p.118）" to "yuxiaji_pages/page_118.webp" },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("四纵五横护行图", fontSize = 11.5.sp, maxLines = 1)
                        }
                    }
                    Button(
                        onClick = {
                            val dLabel = pickedSolarDate?.let { "${LunarCalendar.formatSolarDate(it)}（${selectedMonthText}${selectedDayText}）" } ?: "农历${selectedMonthText}${selectedDayText}"
                            onAskAi("我打算在 $dLabel 出行/出差，请结合《玉匣记》诸葛武侯出行图、天翻地覆时和十二时出行吉凶方向，帮我规划最佳出发时辰和行程注意事项。")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("让 AI 规划此次出行吉时与行程提醒", fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Text("《出行十二时吉凶方向》（卷二 p.117 · 已高亮当前时辰）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    travel.shichenDirections.forEachIndexed { idx, (timeLabel, dirAdvice) ->
                        val isNow = idx + 1 == cal.shichen.number
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isNow) HighlightRowBg else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isNow) "$timeLabel ⬅当前" else timeLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNow) VermilionPrimary else InkText
                            )
                            Text(
                                text = dirAdvice,
                                fontSize = 12.5.sp,
                                fontWeight = if (dirAdvice.contains("四方皆吉")) FontWeight.Bold else FontWeight.Normal,
                                color = if (dirAdvice.contains("四方皆吉")) JadeGood else InkText
                            )
                        }
                        if (idx < travel.shichenDirections.lastIndex) {
                            HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}
