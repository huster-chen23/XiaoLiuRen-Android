package com.xiaoliuren.app.core

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class BookChapter(
    val id: String,
    val volume: String,
    val title: String,
    val page: Int,
    val content: String
)

data class BookSearchHit(
    val chapter: BookChapter,
    val snippet: String,
    val score: Int
)

@Serializable
data class FullDreamRecord(
    val sec: String,
    val text: String,
    val mood: String
)

@Serializable
data class DimuYearRecord(
    val index: Int,
    val ganZhi: String,
    val sampleYears: String,
    val verse: String
)

@Serializable
data class AuthenticTalisman(
    val id: String,
    val group: String,
    val dayNumber: Int,
    val branch: String,
    val name: String,
    val source: String,
    val imageAsset: String,
    val pageAsset: String,
    val incantation: String,
    val originalText: String,
    val culturalNote: String
)

data class ClassicBookDiagram(
    val id: String,
    val title: String,
    val source: String,
    val pageAsset: String,
    val plainNote: String
)

/**
 * Loads and indexes the complete bundled 《绘图全本玉匣记》 JSON datasets from Android assets
 * (or a local directory during JVM unit testing). Zero content dropped.
 */
object YuXiaJiAssetRepository {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var initialized = false

    private var chapters: List<BookChapter> = emptyList()
    private var fullDreams: List<FullDreamRecord> = emptyList()
    private var dimu60: List<DimuYearRecord> = emptyList()
    private var talismans: List<AuthenticTalisman> = emptyList()

