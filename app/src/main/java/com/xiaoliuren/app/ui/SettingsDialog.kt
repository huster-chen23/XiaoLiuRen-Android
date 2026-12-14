package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xiaoliuren.app.ai.GlmSettings
import com.xiaoliuren.app.ai.ThemeMode
import com.xiaoliuren.app.ai.UserProfile
import com.xiaoliuren.app.core.FengShuiEngine
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    currentSettings: GlmSettings,
    initialTab: Int = 0, // 0 = 本命与排盘, 1 = AI接口配置
    isTesting: Boolean,
    testStatus: String?,
    onTestConnection: (GlmSettings) -> Unit,
    onSave: (GlmSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var apiKey by remember(currentSettings) { mutableStateOf(currentSettings.apiKey) }
    var model by remember(currentSettings) { mutableStateOf(currentSettings.model) }
    var baseUrl by remember(currentSettings) { mutableStateOf(currentSettings.baseUrl) }
    var lateZiRule by remember(currentSettings) { mutableStateOf(currentSettings.lateZiRule) }
    var themeMode by remember(currentSettings) { mutableStateOf(currentSettings.themeMode) }
    var profileEnabled by remember(currentSettings) { mutableStateOf(currentSettings.userProfile.enabled) }
    var birthYear by remember(currentSettings) { mutableIntStateOf(currentSettings.userProfile.birthYear) }
    var birthLunarMonth by remember(currentSettings) { mutableIntStateOf(currentSettings.userProfile.birthLunarMonth) }
    var birthLunarDay by remember(currentSettings) { mutableIntStateOf(currentSettings.userProfile.birthLunarDay) }
    var birthShichen by remember(currentSettings) { mutableIntStateOf(currentSettings.userProfile.birthShichen) }
    var showBirthSolarPicker by remember { mutableStateOf(false) }
    var isMale by remember(currentSettings) { mutableStateOf(currentSettings.userProfile.isMale) }
    var houseIndex by remember(currentSettings) { mutableIntStateOf(currentSettings.userProfile.houseIndex) }
    var showKey by remember { mutableStateOf(false) }

    val draftProfile = UserProfile(
        enabled = profileEnabled,
        birthYear = birthYear,
        birthLunarMonth = birthLunarMonth,
        birthLunarDay = birthLunarDay,
        birthShichen = birthShichen,
        isMale = isMale,
        houseIndex = houseIndex
    )

    if (showBirthSolarPicker) {
        MonthCalendarPickerDialog(
            selectedDate = LocalDate.of(birthYear.coerceIn(1920, 2026), 6, 15),
            onSelectDate = { picked ->
                val l = LunarCalendar.toLunar(picked)
                birthYear = l.year
                birthLunarMonth = l.month
                birthLunarDay = l.day
                showBirthSolarPicker = false
            },
            onDismiss = { showBirthSolarPicker = false }
        )
    }
    val draft = GlmSettings(
        apiKey = apiKey.trim(),
        baseUrl = baseUrl.trim(),
        model = model.trim(),
        lateZiRule = lateZiRule,
        themeMode = themeMode,
        userProfile = draftProfile
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp),
            shape = RoundedCornerShape(20.dp),
            color = IvorySurface,
            border = BorderStroke(1.dp, SubtleBorder),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header + Tabs
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                    Text(
                        text = "本命档案 · 排盘与接口设置",
                        style = MaterialTheme.typography.titleLarge,
                        color = VermilionPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = PaperBackground
                    ) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text("本命与排盘", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text("AI 接口配置", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeTab == 0) {
                        // Section 1: 我的本命档案
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "一、我的本命档案（全 App 自动联动）",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VermilionPrimary
                                )
                                Text(
                                    text = "自动提示首页冲煞、联动九曜/吉日/配婚/婚嫁/阳宅与 AI 背景",
                                    fontSize = 10.5.sp,
                                    color = MutedInk
                                )
                            }
                            Switch(checked = profileEnabled, onCheckedChange = { profileEnabled = it })
                        }

                        if (profileEnabled) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PaperBackground,
                                border = BorderStroke(1.dp, SubtleBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("男命", fontSize = 12.sp) })
                                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("女命", fontSize = 12.sp) })
                                        }
                                        Text(
                                            text = "生肖：属${draftProfile.zodiacName}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VermilionPrimary
                                        )
                                    }
                                    Text("出生年份（直接输四位数或点 ±10/±1 快调）：", fontSize = 11.sp, color = MutedInk)
                                    YearInputStepper(
                                        year = birthYear,
                                        minYear = 1920,
                                        maxYear = 2030,
                                        suffixText = "年",
                                        onYearChange = { birthYear = it }
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("出生农历月/日/时（联动小六壬流年）：", fontSize = 10.5.sp, color = MutedInk, modifier = Modifier.weight(1f))
                                        TextButton(onClick = { showBirthSolarPicker = true }) {
                                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.padding(end = 3.dp))
                                            Text("公历换算", fontSize = 11.sp)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                            CompactStepButton("-", { birthLunarMonth = if (birthLunarMonth > 1) birthLunarMonth - 1 else 12 })
                                            Text("${birthLunarMonth}月", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkText, maxLines = 1, softWrap = false)
                                            CompactStepButton("+", { birthLunarMonth = if (birthLunarMonth < 12) birthLunarMonth + 1 else 1 })
                                        }
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                            CompactStepButton("-", { birthLunarDay = if (birthLunarDay > 1) birthLunarDay - 1 else 30 })
                                            Text(LunarCalendar.formatLunarDay(birthLunarDay), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkText, maxLines = 1, softWrap = false)
                                            CompactStepButton("+", { birthLunarDay = if (birthLunarDay < 30) birthLunarDay + 1 else 1 })
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("出生时辰（完整三宫用）：", fontSize = 11.sp, color = MutedInk)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CompactStepButton("-时", { birthShichen = if (birthShichen > 1) birthShichen - 1 else 12 })
                                            Text(LunarCalendar.getShichenByNumber(birthShichen).name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = InkText, maxLines = 1, softWrap = false)
                                            CompactStepButton("+时", { birthShichen = if (birthShichen < 12) birthShichen + 1 else 1 })
                                        }
                                    }
                                    Text("居住房屋坐向（供阳宅九星与 AI 参考）：", fontSize = 11.sp, color = MutedInk)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        FengShuiEngine.HOUSE_TYPES.forEachIndexed { idx, label ->
                                            FilterChip(
                                                selected = houseIndex == idx,
                                                onClick = { houseIndex = idx },
                                                label = { Text(label.substringBefore("（"), fontSize = 11.5.sp) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SubtleBorder)

                        // Section 2: 外观主题（三段式自定义胶囊，绝不换行截断）
                        Text(
                            text = "二、界面外观主题",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = VermilionPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val sel = themeMode == mode
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clickable { themeMode = mode },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) VermilionPrimary else PaperBackground,
                                    border = BorderStroke(1.dp, if (sel) VermilionPrimary else SubtleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = mode.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                            color = if (sel) Color.White else InkText,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SubtleBorder)

                        // Section 3: 晚子时规则
                        Text(
                            text = "三、晚子时（23:00–23:59）换日规则",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = VermilionPrimary
                        )
                        LateZiRule.entries.forEach { rule ->
                            val selected = lateZiRule == rule
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PaperBackground else IvorySurface,
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 1.dp,
                                    color = if (selected) VermilionPrimary else SubtleBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { lateZiRule = rule }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { lateZiRule = rule }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rule.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkText
                                        )
                                        Text(
                                            text = rule.description,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = MutedInk
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Tab 1: 智谱 GLM AI 接口配置
                        Text(
                            text = "智谱 GLM 接口（可选，仅「AI问事」用）",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = VermilionPrimary
                        )
                        Text(
                            text = "首页「今日排盘」「玉匣杂占」与全部 19 个工具箱纯本地离线秒开，无需 API Key；填入智谱 Key 后可在「AI问事」结合具体事项做流式场景解读。",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MutedInk
                        )

                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text("智谱 GLM API Key") },
                            placeholder = { Text("例如：xxxx.xxxxxxxx") },
                            singleLine = true,
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showKey = !showKey }) {
                                    Icon(
                                        imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "显示或隐藏 Key"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(text = "常用模型快捷选择：", fontSize = 12.sp, color = MutedInk)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GlmSettings.MODEL_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = model.trim() == preset,
                                    onClick = { model = preset },
                                    label = { Text(preset, fontSize = 12.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("模型名称（默认 glm-5.3-flash）") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = baseUrl,
                            onValueChange = { baseUrl = it },
                            label = { Text("API Endpoint URL") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onTestConnection(draft) },
                                enabled = !isTesting && apiKey.isNotBlank()
                            ) {
                                Text(if (isTesting) "测试中..." else "测试连接")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = {
                                    baseUrl = GlmSettings.DEFAULT_BASE_URL
                                    model = GlmSettings.DEFAULT_MODEL
                                }
                            ) {
                                Text("恢复默认")
                            }
                        }

                        if (!testStatus.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = testStatus,
                                fontSize = 12.sp,
                                color = if (testStatus.startsWith("连接成功")) JadeGood else VermilionPrimary
                            )
                        }
                    }
                }

                // Bottom Confirm / Cancel Bar
                HorizontalDivider(color = SubtleBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { onSave(draft) }) {
                        Text("保存设置")
                    }
                }
            }
        }
    }
}
