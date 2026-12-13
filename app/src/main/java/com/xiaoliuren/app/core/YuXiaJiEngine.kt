package com.xiaoliuren.app.core

import java.time.DayOfWeek

data class GodDirections(
    val wealthGod: String,    // 财神方位（卷三·财神方位歌）
    val joyGod: String,       // 喜神方位（卷三·喜神方位歌）
    val fortuneGod: String,   // 福神方位（卷三·福神方位歌）
    val avoidGhost: String    // 日破败五鬼方（卷三·宜避）
)

data class JianChuInfo(
    val name: String,         // 建除满平定执破危成收开闭
    val isHuangDao: Boolean,  // 除危定执成开=黄道，建满平收破闭=黑道
    val summary: String,      // 卷三《黄黑道日》断语
    val pengZuLine: String    // 卷二《彭祖百忌日》建除句
)

data class MansionInfo(
    val name: String,         // 如 角木蛟
    val palaceGroup: String,  // 东方青龙 / 北方玄武 / 西方白虎 / 南方朱雀
    val isAuspicious: Boolean,
    val poemCouple: String    // 卷一《二十八宿值日吉凶歌》前两句
)

data class HuangDaoHourInfo(
    val shichenNumber: Int,
    val godName: String,      // 青龙/明堂/天刑/.../勾陈
    val isAuspicious: Boolean // 青龙、明堂、金匮、天德、玉堂、司命=吉时
)

data class YuXiaJiDailyInfo(
    val dayGanZhi: GanZhi,
    val directions: GodDirections,
    val jianChu: JianChuInfo,
    val mansion: MansionInfo,
    val pengZuGan: String,
    val pengZuZhi: String,
    val auspiciousTags: List<String>,
    val tabooWarnings: List<String>,
    val huangDaoHours: List<HuangDaoHourInfo>
) {
    val pengZuFull: String
        get() = "$pengZuGan；$pengZuZhi"

    fun huangDaoForShichen(shichenNumber: Int): HuangDaoHourInfo =
        huangDaoHours[(shichenNumber - 1).coerceIn(0, 11)]
}

enum class OmenCategory(val title: String, val subtitle: String) {
    EYE_TWITCH("眼跳法", "分左眼 / 右眼（卷四）"),
    EAR_HEAT("耳热法", "耳朵发烫发热（卷四）"),
    EAR_RING("耳鸣法", "分左耳 / 右耳（卷四）"),
    SNEEZE("嚏喷法", "无故打喷嚏（卷四）"),
    HEART_STARTLE("心惊法", "忽然心惊肉跳（卷四）"),
    MAGPIE("鹊噪法", "喜鹊鸣叫报兆（卷四）"),
    FACE_HEAT("面热法", "面部无故发热（卷四）")
}

/**
 * Deterministic engine derived directly from 《绘图全本玉匣记》(许真君著；郑同点校).
 */
object YuXiaJiEngine {

    // 卷三 p.156-157 喜神方位歌 / 财神方位歌 / 福神方位歌 / 日破败五鬼方
    fun godDirections(stemIndex: Int): GodDirections {
        val s = ((stemIndex % 10) + 10) % 10
        val wealth = when (s) {
            0, 1 -> "东北方" // 甲乙东北是财神
            2, 3 -> "西南方" // 丙丁向在西南方
            4, 5 -> "正北方" // 戊己正北坐方位
            6, 7 -> "正东方" // 庚辛正东去安身
            else -> "正南方" // 壬癸原来正南方
        }
        val joy = when (s) {
            0, 5 -> "东北方(艮)" // 甲己在艮
            1, 6 -> "西北方(乾)" // 乙庚乾
            2, 7 -> "西南方(坤)" // 丙辛坤位喜神安
            3, 8 -> "正南方(离)" // 丁壬只在离宫坐
            else -> "东南方(巽)" // 戊癸游来在巽间
        }
        val fortune = when (s) {
            0, 1 -> "东南方"     // 甲乙东南是福神
            2, 3 -> "正东方"     // 丙丁正东是堪宜
            4 -> "正北方"        // 戊北
            5 -> "正南方"        // 己南
            6, 7 -> "西南方(坤)" // 庚辛坤
            8 -> "西北方(乾)"    // 壬在乾方
            else -> "正西方"     // 癸在西
        }
        val ghost = when (s) {
            0, 5 -> "东南方"     // 甲己东南
            1, 6 -> "东北方(艮)" // 乙庚艮
            2, 7 -> "正北方"     // 丙辛正北君休问
            3, 8 -> "西北方"     // 丁壬西北定是真
            else -> "西南方"     // 戊癸莫向西南奔
        }
        return GodDirections(
            wealthGod = wealth,
            joyGod = joy,
            fortuneGod = fortune,
            avoidGhost = ghost
        )
    }

