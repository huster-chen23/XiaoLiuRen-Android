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
    val content: String,
    val pageAssets: List<String> = emptyList()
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
    val volume: String,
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

    private val SOLAR_TERM_PAGE_MAP = mapOf(
        "立春" to "yuxiaji_pages/page_185.webp", "雨水" to "yuxiaji_pages/page_185.webp",
        "惊蛰" to "yuxiaji_pages/page_186.webp", "春分" to "yuxiaji_pages/page_186.webp",
        "清明" to "yuxiaji_pages/page_187.webp", "谷雨" to "yuxiaji_pages/page_187.webp",
        "立夏" to "yuxiaji_pages/page_188.webp", "小满" to "yuxiaji_pages/page_188.webp",
        "芒种" to "yuxiaji_pages/page_189.webp", "夏至" to "yuxiaji_pages/page_189.webp",
        "小暑" to "yuxiaji_pages/page_190.webp", "大暑" to "yuxiaji_pages/page_190.webp",
        "立秋" to "yuxiaji_pages/page_191.webp", "处暑" to "yuxiaji_pages/page_191.webp",
        "白露" to "yuxiaji_pages/page_192.webp", "秋分" to "yuxiaji_pages/page_192.webp",
        "寒露" to "yuxiaji_pages/page_193.webp", "霜降" to "yuxiaji_pages/page_193.webp",
        "立冬" to "yuxiaji_pages/page_194.webp", "小雪" to "yuxiaji_pages/page_194.webp",
        "大雪" to "yuxiaji_pages/page_195.webp", "冬至" to "yuxiaji_pages/page_195.webp",
        "小寒" to "yuxiaji_pages/page_196.webp", "大寒" to "yuxiaji_pages/page_196.webp"
    )

    fun solarTermPageAsset(termName: String): String =
        SOLAR_TERM_PAGE_MAP[termName] ?: "yuxiaji_pages/page_185.webp"

    val CLASSIC_DIAGRAMS: List<ClassicBookDiagram> = listOf(
        // ==================== 卷三 · 五行、干支与风水核心古图（最常用置前） ====================
        ClassicBookDiagram("p141", "卷三", "《五行相生图》与《五行相克图》", "卷三 · 第141页", "yuxiaji_pages/page_141.webp", "原书经典圆环《五行相生图》（金生水→水生木→木生火→火生土→土生金）与五角星《五行相克图》双全图。"),
        ClassicBookDiagram("p140", "卷三", "《天干五行图》与《地支五行图》", "卷三 · 第140页", "yuxiaji_pages/page_140.webp", "十天干东西南北中五方配图与十二地支四方四季五行圆盘原图。"),
        ClassicBookDiagram("p154", "卷三", "《地支相穿(六害)图》与《地支三合图》", "卷三 · 第154页", "yuxiaji_pages/page_154.webp", "古本十二地支相穿六害连线图与申子辰/寅午戌/巳酉丑/亥卯未三合局古图。"),
        ClassicBookDiagram("p155", "卷三", "《地支六合图》与五虎遁/五鼠遁", "卷三 · 第155页", "yuxiaji_pages/page_155.webp", "子丑/寅亥/卯戌/辰酉/巳申/午未六合连线图与年上起月、日上起时口诀原页。"),
        ClassicBookDiagram("p153", "卷三", "《十二属相掌诀图》与地支相冲", "卷三 · 第153页", "yuxiaji_pages/page_153.webp", "手掌十二地支定位与生肖六冲起例原图。"),
        ClassicBookDiagram("p169", "卷三", "《七星临八卦》阳宅八宅图", "卷三 · 第169页", "yuxiaji_pages/page_169.webp", "《大游年歌》八宅八卦游年四吉四凶配图原页。"),
        ClassicBookDiagram("p171", "卷三", "《年神方位图》全图", "卷三 · 第171页", "yuxiaji_pages/page_171.webp", "太岁、岁破、三煞、力士、蚕室等年家诸神九宫方位总图。"),
        ClassicBookDiagram("p172", "卷三", "《洛书》九宫顺行图", "卷三 · 第172页", "yuxiaji_pages/page_172.webp", "紫白九星入中宫九宫顺飞排盘原图。"),
        ClassicBookDiagram("p179", "卷三", "《飞宫掌诀图》", "卷三 · 第179页", "yuxiaji_pages/page_179.webp", "左手九宫飞星排布掌诀原图。"),
        ClassicBookDiagram("p180", "卷三", "《飞宫祖〈洛书〉图》与六德详解", "卷三 · 第180页", "yuxiaji_pages/page_180.webp", "洛书戴九履一、左三右七数阵八卦原图。"),
        ClassicBookDiagram("p160", "卷三", "《嫁娶不将图》原书图示", "卷三 · 第160页", "yuxiaji_pages/page_160.webp", "传统婚嫁择日男女合婚与《不将图》干支避忌对照原页。"),
        ClassicBookDiagram("p161", "卷三", "《月厌与嫁娶不将月表》", "卷三 · 第161页", "yuxiaji_pages/page_161.webp", "十二个月月厌厌对与嫁娶不将干支明细总表原页。"),
        ClassicBookDiagram("p163", "卷三", "《嫁娶周堂图》与《纳婿周堂图》", "卷三 · 第163页", "yuxiaji_pages/page_163.webp", "传统婚嫁大月顺数、小月逆数八位周堂吉凶原图。"),
        ClassicBookDiagram("p142", "卷三", "《十干论》木刻插图 · 甲木/乙木", "卷三 · 第142页", "yuxiaji_pages/page_142.webp", "明清古本《十干论》甲阳木栋梁、乙阴木花草木刻插画原页。"),
        ClassicBookDiagram("p143", "卷三", "《十干论》木刻插图 · 丙火/丁火", "卷三 · 第143页", "yuxiaji_pages/page_143.webp", "原书丙阳火太阳、丁阴火灯烛木刻插画原页。"),
        ClassicBookDiagram("p144", "卷三", "《十干论》木刻插图 · 戊土/己土", "卷三 · 第144页", "yuxiaji_pages/page_144.webp", "原书戊阳土冈陵、己阴土田园木刻插画原页。"),
        ClassicBookDiagram("p145", "卷三", "《十干论》木刻插图 · 庚金/辛金", "卷三 · 第145页", "yuxiaji_pages/page_145.webp", "原书庚阳金斧钺、辛阴金珠玉木刻插画原页。"),
        ClassicBookDiagram("p146", "卷三", "《十干论》木刻插图 · 壬水/癸水", "卷三 · 第146页", "yuxiaji_pages/page_146.webp", "原书壬阳水江海、癸阴水雨露木刻插画原页。"),
        ClassicBookDiagram("p147", "卷三", "《十二支论》木刻插图 · 子水/丑土", "卷三 · 第147页", "yuxiaji_pages/page_147.webp", "原书子阳水、丑阴土古典木刻人物神兽插画原页。"),
        ClassicBookDiagram("p148", "卷三", "《十二支论》木刻插图 · 寅木/卯木", "卷三 · 第148页", "yuxiaji_pages/page_148.webp", "原书寅阳木、卯阴木古典木刻插画原页。"),
        ClassicBookDiagram("p149", "卷三", "《十二支论》木刻插图 · 辰土/巳火", "卷三 · 第149页", "yuxiaji_pages/page_149.webp", "原书辰阳土、巳阴火古典木刻插画原页。"),
        ClassicBookDiagram("p150", "卷三", "《十二支论》木刻插图 · 午火/未土", "卷三 · 第150页", "yuxiaji_pages/page_150.webp", "原书午阳火、未阴土古典木刻插画原页。"),
        ClassicBookDiagram("p151", "卷三", "《十二支论》木刻插图 · 申金/酉金", "卷三 · 第151页", "yuxiaji_pages/page_151.webp", "原书申阳金、酉阴金古典木刻插画原页。"),
        ClassicBookDiagram("p152", "卷三", "《十二支论》木刻插图 · 戌土/亥水", "卷三 · 第152页", "yuxiaji_pages/page_152.webp", "原书戌阳土、亥阴水古典木刻插画原页。"),
        ClassicBookDiagram("p185", "卷三", "《二十四节气》木刻画 · 立春/雨水", "卷三 · 第185页", "yuxiaji_pages/page_185.webp", "原书立春与雨水节气古风木刻插画及七十二候集解。"),
        ClassicBookDiagram("p186", "卷三", "《二十四节气》木刻画 · 惊蛰/春分", "卷三 · 第186页", "yuxiaji_pages/page_186.webp", "原书惊蛰与春分节气古风木刻插画。"),
        ClassicBookDiagram("p187", "卷三", "《二十四节气》木刻画 · 清明/谷雨", "卷三 · 第187页", "yuxiaji_pages/page_187.webp", "原书清明与谷雨节气古风木刻插画。"),
        ClassicBookDiagram("p188", "卷三", "《二十四节气》木刻画 · 立夏/小满", "卷三 · 第188页", "yuxiaji_pages/page_188.webp", "原书立夏与小满节气古风木刻插画。"),
        ClassicBookDiagram("p189", "卷三", "《二十四节气》木刻画 · 芒种/夏至", "卷三 · 第189页", "yuxiaji_pages/page_189.webp", "原书芒种与夏至节气古风木刻插画。"),
        ClassicBookDiagram("p190", "卷三", "《二十四节气》木刻画 · 小暑/大暑", "卷三 · 第190页", "yuxiaji_pages/page_190.webp", "原书小暑与大暑节气古风木刻插画。"),
        ClassicBookDiagram("p191", "卷三", "《二十四节气》木刻画 · 立秋/处暑", "卷三 · 第191页", "yuxiaji_pages/page_191.webp", "原书立秋与处暑节气古风木刻插画。"),
        ClassicBookDiagram("p192", "卷三", "《二十四节气》木刻画 · 白露/秋分", "卷三 · 第192页", "yuxiaji_pages/page_192.webp", "原书白露与秋分节气古风木刻插画。"),
        ClassicBookDiagram("p193", "卷三", "《二十四节气》木刻画 · 寒露/霜降", "卷三 · 第193页", "yuxiaji_pages/page_193.webp", "原书寒露与霜降节气古风木刻插画。"),
        ClassicBookDiagram("p194", "卷三", "《二十四节气》木刻画 · 立冬/小雪", "卷三 · 第194页", "yuxiaji_pages/page_194.webp", "原书立冬与小雪节气古风木刻插画。"),
        ClassicBookDiagram("p195", "卷三", "《二十四节气》木刻画 · 大雪/冬至", "卷三 · 第195页", "yuxiaji_pages/page_195.webp", "原书大雪与冬至节气古风木刻插画。"),
        ClassicBookDiagram("p196", "卷三", "《二十四节气》木刻画 · 小寒/大寒", "卷三 · 第196页", "yuxiaji_pages/page_196.webp", "原书小寒与大寒节气古风木刻插画。"),

        // ==================== 卷一 · 圣像、九曜、天文与月星古图 ====================
        ClassicBookDiagram("p018", "卷一", "《许真君圣像》与卷一开篇", "卷一 · 第18页", "yuxiaji_pages/page_018.webp", "东晋许逊真君高清木刻圣像与《玉匣记》开卷总序。"),
        ClassicBookDiagram("p051", "卷一", "《看男女值年星辰属命之图》", "卷一 · 第51页", "yuxiaji_pages/page_051.webp", "男女虚岁九曜行年值星全表原书书影。"),
        ClassicBookDiagram("p075", "卷一", "《定太阳出没图》与定寅时歌", "卷一 · 第75页", "yuxiaji_pages/page_075.webp", "古本十二月昼夜日影出没圆盘天文古图。"),
        ClassicBookDiagram("p079", "卷一", "《逐月吉星总图》", "卷一 · 第79页", "yuxiaji_pages/page_079.webp", "十二个月天德、月德、天喜、天富、天医、天马、地财吉星总表。"),
        ClassicBookDiagram("p082", "卷一", "《逐月凶星总图》", "卷一 · 第82页", "yuxiaji_pages/page_082.webp", "十二个月天罡、天狱、月建转杀、天火、地火、月厌凶星总表。"),

        // ==================== 卷二 · 出行、鹤神与神煞古图 ====================
        ClassicBookDiagram("p093", "卷二", "《赤口日·大小空亡日总表》", "卷二 · 第93页", "yuxiaji_pages/page_093.webp", "逐月赤口日、大小空亡日、四不祥、天贼日古本速查总表。"),
        ClassicBookDiagram("p107", "卷二", "《喜神方位之图》与《鹤神方位之图》", "卷二 · 第107页", "yuxiaji_pages/page_107.webp", "传统每日喜神、鹤神所居八方图示。"),
        ClassicBookDiagram("p109", "卷二", "《鹤神日月出游方向图》", "卷二 · 第109页", "yuxiaji_pages/page_109.webp", "鹤神日游方与月游方八方星宿对照原图。"),
        ClassicBookDiagram("p111", "卷二", "《上官赴任天迁图》", "卷二 · 第111页", "yuxiaji_pages/page_111.webp", "古代赴任履新、职场晋升择日环形十二宫天迁古图。"),
        ClassicBookDiagram("p115", "卷二", "《诸葛武侯选择逐年出行图》", "卷二 · 第115页", "yuxiaji_pages/page_115.webp", "古本流传的诸葛武侯三元将军逐月出行吉凶方位总图。"),
        ClassicBookDiagram("p118", "卷二", "《出行四纵五横护行法》原页", "卷二 · 第118页", "yuxiaji_pages/page_118.webp", "紧急出行不及择日时的传统四纵五横护行法图示与口诀。"),
        ClassicBookDiagram("p134", "卷二", "《除灵周堂图》", "卷二 · 第134页", "yuxiaji_pages/page_134.webp", "卷二传统礼俗除灵周堂方位原图。"),

        // ==================== 卷四 · 六壬、杂占与道家符箓原页 ====================
        ClassicBookDiagram("p220", "卷四", "《李淳风六壬时课》原书正页", "卷四 · 第220页", "yuxiaji_pages/page_220.webp", "小六壬大安至空亡六宫起例与八句断诀原典书影。"),
        ClassicBookDiagram("p212", "卷四", "《占鸦鸣鹊噪八方表》与《占灯花法》", "卷四 · 第212页", "yuxiaji_pages/page_212.webp", "卷四乌鸦喜鹊八方五时吉凶原书矩阵表与占灯花法原页。"),
        ClassicBookDiagram("p213", "卷四", "《张天师圣像与祛病总符》原页", "卷四 · 第213页", "yuxiaji_pages/page_213.webp", "故宫本校勘本张天师像与祛病符咒开篇。"),
        ClassicBookDiagram("p219", "卷四", "《镇诸怪符法》全11道原页", "卷四 · 第219页", "yuxiaji_pages/page_219.webp", "一页尽览居家出行十一道镇诸怪传统符图。"),
        ClassicBookDiagram("p231", "卷四", "《十二地支日镇恶梦符》原页", "卷四 · 第231页", "yuxiaji_pages/page_231.webp", "子日至亥日十二道镇恶梦安神符全图。")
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
