package com.xiaoliuren.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ai.UserProfile
import com.xiaoliuren.app.core.XiaoLiuRenLiunianEngine
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate

@Composable
fun DailyBoardScreen(
    result: XiaoLiuRenResult,
    dayOffset: Int,
    userProfile: UserProfile,
    profilePromptDismissed: Boolean = false,
    onDismissProfilePrompt: () -> Unit = {},
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit,
    onJumpToDate: (LocalDate) -> Unit,
    onSaveToNotebook: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onOpenToolboxModule: (ToolboxModule) -> Unit = {},
    onSwitchToAiChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showMonthCalendar by remember { mutableStateOf(false) }

    if (showMonthCalendar) {
        MonthCalendarPickerDialog(
            selectedDate = result.snapshot.effectiveDate,
            onSelectDate = { picked ->
                showMonthCalendar = false
                onJumpToDate(picked)
            },
            onDismiss = { showMonthCalendar = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Date Navigation Bar (tap center to open Month Calendar Picker!)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onPrevDay) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "前一天",
                            tint = InkText
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showMonthCalendar = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "打开月历",
                                tint = VermilionPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${result.snapshot.effectiveSolarDateText} ${result.snapshot.effectiveWeekdayText}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkText
                            )
                            if (dayOffset != 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = VermilionPrimary.copy(alpha = 0.12f),
                                    modifier = Modifier.clickable { onResetToday() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Today,
                                            contentDescription = null,
                                            tint = VermilionPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "回今天",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VermilionPrimary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${result.snapshot.lunarDate.fullText} · ${result.snapshot.fourPillarsText}（点选月历）",
                            fontSize = 10.5.sp,
                            color = MutedInk
                        )
                    }
                    IconButton(onClick = onNextDay) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "后一天",
                            tint = InkText
                        )
                    }
                }
            }
        }

        // Personalized User Profile Banner (按农历岁次自动算流年星君) OR dismissible quick-setup capsule
        if (userProfile.enabled) {
            item {
                val clashesMe = ((result.snapshot.dayGanZhi.branchIndex + 6) % 12) == userProfile.zodiacIndex
                val myLiunian = remember(
                    userProfile.birthYear, userProfile.birthLunarMonth, userProfile.isMale,
                    result.snapshot.lunarDate.year, result.snapshot.lunarDate.month
                ) {
                    XiaoLiuRenLiunianEngine.calculate(
                        birthLunarYear = userProfile.birthYear,
                        birthLunarMonth = userProfile.birthLunarMonth,
                        birthLunarDay = userProfile.birthLunarDay,
                        birthShichen = userProfile.birthShichen,
                        isMale = userProfile.isMale,
                        targetLunarYear = result.snapshot.lunarDate.year,
                        currentLunarYear = result.snapshot.lunarDate.year,
                        currentLunarMonth = result.snapshot.lunarDate.month
                    )
                }
                val ay = myLiunian.activeYear
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenToolboxModule(ToolboxModule.XIAOLIUREN_LIUNIAN) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (clashesMe) CrimsonBg else JadeBg,
                    border = BorderStroke(1.dp, if (clashesMe) CrimsonBad.copy(alpha = 0.4f) else JadeGood.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (clashesMe) {
                                    "⚠️ 今日「${result.yuXiaJi.clashText}」正冲你的本命属${userProfile.zodiacName}！"
                                } else {
                                    "✨ 本命档案已联动：${userProfile.birthYear}年属${userProfile.zodiacName} · 今日无冲克"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (clashesMe) CrimsonBad else JadeGood
                            )
                            Text(
                                text = "${result.snapshot.lunarDate.ganZhiYear}年流年：小六壬「${ay.palace.displayName}」× 九曜「${ay.nineStar.name}」（${ay.synergyTag} · 点看流年 ›）",
                                fontSize = 10.5.sp,
                                color = MutedInk
                            )
                        }
                    }
                }
            }
        } else if (!profilePromptDismissed) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfileSettings() },
                    shape = RoundedCornerShape(12.dp),
                    color = GoldBg,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.38f))
                ) {
                    Row(
                        modifier = Modifier.padding(start = 11.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PersonOutline, contentDescription = null, tint = VermilionPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "设置我的本命档案（自动提示今日冲煞、九曜与避冲吉日） ›",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkText,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissProfilePrompt, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭提示", tint = MutedInk, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Quick Action Strip: Copy / Share / Save (compact Surfaces so they never wrap on narrow 360dp screens)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("今日小六壬宜忌卡", result.toFormattedCardText()))
                            Toast.makeText(context, "已复制今日小六壬宜忌卡到剪贴板", Toast.LENGTH_SHORT).show()
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = VermilionPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("复制宜忌", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = InkText, maxLines = 1, softWrap = false)
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "小六壬 · 今日宜忌卡")
                                putExtra(Intent.EXTRA_TEXT, result.toFormattedCardText())
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "分享今日小六壬宜忌卡"))
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = VermilionPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("分享卡片", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = InkText, maxLines = 1, softWrap = false)
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onSaveToNotebook()
                            Toast.makeText(context, "已保存到「卦例复盘本」", Toast.LENGTH_SHORT).show()
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = VermilionPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("存复盘本", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = InkText, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // Complete Xiao Liu Ren + 12-Shichen Table + Yu Xia Ji Daily Almanac
        item {
            DivinationCard(
                result = result,
                showYuXiaJiCard = true,
                onOpenSettings = onOpenProfileSettings,
                onOpenToolboxModule = onOpenToolboxModule
            )
        }

        // Optional AI deep-dive callout
        item {
            OutlinedButton(
                onClick = onSwitchToAiChat,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, VermilionPrimary.copy(alpha = 0.4f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Forum,
                    contentDescription = null,
                    tint = VermilionPrimary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "有具体事项想深聊？点此进入「AI 问事」",
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    color = VermilionPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