    // 卷二 p.100 彭祖百忌日（十天干）
    private val PENGZU_STEMS = arrayOf(
        "甲不开仓，主物耗亡",
        "乙不栽植，千株不长",
        "丙不修灶，必见火殃",
        "丁不剃头，头主生疮",
        "戊不受田，田主不祥",
        "己不破券，二主并亡",
        "庚不经络，织机虚张",
        "辛不合酱，主人不尝",
        "壬不决水，难更堤防",
        "癸不词讼，理弱敌强"
    )

    // 卷二 p.100 彭祖百忌日（十二地支）
    private val PENGZU_BRANCHES = arrayOf(
        "子不问卜，自惹灾殃",
        "丑不冠带，主不还乡",
        "寅不祭祀，鬼神不尝",
        "卯不穿井，泉水不香",
        "辰不哭泣，必主重丧",
        "巳不远行，财物埋藏",
        "午不修盖，屋主更张",
        "未不服药，毒气入肠",
        "申不安床，鬼祟入房",
        "酉不杀鸡，再养难常",
        "戌不吃犬，作怪上床",
        "亥不嫁娶，必主分张"
    )

    // 卷二 p.100 & 卷三 p.156,176 十二建除（建满平收黑，除危定执黄，成开皆可用，闭破不相当）
    private val JIANCHU_LIST = listOf(
        JianChuInfo("建", false, "黑道·建宜出行，不可开仓动土", "建可出行，不可开仓"),
        JianChuInfo("除", true, "黄道·除旧布新、疗病服药大良", "除可服药，针灸亦良"),
        JianChuInfo("满", false, "黑道·满宜修仓肆市，忌服药", "满可肆市，服药遭殃"),
        JianChuInfo("平", false, "黑道·诸事平常，宜修补涂泥", "平可涂泥，安机吉昌"),
        JianChuInfo("定", true, "黄道·安定成局，宜冠带入学", "定可进畜，入学名扬"),
        JianChuInfo("执", true, "黄道·宜执掌捕捉、核查收尾", "执可捕捉，贼盗难藏"),
        JianChuInfo("破", false, "黑道·岁破大耗，诸事慎行只宜治病", "破宜治病，必主安康"),
        JianChuInfo("危", true, "黄道·虽名危而实黄道，宜安床守稳，忌行船", "危可捕鱼，不利行船"),
        JianChuInfo("成", true, "黄道·三合天喜，成交入学大吉", "成可入学，争讼不祥"),
        JianChuInfo("收", false, "黑道·宜收成嫁娶，忌出行藏匿", "收宜生息，却忌行藏"),
        JianChuInfo("开", true, "黄道·青龙生气上吉，宜求仕开业", "开可求仕，安葬不祥"),
        JianChuInfo("闭", false, "黑道·病符闭塞，只许安床静养", "闭不治目，只许安床")
    )

    fun jianChu(monthBranchIndex: Int, dayBranchIndex: Int): JianChuInfo {
        val offset = ((dayBranchIndex - monthBranchIndex) % 12 + 12) % 12
        return JIANCHU_LIST[offset]
    }