    val CLASSIC_DIAGRAMS: List<ClassicBookDiagram> = listOf(
        ClassicBookDiagram("p220", "《李淳风六壬时课》原书正页", "卷四 · 第220页", "yuxiaji_pages/page_220.webp", "小六壬大安至空亡六宫起例与八句断诀原典书影。"),
        ClassicBookDiagram("p107", "喜神方位与鹤神方位之图", "卷二 · 第107页", "yuxiaji_pages/page_107.webp", "传统每日喜神、鹤神所居八方图示。"),
        ClassicBookDiagram("p115", "诸葛武侯选择逐年出行图", "卷二 · 第115页", "yuxiaji_pages/page_115.webp", "古本流传的诸葛武侯逐月出行吉凶方位总图。"),
        ClassicBookDiagram("p153", "十二属相掌诀与月建图", "卷三 · 第153页", "yuxiaji_pages/page_153.webp", "手掌十二地支定位与生肖相冲起例图。"),
        ClassicBookDiagram("p169", "七星临八卦阳宅图", "卷三 · 第169页", "yuxiaji_pages/page_169.webp", "《大游年歌》八宅八卦游年吉凶配图。"),
        ClassicBookDiagram("p172", "《洛书》九宫顺行图", "卷三 · 第172页", "yuxiaji_pages/page_172.webp", "紫白九星九宫顺飞排盘原图。"),
        ClassicBookDiagram("p179", "飞宫掌诀图", "卷三 · 第179页", "yuxiaji_pages/page_179.webp", "左手九宫飞星排布掌诀原图。"),
        ClassicBookDiagram("p213", "张天师圣像与祛病总符原页", "卷四 · 第213页", "yuxiaji_pages/page_213.webp", "故宫本校勘本张天师像与祛病符咒开篇。"),
        ClassicBookDiagram("p219", "镇诸怪符法全11道原页", "卷四 · 第219页", "yuxiaji_pages/page_219.webp", "一页尽览居家出行十一道镇诸怪传统符图。"),
        ClassicBookDiagram("p231", "十二地支日镇恶梦符原页", "卷四 · 第231页", "yuxiaji_pages/page_231.webp", "子日至亥日十二道镇恶梦安神符全图。")
    )

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val am = context.assets
            chapters = runCatching {
                json.decodeFromString<List<BookChapter>>(am.open("data/yuxiaji_corpus.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            fullDreams = runCatching {
                json.decodeFromString<List<FullDreamRecord>>(am.open("data/zhougong_dreams_full.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            dimu60 = runCatching {
                json.decodeFromString<List<DimuYearRecord>>(am.open("data/dimu_jing_60.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            talismans = runCatching {
                json.decodeFromString<List<AuthenticTalisman>>(am.open("data/talismans_catalog.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            initialized = true
        }
    }

    /** Used by JVM unit tests to verify real bundled asset files directly. */
    fun initFromDirectory(dataDir: File) {
        synchronized(this) {
            chapters = json.decodeFromString(File(dataDir, "yuxiaji_corpus.json").readText(Charsets.UTF_8))
            fullDreams = json.decodeFromString(File(dataDir, "zhougong_dreams_full.json").readText(Charsets.UTF_8))
            dimu60 = json.decodeFromString(File(dataDir, "dimu_jing_60.json").readText(Charsets.UTF_8))
            talismans = json.decodeFromString(File(dataDir, "talismans_catalog.json").readText(Charsets.UTF_8))
            initialized = true
        }
    }

    fun allChapters(): List<BookChapter> = chapters
    fun volumes(): List<String> = listOf("全部") + chapters.map { it.volume }.distinct()
    fun chapterById(id: String): BookChapter? = chapters.firstOrNull { it.id == id }

    fun searchFullBook(query: String, volumeFilter: String = "全部", limit: Int = 12): List<BookSearchHit> {
        val q = query.trim()
        val terms = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        val pool = if (volumeFilter == "全部") chapters else chapters.filter { it.volume == volumeFilter }
        if (terms.isEmpty()) {
            return pool.take(limit).map { BookSearchHit(it, it.content.take(120).replace('\n', ' '), 1) }
        }
        val hits = mutableListOf<BookSearchHit>()
        for (ch in pool) {
            var score = 0
            var firstIdx = -1
            for (t in terms) {
                if (ch.title.contains(t, ignoreCase = true)) score += 12
                val idx = ch.content.indexOf(t, ignoreCase = true)
                if (idx >= 0) {
                    score += 4
                    if (firstIdx == -1 || idx < firstIdx) firstIdx = idx
                    // Count additional occurrences up to 5
                    var next = ch.content.indexOf(t, idx + t.length, ignoreCase = true)
                    var extra = 0
                    while (next >= 0 && extra < 5) {
                        score += 1
                        extra++
                        next = ch.content.indexOf(t, next + t.length, ignoreCase = true)
                    }
                }
            }
            if (score > 0) {
                val snippet = if (firstIdx >= 0) {
                    val start = (firstIdx - 32).coerceAtLeast(0)
                    val end = (firstIdx + 128).coerceAtMost(ch.content.length)
                    val prefix = if (start > 0) "…" else ""
                    val suffix = if (end < ch.content.length) "…" else ""
                    "$prefix${ch.content.substring(start, end).replace('\n', ' ')}$suffix"
                } else {
                    ch.content.take(120).replace('\n', ' ')
                }
                hits.add(BookSearchHit(ch, snippet, score))
            }
        }
        return hits.sortedWith(compareByDescending<BookSearchHit> { it.score }.thenBy { it.chapter.page }).take(limit)
    }

    fun allFullDreams(): List<FullDreamRecord> = fullDreams
    fun fullDreamSections(): List<String> = listOf("全部") + fullDreams.map { it.sec }.distinct()

    fun searchFullDreams(query: String, sectionFilter: String = "全部"): List<FullDreamRecord> {
        val q = query.trim()
        return fullDreams.filter { d ->
            val secOk = sectionFilter == "全部" || d.sec == sectionFilter
            val qOk = q.isEmpty() || d.text.contains(q, ignoreCase = true) || d.sec.contains(q, ignoreCase = true)
            secOk && qOk
        }
    }

    fun allDimu60(): List<DimuYearRecord> = dimu60

    fun dimuForSolarYear(solarYear: Int): DimuYearRecord? {
        if (dimu60.isEmpty()) return null
        val idx = ((solarYear - 1984) % 60 + 60) % 60
        return dimu60.getOrNull(idx)
    }

    fun allTalismans(): List<AuthenticTalisman> = talismans
    fun talismanGroups(): List<String> = listOf("全部", "张天师祛病符", "镇诸怪符法", "镇恶梦符", "出行护行法")

    fun talismansByGroup(group: String): List<AuthenticTalisman> =
        if (group == "全部") talismans else talismans.filter { it.group == group }

    fun todayTianshiTalisman(lunarDay: Int): AuthenticTalisman? =
        talismans.firstOrNull { it.group == "张天师祛病符" && it.dayNumber == lunarDay.coerceIn(1, 30) }

    fun todayDreamTalisman(dayBranch: String): AuthenticTalisman? =
        talismans.firstOrNull { it.group == "镇恶梦符" && it.branch == dayBranch }
}
