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
    val mood: String,
    val plain: String = ""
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

@Serializable
data class DeityFeastRecord(
    val month: Int,
    val day: Int,
    val dateLabel: String,
    val category: String,
    val title: String
)

@Serializable
data class XuZhenjunDayRecord(
    val index: Int,
    val ganZhi: String,
    val tag: String,
    val text: String
)

@Serializable
data class AncientDreamStory(
    val title: String,
    val content: String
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

    private data class IndexedChapter(
        val chapter: BookChapter,
        val normTitle: String,
        val normContent: String,
        val normVolume: String
    )

    private data class IndexedDream(
        val record: FullDreamRecord,
        val normText: String,
        val normPlain: String,
        val normSec: String
    )

    @Volatile
    private var initialized = false

    private var chapters: List<BookChapter> = emptyList()
    private var indexedChapters: List<IndexedChapter> = emptyList()
    private var fullDreams: List<FullDreamRecord> = emptyList()
    private var indexedDreams: List<IndexedDream> = emptyList()
    private var dimu60: List<DimuYearRecord> = emptyList()
    private var talismans: List<AuthenticTalisman> = emptyList()
    private var deities: List<DeityFeastRecord> = emptyList()
    private var xuZhenjun60: List<XuZhenjunDayRecord> = emptyList()
    private var ancientDreams: List<AncientDreamStory> = emptyList()

    private fun rebuildSearchIndexes() {
        indexedChapters = chapters.map { ch ->
            IndexedChapter(
                chapter = ch,
                normTitle = SmartChineseSearch.normalize(ch.title),
                normContent = SmartChineseSearch.normalize(ch.content),
                normVolume = SmartChineseSearch.normalize(ch.volume)
            )
        }
        indexedDreams = fullDreams.map { d ->
            IndexedDream(
                record = d,
                normText = SmartChineseSearch.normalize(d.text),
                normPlain = SmartChineseSearch.normalize(d.plain),
                normSec = SmartChineseSearch.normalize(d.sec)
            )
        }
    }

    private val STAR_ASSET_MAP = mapOf(
        "太阳星" to "stars/star_taiyang.webp",
        "太阴星" to "stars/star_taiyin.webp",
        "木星" to "stars/star_muxing.webp",
        "火星" to "stars/star_huoxing.webp",
        "土星" to "stars/star_tuxing.webp",
        "金星" to "stars/star_jinxing.webp",
        "水星" to "stars/star_shuixing.webp",
        "罗睺星" to "stars/star_luohou.webp",
        "计都星" to "stars/star_jidu.webp"
    )

    private val MANSION_BOOK_ORDER = listOf(
        "角木蛟", "亢金龙", "氐土貉", "房日兔", "心月狐", "尾火虎", "箕水豹", "斗木獬",
        "牛金牛", "女土蝠", "虚日鼠", "危月燕", "室火猪", "壁水貐", "奎木狼", "娄金狗",
        "胃土雉", "昴日鸡", "毕月乌", "参水猿", "觜火猴", "井木犴", "鬼金羊", "柳土獐",
        "星日马", "张月鹿", "翼火蛇", "轸水蚓"
    )

    fun starPortraitAsset(starName: String): String =
        STAR_ASSET_MAP[starName] ?: "stars/star_taiyang.webp"

    fun mansionPortraitAsset(mansionName: String): String {
        val idx = MANSION_BOOK_ORDER.indexOf(mansionName)
        val num = if (idx >= 0) idx + 1 else 1
        return "mansions/mansion_%02d.webp".format(num)
    }

    fun allMansionNamesInBookOrder(): List<String> = MANSION_BOOK_ORDER

    val CLASSIC_DIAGRAMS: List<ClassicBookDiagram> = listOf(
        ClassicBookDiagram("p220", "《李淳风六壬时课》原书正页", "卷四 · 第220页", "yuxiaji_pages/page_220.webp", "小六壬大安至空亡六宫起例与八句断诀原典书影。"),
        ClassicBookDiagram("p107", "喜神方位与鹤神方位之图", "卷二 · 第107页", "yuxiaji_pages/page_107.webp", "传统每日喜神、鹤神所居八方图示。"),
        ClassicBookDiagram("p115", "诸葛武侯选择逐年出行图", "卷二 · 第115页", "yuxiaji_pages/page_115.webp", "古本流传的诸葛武侯逐月出行吉凶方位总图。"),
        ClassicBookDiagram("p153", "十二属相掌诀与月建图", "卷三 · 第153页", "yuxiaji_pages/page_153.webp", "手掌十二地支定位与生肖相冲起例图。"),
        ClassicBookDiagram("p160", "嫁娶不将图原书图示", "卷三 · 第160页", "yuxiaji_pages/page_160.webp", "传统婚嫁择日《不将图》干支避忌对照原页。"),
        ClassicBookDiagram("p163", "嫁娶周堂与纳婿周堂图", "卷三 · 第163页", "yuxiaji_pages/page_163.webp", "传统婚嫁堂屋吉凶方位周堂原图。"),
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
            deities = runCatching {
                json.decodeFromString<List<DeityFeastRecord>>(am.open("data/deity_calendar.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            xuZhenjun60 = runCatching {
                json.decodeFromString<List<XuZhenjunDayRecord>>(am.open("data/xu_zhenjun_60.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            ancientDreams = runCatching {
                json.decodeFromString<List<AncientDreamStory>>(am.open("data/ancient_dreams.json").bufferedReader().use { it.readText() })
            }.getOrDefault(emptyList())
            rebuildSearchIndexes()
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
            deities = json.decodeFromString(File(dataDir, "deity_calendar.json").readText(Charsets.UTF_8))
            xuZhenjun60 = json.decodeFromString(File(dataDir, "xu_zhenjun_60.json").readText(Charsets.UTF_8))
            ancientDreams = json.decodeFromString(File(dataDir, "ancient_dreams.json").readText(Charsets.UTF_8))
            rebuildSearchIndexes()
            initialized = true
        }
    }

    fun allChapters(): List<BookChapter> = chapters
    fun volumes(): List<String> = listOf("全部") + chapters.map { it.volume }.distinct()
    fun chapterById(id: String): BookChapter? = chapters.firstOrNull { it.id == id }

    fun searchFullBook(query: String, volumeFilter: String = "全部", limit: Int = 12): List<BookSearchHit> {
        val q = SmartChineseSearch.normalize(query)
        val pool = if (volumeFilter == "全部") indexedChapters else indexedChapters.filter { it.chapter.volume == volumeFilter }
        if (q.isEmpty()) {
            return pool.take(limit).map { BookSearchHit(it.chapter, it.chapter.content.take(120).replace('\n', ' '), 1) }
        }
        val terms = SmartChineseSearch.extractPrimaryTerms(q)
        val probeTokens = buildList {
            addAll(terms)
            terms.forEach { t ->
                addAll(SmartChineseSearch.synonymsFor(t))
                addAll(SmartChineseSearch.extractSubTokens(t))
            }
        }.distinct()

        val hits = mutableListOf<BookSearchHit>()
        for (item in pool) {
            val score = SmartChineseSearch.scorePreNormalized(
                rawQuery = q,
                normTitle = item.normTitle,
                normOriginal = item.normContent,
                normCategory = item.normVolume,
                isDreamQuery = false
            )
            if (score > 0) {
                val ch = item.chapter
                val firstIdx = probeTokens.mapNotNull { tok ->
                    val idx = item.normContent.indexOf(tok)
                    if (idx >= 0) idx else null
                }.minOrNull() ?: -1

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
        val pool = if (sectionFilter == "全部") indexedDreams else indexedDreams.filter { it.record.sec == sectionFilter }
        val q = query.trim()
        if (q.isEmpty()) return pool.map { it.record }

        return pool.mapNotNull { item ->
            val score = SmartChineseSearch.scorePreNormalized(
                rawQuery = q,
                normOriginal = item.normText,
                normPlain = item.normPlain,
                normCategory = item.normSec,
                isDreamQuery = true
            )
            if (score > 0) item.record to score else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun allDimu60(): List<DimuYearRecord> = dimu60

    fun searchDimu60(query: String): List<DimuYearRecord> {
        val q = SmartChineseSearch.normalize(query)
        if (q.isEmpty()) return dimu60
        // If user entered a 4-digit solar year (e.g. 2026 / 2035), directly resolve its exact Jiazi index!
        val yearMatch = Regex("^(19\\d{2}|20\\d{2}|2100)$").find(q)?.value?.toIntOrNull()
        val exactYearIdx = if (yearMatch != null) ((yearMatch - 1984) % 60 + 60) % 60 else -1

        return dimu60.mapNotNull { rec ->
            var score = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = rec.ganZhi,
                keywords = rec.sampleYears.split("/", " ").filter { it.isNotBlank() },
                originalText = rec.verse
            )
            if (rec.index == exactYearIdx) score += 200
            if (score > 0) rec to score else null
        }
            .sortedWith(compareByDescending<Pair<DimuYearRecord, Int>> { it.second }.thenBy { it.first.index })
            .map { it.first }
    }

    fun dimuForSolarYear(solarYear: Int): DimuYearRecord? {
        if (dimu60.isEmpty()) return null
        val idx = ((solarYear - 1984) % 60 + 60) % 60
        return dimu60.getOrNull(idx)
    }

    fun allTalismans(): List<AuthenticTalisman> = talismans
    fun talismanGroups(): List<String> = listOf("全部", "张天师祛病符", "镇诸怪符法", "镇恶梦符", "出行护行法")

    fun talismansByGroup(group: String): List<AuthenticTalisman> =
        if (group == "全部") talismans else talismans.filter { it.group == group }

    fun searchTalismans(query: String, groupFilter: String = "全部"): List<AuthenticTalisman> {
        val pool = talismansByGroup(groupFilter)
        val q = SmartChineseSearch.normalize(query)
        if (q.isEmpty()) return pool
        val dayNumQuery = q.toIntOrNull()

        return pool.mapNotNull { t ->
            var score = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = t.name,
                keywords = listOfNotNull(
                    t.branch.takeIf { it.isNotBlank() }?.let { "${it}日" },
                    if (t.dayNumber > 0) t.dayNumber.toString() else null
                ),
                originalText = t.originalText,
                plainNote = t.culturalNote,
                categoryTag = t.group
            )
            if (dayNumQuery != null && dayNumQuery in 1..30 && t.dayNumber == dayNumQuery) {
                score += 180
            }
            if (score > 0) t to score else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun todayTianshiTalisman(lunarDay: Int): AuthenticTalisman? =
        talismans.firstOrNull { it.group == "张天师祛病符" && it.dayNumber == lunarDay.coerceIn(1, 30) }

    fun todayDreamTalisman(dayBranch: String): AuthenticTalisman? =
        talismans.firstOrNull { it.group == "镇恶梦符" && it.branch == dayBranch }

    fun allDeities(): List<DeityFeastRecord> = deities

    fun deitiesForLunarDate(month: Int, day: Int): List<DeityFeastRecord> =
        deities.filter { it.month == month && it.day == day }

    fun deitiesForMonth(month: Int): List<DeityFeastRecord> =
        if (month == 0) deities else deities.filter { it.month == month }

    fun searchDeities(query: String, monthFilter: Int = 0): List<DeityFeastRecord> {
        val pool = deitiesForMonth(monthFilter)
        val q = query.trim()
        if (q.isEmpty()) return pool

        return pool.mapNotNull { rec ->
            val score = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = rec.title,
                keywords = listOf(rec.dateLabel),
                categoryTag = rec.category
            )
            if (score > 0) rec to score else null
        }
            .sortedWith(compareByDescending<Pair<DeityFeastRecord, Int>> { it.second }.thenBy { it.first.month }.thenBy { it.first.day })
            .map { it.first }
    }

    fun allXuZhenjun60(): List<XuZhenjunDayRecord> = xuZhenjun60

    fun xuZhenjunForGanZhi(gz: String): XuZhenjunDayRecord? =
        xuZhenjun60.firstOrNull { it.ganZhi == gz }

    fun allAncientDreams(): List<AncientDreamStory> = ancientDreams

    fun searchAncientDreams(query: String): List<AncientDreamStory> {
        val q = query.trim()
        if (q.isEmpty()) return ancientDreams
        return ancientDreams.mapNotNull { st ->
            val score = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = st.title,
                originalText = st.content,
                isDreamQuery = true
            )
            if (score > 0) st to score else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }
}