    // 卷三 p.164《诸日起吉时歌》
    // 寅申须加子，卯酉却居寅。辰戌龙位上，巳亥午上存。子午临申地，丑未戌相寻。
    private val HUANGDAO_12_GODS = listOf(
        "青龙" to true,
        "明堂" to true,
        "天刑" to false,
        "朱雀" to false,
        "金匮" to true,
        "天德" to true,
        "白虎" to false,
        "玉堂" to true,
        "天牢" to false,
        "玄武" to false,
        "司命" to true,
        "勾陈" to false
    )

    fun huangDaoHours(dayBranchIndex: Int): List<HuangDaoHourInfo> {
        val startShichenIdx = when (((dayBranchIndex % 12) + 12) % 12) {
            2, 8 -> 0   // 寅申起子(0)
            3, 9 -> 2   // 卯酉起寅(2)
            4, 10 -> 4  // 辰戌起辰(4)
            5, 11 -> 6  // 巳亥起午(6)
            0, 6 -> 8   // 子午起申(8)
            else -> 10  // 丑未起戌(10)
        }
        return (0 until 12).map { shichenIdx ->
            val godIdx = ((shichenIdx - startShichenIdx) % 12 + 12) % 12
            val (god, good) = HUANGDAO_12_GODS[godIdx]
            HuangDaoHourInfo(
                shichenNumber = shichenIdx + 1,
                godName = god,
                isAuspicious = good
            )
        }
    }

    // 卷一 p.58-72 二十八宿值日吉凶歌
    private val MANSIONS = mapOf(
        "角木蛟" to MansionInfo("角木蛟", "东方青龙", true, "角星造作主荣昌，外进田财及女郎。"),
        "亢金龙" to MansionInfo("亢金龙", "东方青龙", false, "亢星造作长房当，十日之中主有殃。"),
        "氐土貉" to MansionInfo("氐土貉", "东方青龙", false, "氐星造作主灾凶，费尽田园仓库空。"),
        "房日兔" to MansionInfo("房日兔", "东方青龙", true, "房星造作田园进，血财牛马遍山冈。"),
        "心月狐" to MansionInfo("心月狐", "东方青龙", false, "心星造作大为凶，更遭刑讼狱囚中。"),
        "尾火虎" to MansionInfo("尾火虎", "东方青龙", true, "尾星造作主天恩，富贵荣华福禄增。"),
        "箕水豹" to MansionInfo("箕水豹", "东方青龙", true, "箕星造作主高强，岁岁年年大吉昌。"),
        "斗木獬" to MansionInfo("斗木獬", "北方玄武", true, "斗星造作主招财，文武官员位鼎台。"),
        "牛金牛" to MansionInfo("牛金牛", "北方玄武", false, "牛星造作主灾危，九横三灾不可推。"),
        "女土蝠" to MansionInfo("女土蝠", "北方玄武", false, "女星造作损婆娘，为事遭官财失散。"),
        "虚日鼠" to MansionInfo("虚日鼠", "北方玄武", false, "虚星造作生灾殃，宜守静谨防是非。"),
        "危月燕" to MansionInfo("危月燕", "北方玄武", false, "危星不可造高楼，大事慎行宜守稳。"),
        "室火猪" to MansionInfo("室火猪", "北方玄武", true, "室星修造进田牛，富贵荣华天上至。"),
        "壁水貐" to MansionInfo("壁水貐", "北方玄武", true, "壁星造作主增财，开门放水出英贤。"),
        "奎木狼" to MansionInfo("奎木狼", "西方白虎", false, "奎星造作得祯祥，惟忌埋葬开门事。"),
        "娄金狗" to MansionInfo("娄金狗", "西方白虎", true, "娄星竖柱起门庭，财旺家和事事兴。"),
        "胃土雉" to MansionInfo("胃土雉", "西方白虎", true, "胃星造作富贵多，门庭吉庆永保康。"),
        "昴日鸡" to MansionInfo("昴日鸡", "西方白虎", false, "昴星不宜婚葬事，收敛守成最相宜。"),
        "毕月乌" to MansionInfo("毕月乌", "西方白虎", true, "毕星造作主光前，合家人口得安然。"),
        "觜火猴" to MansionInfo("觜火猴", "西方白虎", false, "觜星造作多阻滞，大事暂缓莫轻举。"),
        "参水猿" to MansionInfo("参水猿", "西方白虎", true, "参星造作旺人家，文星照耀大光华。"),
        "井木犴" to MansionInfo("井木犴", "南方朱雀", true, "井星造作旺蚕田，金榜题名第一先。"),
        "鬼金羊" to MansionInfo("鬼金羊", "南方朱雀", false, "鬼星忌起造嫁娶，守静避锋最为良。"),
        "柳土獐" to MansionInfo("柳土獐", "南方朱雀", false, "柳星造作主遭官，昼夜宜谨慎安守。"),
        "星日马" to MansionInfo("星日马", "南方朱雀", false, "星宿虽利造作事，忌放水与大变动。"),
        "张月鹿" to MansionInfo("张月鹿", "南方朱雀", true, "张星开门招财帛，婚姻和合福绵绵。"),
        "翼火蛇" to MansionInfo("翼火蛇", "南方朱雀", false, "翼星不利架高堂，诸事慎行防波折。"),
        "轸水蚓" to MansionInfo("轸水蚓", "南方朱雀", true, "轸星临水富贵增，库满仓盈自昌隆。")
    )

    // 卷一 p.58 精确查表：4行(日支三合 mod 4) × 7列(周日=0 .. 周六=6)
    private val MANSION_TABLE = arrayOf(
        // 申(8)子(0)辰(4) -> mod 4 == 0
        arrayOf("虚日鼠", "毕月乌", "翼火蛇", "箕水豹", "奎木狼", "鬼金羊", "氐土貉"),
        // 巳(5)酉(9)丑(1) -> mod 4 == 1
        arrayOf("房日兔", "危月燕", "觜火猴", "轸水蚓", "斗木獬", "娄金狗", "柳土獐"),
        // 寅(2)午(6)戌(10) -> mod 4 == 2
        arrayOf("星日马", "心月狐", "室火猪", "参水猿", "角木蛟", "牛金牛", "胃土雉"),
        // 亥(11)卯(3)未(7) -> mod 4 == 3
        arrayOf("昴日鸡", "张月鹿", "尾火虎", "壁水貐", "井木犴", "亢金龙", "女土蝠")
    )

    fun mansion(dayBranchIndex: Int, dayOfWeek: DayOfWeek): MansionInfo {
        val row = ((dayBranchIndex % 4) + 4) % 4
        val col = if (dayOfWeek == DayOfWeek.SUNDAY) 0 else dayOfWeek.value // Sun=0, Mon=1..Sat=6
        val name = MANSION_TABLE[row][col]
        return MANSIONS.getValue(name)
    }

    // 卷二 p.88-89 吉日神煞
    private val TIAN_DE = arrayOf("丁", "申", "壬", "辛", "亥", "甲", "癸", "寅", "丙", "乙", "己", "庚")
    private val YUE_DE = arrayOf("丙", "甲", "壬", "庚", "丙", "甲", "壬", "庚", "丙", "甲", "壬", "庚")
    private val TIAN_XI = arrayOf("戌", "亥", "子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉")
    private val TIAN_FU = arrayOf("辰", "巳", "午", "未", "申", "酉", "戌", "亥", "子", "丑", "寅", "卯")
    private val YUE_CAI = arrayOf("午", "巳", "巳", "未", "酉", "亥", "午", "巳", "巳", "未", "酉", "亥")

    // 卷二 p.101 杨公忌日（十三日）
    private val YANG_GONG_DAYS = setOf(
        1 to 13, 2 to 11, 3 to 9, 4 to 7, 5 to 5, 6 to 1,
        7 to 1, 7 to 29, 8 to 27, 9 to 25, 10 to 23, 11 to 21, 12 to 19
    )

    // 卷二 p.101 探病忌日
    private val TAN_BING_TABOO = setOf("壬寅", "壬午", "庚午", "甲寅", "乙卯", "己卯")

    // 卷二 p.93 赤口日（逐月起始日：正月初三、二月初二、三月初一、四月初六、五月初五、六月初四，每6日一循环）
    private fun isChiKouTabooDay(lunarMonth: Int, lunarDay: Int): Boolean {
        val startDay = when ((lunarMonth - 1) % 6) {
            0 -> 3 // 正月、七月：初三、初九、十五、廿一、廿七
            1 -> 2 // 二月、八月：初二、初八、十四、二十、廿六
            2 -> 1 // 三月、九月：初一、初七、十三、十九、廿五
            3 -> 6 // 四月、十月：初六、十二、十八、廿四、三十
            4 -> 5 // 五月、冬月：初五、十一、十七、廿三、廿九
            else -> 4 // 六月、腊月：初四、初十、十六、廿二、廿八
        }
        return lunarDay >= startDay && (lunarDay - startDay) % 6 == 0
    }

    fun evaluate(snapshot: CalendarSnapshot): YuXiaJiDailyInfo {
        val gz = snapshot.dayGanZhi
        val m = snapshot.lunarDate.month.coerceIn(1, 12)
        val d = snapshot.lunarDate.day.coerceIn(1, 30)
        val mIdx = m - 1

        val auspicious = mutableListOf<String>()
        if (gz.stem == TIAN_DE[mIdx] || gz.branch == TIAN_DE[mIdx]) auspicious.add("天德日（百事吉）")
        if (gz.stem == YUE_DE[mIdx]) auspicious.add("月德日（百事吉）")
        if (gz.branch == TIAN_XI[mIdx]) auspicious.add("天喜日（喜庆和合）")
        if (gz.branch == TIAN_FU[mIdx]) auspicious.add("天富日（百事吉）")
        if (gz.branch == YUE_CAI[mIdx]) auspicious.add("月财日（宜开市理财）")
        val isTianShe = (m in 1..3 && gz.text == "戊寅") ||
            (m in 4..6 && gz.text == "甲午") ||
            (m in 7..9 && gz.text == "戊申") ||
            (m in 10..12 && gz.text == "甲子")
        if (isTianShe) auspicious.add("天赦日（百事大吉、宜祈福化厄）")

        val warnings = mutableListOf<String>()
        if ((m to d) in YANG_GONG_DAYS) {
            warnings.add("杨公忌日（百事忌，举动须防多损失，宜静守）")
        }
        if (d == 5 || d == 14 || d == 23) {
            warnings.add("月忌日（初五/十四/廿三五黄入中宫，大事宜缓）")
        }
        if (isChiKouTabooDay(m, d)) {
            warnings.add("玉匣赤口日（忌争执交易、防口舌是非）")
        }
        if (gz.text in TAN_BING_TABOO) {
            warnings.add("探病忌日（${gz.text}日，原书提示忌探病问疾）")
        }

        val jc = jianChu(snapshot.monthBranchIndex, gz.branchIndex)
        val dirs = godDirections(gz.stemIndex)
        val man = mansion(gz.branchIndex, snapshot.effectiveDate.dayOfWeek)

        return YuXiaJiDailyInfo(
            dayGanZhi = gz,
            directions = dirs,
            jianChu = jc,
            mansion = man,
            pengZuGan = PENGZU_STEMS[gz.stemIndex],
            pengZuZhi = PENGZU_BRANCHES[gz.branchIndex],
            auspiciousTags = auspicious,
            tabooWarnings = warnings,
            huangDaoHours = huangDaoHours(gz.branchIndex)
        )
    }

    // 卷四 p.206-211 十二时辰杂占法原文速查（索引 0=子时 .. 11=亥时）
    private val OMEN_TABLES: Map<OmenCategory, List<String>> = mapOf(
        OmenCategory.EYE_TWITCH to listOf(
            "左有贵人，右有酒食",
            "左有忧疑，右有人悲",
            "左远人来，右喜庆至",
            "左贵人来，右平和吉",
            "左客人来，右损害事",
            "左主酒食，右主凶事",
            "左主饮食，右主凶事",
            "左主吉昌，右有小喜",
            "左有财利，右有女思",
            "左有客至，右主亲来",
            "左有酒食，右主聚财",
            "左主有客，右主官事"
        ),
        OmenCategory.EAR_HEAT to listOf(
            "主有僧道来相议事",
            "主有喜事临身，大吉",
            "主有酒食相会，大吉",
            "主有远人来相见，吉",
            "主有财喜人通达，吉",
            "主失财物之事，不利",
            "主有喜气事来，大吉",
            "主有客至相求之事",
            "主有酒食宴乐事，吉",
            "主有女子至婚姻事",
            "主有争讼口舌之事",
            "主有口舌词讼之事"
        ),
        OmenCategory.EAR_RING to listOf(
            "左主女思，右主失财",
            "左主口舌，右主争讼",
            "左主失财，右主心急",
            "左主坎坷，右主客至",
            "左主远行，右主客至",
            "左主凶事，右主大吉",
            "左主远信，右主亲来",
            "左主饮食，右主客至",
            "左主行人，右主大吉",
            "左主失财，右主大吉",
            "左主酒食，右主客至",
            "左主大吉，右主酒食"
        ),
        OmenCategory.SNEEZE to listOf(
            "主逢吉人，酒食相会",
            "女人思念，客人求事",
            "主女人相遇，有酒食",
            "主财喜，有客来同事",
            "主人有酒食，大吉利",
            "主有吉人来求财喜",
            "主有客旅，酒食宴饮",
            "主酒食相会合之事",
            "夜梦惊恐，酒食不利",
            "主妇人来求请问事",
            "主妇人思会，和合事",
            "主有虚惊，反得吉利"
        ),
        OmenCategory.HEART_STARTLE to listOf(
            "主有女子思，喜事至",
            "主有恶事临门，慎防",
            "主有客来饮食，大吉",
            "主有酒食及外人来",
            "主成名喜事，大吉利",
            "主妇人思，多喜事至",
            "主有酒食自来，大吉",
            "主有妇人思念，大吉",
            "主有大喜之事至，吉",
            "主有喜信至，大吉庆",
            "主有贵人即至，大吉",
            "主有小人烦扰，慎守"
        ),
        OmenCategory.MAGPIE to listOf(
            "主有远亲人至，大吉",
            "主有大喜之事，大吉",
            "主有词讼之事，小吉",
            "主有酒食财喜，大吉",
            "主有远行人至家，吉",
            "主有喜事降临，大吉",
            "主有小疾，静养安吉",
            "主有财物遗落，留心",
            "主有喜庆事，大吉昌",
            "主有坎坷不宁之事",
            "主有财帛亨通，大吉",
            "主有口舌争斗之事"
        ),
        OmenCategory.FACE_HEAT to listOf(
            "主喜庆吉，又主得财",
            "主有烦恼忧愁之事",
            "主有客来聚会，大吉",
            "主有酒食及外人至",
            "主有远客喜相逢，吉",
            "主有急事人来相见",
            "主亲友来相见同坐",
            "主有词讼口舌是非",
            "主有高人贵客相见",
            "主有贵人来会相见",
            "主有酒食不叫自来",
            "主官非词讼不宁事"
        )
    )

    fun lookupOmen(category: OmenCategory, shichenNumber: Int): String {
        val list = OMEN_TABLES.getValue(category)
        return list[(shichenNumber - 1).coerceIn(0, 11)]
    }

    fun allOmensForCategory(category: OmenCategory): List<Pair<ShichenInfo, String>> {
        val list = OMEN_TABLES.getValue(category)
        return LunarCalendar.ALL_SHICHEN.mapIndexed { idx, sc -> sc to list[idx] }
    }
}
