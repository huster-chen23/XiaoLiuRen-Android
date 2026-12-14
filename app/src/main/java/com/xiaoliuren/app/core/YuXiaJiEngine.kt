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
    val pengZuLine: String,   // 卷二《彭祖百忌日》建除句
    val plainMeaning: String, // 通俗白话解释
    val pengZuPlain: String   // 建除百忌白话
)

data class MansionInfo(
    val name: String,         // 如 角木蛟
    val palaceGroup: String,  // 东方青龙 / 北方玄武 / 西方白虎 / 南方朱雀
    val isAuspicious: Boolean,
    val poemCouple: String,   // 卷一《二十八宿值日吉凶歌》前两句
    val plainMeaning: String  // 通俗白话解释
)

data class HuangDaoHourInfo(
    val shichenNumber: Int,
    val godName: String,      // 青龙/明堂/天刑/.../勾陈
    val isAuspicious: Boolean // 青龙、明堂、金匮、天德、玉堂、司命=吉时
)

data class JinFuNineStarInfo(
    val name: String,         // 煞贡/直星/人专/妖星/惑星/禾刀/卜木/角己/立早
    val isAuspicious: Boolean,
    val summary: String       // 卷一 p.76-78《金符经·九星值日吉凶》
)

data class YuXiaJiDailyInfo(
    val dayGanZhi: GanZhi,
    val directions: GodDirections,
    val jianChu: JianChuInfo,
    val mansion: MansionInfo,
    val jinFuStar: JinFuNineStarInfo,
    val pengZuGan: String,
    val pengZuZhi: String,
    val pengZuPlainFull: String,
    val clashText: String,         // 如 冲龙(辰) · 煞北
    val dayNobleText: String,      // 卷三《起日贵人歌》
    val nightNobleText: String,    // 卷三《起夜贵人歌》
    val joyGodMood: String,        // 卷三《喜神喜怒歌》
    val renShenLocation: String,   // 卷二 p.99《人神所在日》
    val taiBaiDirection: String,   // 卷三 p.164《太白日游之方》
    val heShenDirection: String,   // 卷二 p.108《鹤神日游方》
    val festivalOrZhai: List<String>, // 卷一《三元五腊诸佛神圣圣诞》&《准提十斋日》
    val auspiciousTags: List<String>,
    val tabooWarnings: List<String>,
    val huangDaoHours: List<HuangDaoHourInfo>
) {
    val pengZuFull: String
        get() = "$pengZuGan；$pengZuZhi"

    fun huangDaoForShichen(shichenNumber: Int): HuangDaoHourInfo =
        huangDaoHours[(shichenNumber - 1).coerceIn(0, 11)]
}

data class OmenEntry(
    val original: String,
    val plainNote: String
)

enum class OmenCategory(val title: String, val subtitle: String) {
    EYE_TWITCH("眼跳法", "分左眼 / 右眼（卷四）"),
    EAR_HEAT("耳热法", "耳朵发烫发热（卷四）"),
    EAR_RING("耳鸣法", "分左耳 / 右耳（卷四）"),
    SNEEZE("嚏喷法", "无故打喷嚏（卷四）"),
    HEART_STARTLE("心惊法", "忽然心惊肉跳（卷四）"),
    MAGPIE("鹊噪法", "喜鹊鸣叫报兆（卷四）"),
    FACE_HEAT("面热法", "面部无故发热（卷四）"),
    FLESH_TWITCH("肉颤法", "肌肉忽然跳动（卷四）"),
    CLOTH_SNAG("衣留法", "衣服无故勾挂（卷四）"),
    DOG_HOWL("犬嚎法", "犬鸣夜吠报兆（卷四）"),
    POT_RING("釜鸣法", "锅碗灶具作响（卷四）"),
    FIRE_FLARE("火逸法", "灯火炉灶突跳（卷四）")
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

    // 卷二 p.100 彭祖百忌白话对照（十天干）
    private val PENGZU_STEMS_PLAIN = arrayOf(
        "大额开支或动用存款需慎重，防钱财损耗",
        "不宜种花栽树或仓促开启新副业",
        "注意用火用电安全，别在厨房或电器上大动干戈",
        "尽量别理发、剃头或折腾头部造型",
        "不宜签土地/房产类大单或轻率接盘",
        "别轻易毁约、撕协议或打破原有约定",
        "不宜大改流程或过度折腾复杂手工",
        "饮食宜清淡，少做发酵腌制或尝试生冷杂食",
        "慎做大额资金放流或涉水冒险活动",
        "尽量别打官司、投诉硬刚或争论是非（容易占下风）"
    )

    // 卷二 p.100 彭祖百忌白话对照（十二地支）
    private val PENGZU_BRANCHES_PLAIN = arrayOf(
        "别反复占卜纠结，越问越心乱",
        "不宜隆重打扮办大礼或仓促远行",
        "心存敬畏即可，不宜大操大办祭祀",
        "别折腾水电管路或挖坑动土",
        "控制低落情绪，别因琐事流泪伤神",
        "长途出差或带贵重财物远行要格外留神",
        "别做房屋修缮或大改居住格局",
        "别乱吃保健品或盲目换药（遵医嘱即可）",
        "不宜挪动床铺或大幅改动卧室布置",
        "少动杀生念头，心态温和更顺心",
        "逗宠物或外出会客保持分寸，防突发惊扰",
        "不宜办婚嫁、领证或做感情上的草率决定"
    )

    // 卷二 p.100 & 卷三 p.156,176 十二建除（建满平收黑，除危定执黄，成开皆可用，闭破不相当）
    private val JIANCHU_LIST = listOf(
        JianChuInfo(
            "建", false, "黑道·建宜出行，不可开仓动土", "建可出行，不可开仓",
            "「建日」是一月起始之气，适合外出跑动、拜访起步，但不宜大额动用积蓄或大兴土木。",
            "适合出门办事，忌大额花钱"
        ),
        JianChuInfo(
            "除", true, "黄道·除旧布新、疗病服药大良", "除可服药，针灸亦良",
            "「除日」属黄道吉日，主打扫除障碍、辞旧迎新，特别适合断舍离、体检就医、清理旧账。",
            "利看病调理与清理旧事"
        ),
        JianChuInfo(
            "满", false, "黑道·满宜修仓肆市，忌服药", "满可肆市，服药遭殃",
            "「满日」象征圆满丰盈，适合采购备货、聚餐、收尾总结，但注意饮食节制、别乱吃药。",
            "适合逛街采购与庆祝，慎乱服药"
        ),
        JianChuInfo(
            "平", false, "黑道·诸事平常，宜修补涂泥", "平可涂泥，安机吉昌",
            "「平日」气场平稳普通，不适合冒险博弈，最适合修修补补、维护设备和推进日常工作。",
            "宜做常规维护与平稳推进"
        ),
        JianChuInfo(
            "定", true, "黄道·安定成局，宜冠带入学", "定可进畜，入学名扬",
            "「定日」属黄道吉日，寓意尘埃落定，非常适合签协议、做决定、报班学习、定下长期计划。",
            "利定计划、学习与确认承诺"
        ),
        JianChuInfo(
            "执", true, "黄道·宜执掌捕捉、核查收尾", "执可捕捉，贼盗难藏",
            "「执日」属黄道吉日，利于执行落地、盯进度、查账核对和维权追责，但忌随意改变大局。",
            "利执行把关与查漏补缺"
        ),
        JianChuInfo(
            "破", false, "黑道·岁破大耗，诸事慎行只宜治病", "破宜治病，必主安康",
            "「破日」冲克较重、易有破耗，重大签约、合作、大额消费尽量避开；适合拆旧、看病或止损。",
            "只宜治病除弊，其余大事缓一缓"
        ),
        JianChuInfo(
            "危", true, "黄道·虽名危而实黄道，宜安床守稳，忌行船", "危可捕鱼，不利行船",
            "「危日」名字虽带危，但在《玉匣记》中实为黄道吉日，核心是居安思危：稳扎稳打有收获，忌冒险涉水登高。",
            "宜稳健求成，慎高风险出行"
        ),
        JianChuInfo(
            "成", true, "黄道·三合天喜，成交入学大吉", "成可入学，争讼不祥",
            "「成日」属黄道上吉，万物成就之象，非常利于签约成交、开业面试、汇报立项，唯忌与人打官司争执。",
            "利成交学习，忌打官司扯皮"
        ),
        JianChuInfo(
            "收", false, "黑道·宜收成嫁娶，忌出行藏匿", "收宜生息，却忌行藏",
            "「收日」重在收获归拢，适合催款收账、汇总成果、复盘归档，不太适合贸然远行或开新大坑。",
            "宜收账复盘，忌贸然折腾远行"
        ),
        JianChuInfo(
            "开", true, "黄道·青龙生气上吉，宜求仕开业", "开可求仕，安葬不祥",
            "「开日」属黄道大吉，开门见喜、生机勃发，极利求职面试、开业启动、主动拓展新人脉与新项目。",
            "利求职开业与主动破局"
        ),
        JianChuInfo(
            "闭", false, "黑道·病符闭塞，只许安床静养", "闭不治目，只许安床",
            "「闭日」象征万物闭藏收口，今天气场偏闷，不适合开拓大事或做眼部/面部微调，最适合安心休养、整理私事。",
            "注意护眼少熬夜，宜安静休养"
        )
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

    // 卷一 p.58-72 二十八宿值日吉凶歌（保留原句 + 现代白话解读）
    private val MANSIONS = mapOf(
        "角木蛟" to MansionInfo("角木蛟", "东方青龙", true, "角星造作主荣昌，外进田财及女郎。", "今日星宿大吉，利求职升迁、谈合作与开启正事，容易迎来外部好消息。"),
        "亢金龙" to MansionInfo("亢金龙", "东方青龙", false, "亢星造作长房当，十日之中主有殃。", "今日星宿偏凶，不宜冒进签大单或起争执，稳守手头事务最保险。"),
        "氐土貉" to MansionInfo("氐土貉", "东方青龙", false, "氐星造作主灾凶，费尽田园仓库空。", "今日星宿易耗财折腾，慎做高风险投资或大额冲动消费，守财为上。"),
        "房日兔" to MansionInfo("房日兔", "东方青龙", true, "房星造作田园进，血财牛马遍山冈。", "今日星宿吉利，利资产规划、居家布置、商务洽谈与稳步进财。"),
        "心月狐" to MansionInfo("心月狐", "东方青龙", false, "心星造作大为凶，更遭刑讼狱囚中。", "今日星宿易惹是非口舌，凡事留书面证据、远离拉帮结派与争吵。"),
        "尾火虎" to MansionInfo("尾火虎", "东方青龙", true, "尾星造作主天恩，富贵荣华福禄增。", "今日值日星宿偏吉，有贵人助力之象，利推进重要合作、聚财与人际和合。"),
        "箕水豹" to MansionInfo("箕水豹", "东方青龙", true, "箕星造作主高强，岁岁年年大吉昌。", "今日星宿吉庆，利推进长期目标、团队协作与财务规划，顺风顺水。"),
        "斗木獬" to MansionInfo("斗木獬", "北方玄武", true, "斗星造作主招财，文武官员位鼎台。", "今日星宿旺事业财运，利汇报晋升、开拓业务与处理重要文书。"),
        "牛金牛" to MansionInfo("牛金牛", "北方玄武", false, "牛星造作主灾危，九横三灾不可推。", "今日星宿多阻滞，大事宜延后，专注把常规小事做好即可。"),
        "女土蝠" to MansionInfo("女土蝠", "北方玄武", false, "女星造作损婆娘，为事遭官财失散。", "今日星宿防沟通误会与财物疏漏，重要款项与合同务必二次核对。"),
        "虚日鼠" to MansionInfo("虚日鼠", "北方玄武", false, "虚星造作生灾殃，宜守静谨防是非。", "今日星宿偏虚耗，不宜强求大结果，适合静心复盘与早睡休养。"),
        "危月燕" to MansionInfo("危月燕", "北方玄武", false, "危星不可造高楼，大事慎行宜守稳。", "今日星宿提醒防高处与激进风险，做事留足安全边际，切忌盲目乐观。"),
        "室火猪" to MansionInfo("室火猪", "北方玄武", true, "室星修造进田牛，富贵荣华天上至。", "今日星宿吉祥，利安顿居家、团队收口、稳健理财与家人相聚。"),
        "壁水貐" to MansionInfo("壁水貐", "北方玄武", true, "壁星造作主增财，开门放水出英贤。", "今日星宿利文书考试、创意输出与开拓新渠道，易得正向回馈。"),
        "奎木狼" to MansionInfo("奎木狼", "西方白虎", false, "奎星造作得祯祥，惟忌埋葬开门事。", "今日星宿偏利读书学习与内部整理，对外大动作或激进变动宜谨慎。"),
        "娄金狗" to MansionInfo("娄金狗", "西方白虎", true, "娄星竖柱起门庭，财旺家和事事兴。", "今日星宿聚人气、旺人和，极利社交聚会、拉近关系与合作签约。"),
        "胃土雉" to MansionInfo("胃土雉", "西方白虎", true, "胃星造作富贵多，门庭吉庆永保康。", "今日星宿象征仓廪丰足，利理财储蓄、商业对接与稳固基础。"),
        "昴日鸡" to MansionInfo("昴日鸡", "西方白虎", false, "昴星不宜婚葬事，收敛守成最相宜。", "今日星宿主收敛闭门，少掺和八卦与大变动，安稳做自己的事最好。"),
        "毕月乌" to MansionInfo("毕月乌", "西方白虎", true, "毕星造作主光前，合家人口得安然。", "今日星宿平顺安康，利家庭事务、落实计划与稳妥推进目标。"),
        "觜火猴" to MansionInfo("觜火猴", "西方白虎", false, "觜星造作多阻滞，大事暂缓莫轻举。", "今日星宿易有口舌小波折，说话留三分余地，重大决策改日更佳。"),
        "参水猿" to MansionInfo("参水猿", "西方白虎", true, "参星造作旺人家，文星照耀大光华。", "今日星宿旺文昌才华，特别利写方案、演讲、考试与专业突破。"),
        "井木犴" to MansionInfo("井木犴", "南方朱雀", true, "井星造作旺蚕田，金榜题名第一先。", "今日星宿大吉，利学习进阶、竞赛考核、有条理地推进复杂项目。"),
        "鬼金羊" to MansionInfo("鬼金羊", "南方朱雀", false, "鬼星忌起造嫁娶，守静避锋最为良。", "今日星宿易生焦虑与暗阻，保持低调守静、注意休息即可平稳度过。"),
        "柳土獐" to MansionInfo("柳土獐", "南方朱雀", false, "柳星造作主遭官，昼夜宜谨慎安守。", "今日星宿防职场摩擦与情绪化对抗，遇事冷静冷处理。"),
        "星日马" to MansionInfo("星日马", "南方朱雀", false, "星宿虽利造作事，忌放水与大变动。", "今日星宿节奏偏急，适合专注推进既定任务，忌一时兴起大改计划。"),
        "张月鹿" to MansionInfo("张月鹿", "南方朱雀", true, "张星开门招财帛，婚姻和合福绵绵。", "今日星宿开张大吉，利拜访客户、谈判促成、社交联谊与求财。"),
        "翼火蛇" to MansionInfo("翼火蛇", "南方朱雀", false, "翼星不利架高堂，诸事慎行防波折。", "今日星宿易遇小插曲，重要行程预留提前量，不贪高求快。"),
        "轸水蚓" to MansionInfo("轸水蚓", "南方朱雀", true, "轸星临水富贵增，库满仓盈自昌隆。", "今日星宿吉昌顺遂，利出行、收尾、签约与收获阶段性成果。")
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

    fun mansionByName(name: String): MansionInfo = MANSIONS[name] ?: MANSIONS.values.first()

    fun allMansionsInBookOrder(): List<MansionInfo> =
        YuXiaJiAssetRepository.allMansionNamesInBookOrder().map { mansionByName(it) }

    fun pengZuForStemAndBranch(stemIndex: Int, branchIndex: Int): Pair<String, String> =
        "${PENGZU_STEMS[stemIndex]}；${PENGZU_BRANCHES[branchIndex]}" to
            "${PENGZU_STEMS_PLAIN[stemIndex]}；${PENGZU_BRANCHES_PLAIN[branchIndex]}。"

    fun clashInfoPublic(branchIndex: Int): String = clashInfo(branchIndex)
    fun dayNoblePublic(stemIndex: Int): String = dayNoble(stemIndex)
    fun nightNoblePublic(stemIndex: Int): String = nightNoble(stemIndex)
    fun joyGodMoodPublic(stemIndex: Int): String = joyGodMood(stemIndex)
    fun heShenDirectionPublic(ganZhiIdx: Int): String = heShenDirection(ganZhiIdx)
    fun isShiEDaBai(gz: String): Boolean = gz in SHI_E_DA_BAI
    fun isTianEn(gz: String): Boolean = gz in TIAN_EN
    fun isTanBingTaboo(gz: String): Boolean = gz in TAN_BING_TABOO

    fun mansion(dayBranchIndex: Int, dayOfWeek: DayOfWeek): MansionInfo {
        val row = ((dayBranchIndex % 4) + 4) % 4
        val col = if (dayOfWeek == DayOfWeek.SUNDAY) 0 else dayOfWeek.value // Sun=0, Mon=1..Sat=6
        val name = MANSION_TABLE[row][col]
        return MANSIONS.getValue(name)
    }

    // 卷二 p.88-89 吉日神煞
    private val TIAN_DE = arrayOf("丁", "申", "壬", "辛", "亥", "甲", "癸", "寅", "丙", "乙", "己", "庚")
    private val TIAN_DE_HE = arrayOf("壬", "巳", "丁", "丙", "寅", "己", "戊", "亥", "辛", "庚", "甲", "乙")
    private val YUE_DE = arrayOf("丙", "甲", "壬", "庚", "丙", "甲", "壬", "庚", "丙", "甲", "壬", "庚")
    private val YUE_DE_HE = arrayOf("辛", "己", "丁", "乙", "辛", "己", "丁", "乙", "辛", "己", "丁", "乙")
    private val TIAN_XI = arrayOf("戌", "亥", "子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉")
    private val TIAN_FU = arrayOf("辰", "巳", "午", "未", "申", "酉", "戌", "亥", "子", "丑", "寅", "卯")
    private val YUE_CAI = arrayOf("午", "巳", "巳", "未", "酉", "亥", "午", "巳", "巳", "未", "酉", "亥")

    // 卷二 p.94 十恶大败日
    private val SHI_E_DA_BAI = setOf("甲辰", "乙巳", "庚辰", "辛巳", "丙申", "戊戌", "丁亥", "己丑", "壬申", "癸亥")

    private val ZODIAC_BY_BRANCH = arrayOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")

    // 卷三 地支六冲与三煞方位
    private fun clashInfo(branchIndex: Int): String {
        val clashIdx = (branchIndex + 6) % 12
        val shaDir = when (branchIndex % 4) {
            0 -> "南" // 申子辰煞南
            1 -> "东" // 巳酉丑煞东
            2 -> "北" // 寅午戌煞北
            else -> "西" // 亥卯未煞西
        }
        return "冲${ZODIAC_BY_BRANCH[clashIdx]}(${LunarCalendar.BRANCHES[clashIdx]}) · 煞$shaDir"
    }

    // 卷三 p.166《起日贵人歌》《起夜贵人歌》
    private fun dayNoble(stemIndex: Int): String = when (stemIndex) {
        0, 4, 6 -> "西南(未) / 东北(丑)" // 甲羊戊庚牛
        1 -> "西南(申)"
        5 -> "正北(子)"
        2 -> "正西(酉)"
        3 -> "西北(亥)"
        8 -> "正东(卯)"
        9 -> "东南(巳)"
        else -> "东北(寅)" // 六辛逢虎
    }

    private fun nightNoble(stemIndex: Int): String = when (stemIndex) {
        0, 4, 6 -> "东北(丑) / 西南(未)"
        1 -> "正北(子)"
        5 -> "西南(申)"
        2 -> "西北(亥)"
        3 -> "正西(酉)"
        8 -> "东南(巳)"
        9 -> "正东(卯)"
        else -> "正南(午)" // 六辛逢午马
    }

    // 卷三 p.157《喜神喜怒歌》
    private fun joyGodMood(stemIndex: Int): String = when (stemIndex) {
        0, 5 -> "端坐（平和庄重，宜正经办事）"
        1, 6 -> "安睡（偏静，宜缓不宜催）"
        2, 7 -> "怒色皱眉（防急躁，温和沟通更吉）"
        3, 8 -> "微醺酣畅（轻松随和，利欢聚社交）"
        else -> "喜笑盈盈（喜气最旺，极利谈喜事）"
    }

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

    // 卷二 p.99《人神所在日》（初一至三十每日人体经气所聚部位，传统提示避针灸磕碰）
    private val REN_SHEN_30 = arrayOf(
        "足大趾", "外踝", "股内", "腰", "口", "手", "内踝", "腕", "尻", "腰背",
        "鼻柱", "发际", "牙齿", "胃脘", "遍身", "胸", "气冲", "股内", "足", "内踝",
        "足小趾", "外踝", "肝及足", "手阳明", "足阳明", "胸", "膝", "阴", "膝胫", "足"
    )

    // 卷三 p.164《太白日游之方》（初一至三十）
    private val TAIBAI_10 = arrayOf(
        "正东", "东南", "正南", "西南", "正西", "西北", "正北", "东北", "中央", "在天(百无禁忌)"
    )

    // 卷二 p.108《鹤神日游方》（按六十甲子周期推算）
    private fun heShenDirection(ganZhiIdx: Int): String = when (ganZhiIdx) {
        in 40..55 -> "在天上（百无禁忌，大吉）" // 甲辰至己未16日在天
        in 56..59, in 0..1 -> "东北方(艮)"
        in 2..6 -> "正东方(震)"
        in 7..12 -> "东南方(巽)"
        in 13..17 -> "正南方(离)"
        in 18..23 -> "西南方(坤)"
        in 24..28 -> "正西方(兑)"
        in 29..34 -> "西北方(乾)"
        else -> "正北方(坎)"
    }

    // 卷一 p.50《准提十斋日》
    private val TEN_ZHAI_DAYS = setOf(1, 8, 14, 15, 18, 23, 24, 28, 29, 30)

    // 卷一 p.23-38《三元五腊诸佛神圣圣诞日期》代表节俗
    private val TRADITIONAL_FEASTS = mapOf(
        (1 to 1) to "元旦 · 弥勒佛圣诞 · 天腊之辰",
        (1 to 5) to "迎五路财神日",
        (1 to 9) to "玉皇上帝圣诞",
        (1 to 15) to "上元节 · 天官赐福圣诞",
        (2 to 2) to "福德正神土地圣诞（龙抬头）",
        (2 to 15) to "太上老君圣诞",
        (2 to 19) to "观世音菩萨圣诞",
        (3 to 3) to "玄天上帝圣诞（上巳节）",
        (3 to 15) to "玄坛赵元帅（财神）圣诞",
        (3 to 23) to "天后妈祖圣诞",
        (4 to 8) to "释迦牟尼佛圣诞（浴佛节）",
        (4 to 14) to "吕纯阳祖师圣诞",
        (5 to 5) to "端午地腊 · 温元帅圣诞",
        (6 to 19) to "观世音菩萨成道日",
        (6 to 24) to "关圣帝君圣诞",
        (7 to 7) to "道德腊 · 七夕魁星诞",
        (7 to 15) to "中元节 · 地官赦罪圣诞",
        (7 to 30) to "地藏王菩萨圣诞",
        (8 to 15) to "中秋 · 太阴朝元之辰",
        (9 to 9) to "重阳节 · 斗姆元君圣诞",
        (9 to 19) to "观世音菩萨出家日",
        (10 to 1) to "民岁腊 · 寒衣节",
        (10 to 15) to "下元节 · 水官解厄圣诞",
        (11 to 17) to "阿弥陀佛圣诞",
        (12 to 8) to "腊八 · 王侯腊 · 佛成道日",
        (12 to 23) to "祭灶日 · 司命灶君朝天"
    )

    // 卷二 p.89-92 更多吉凶神煞
    private val TIAN_CHENG = arrayOf("未", "酉", "亥", "丑", "卯", "巳", "未", "酉", "亥", "丑", "卯", "巳")
    private val DI_CAI = arrayOf("巳", "未", "酉", "亥", "丑", "卯", "巳", "未", "酉", "亥", "丑", "卯")
    private val TIAN_EN = setOf("甲子", "乙丑", "丙寅", "丁卯", "戊辰", "己卯", "庚辰", "辛巳", "壬午", "癸未", "己酉", "庚戌", "辛亥", "壬子", "癸丑")
    private val YUE_EN = arrayOf("丙", "丁", "庚", "己", "戊", "辛", "壬", "癸", "庚", "乙", "甲", "辛")
    private val WANG_WANG_DAYS = arrayOf(7, 14, 21, 8, 16, 24, 9, 18, 27, 10, 20, 30)
    private val FOUR_UNLUCKY_DAYS = setOf(4, 7, 16, 19, 28)

    // 卷一 p.76-78《金符经·起九星歌诀 & 九星值日吉凶》
    private val JINFU_NINE_STARS = listOf(
        JinFuNineStarInfo("妖星", false, "金符九星偏凶：忌贸然开工或草率决策，守静稳妥为上"),
        JinFuNineStarInfo("惑星", false, "金符九星偏滞：易生疑惑拖延，重要协议多核对细节"),
        JinFuNineStarInfo("禾刀", false, "金符九星防损：慎防大额冲动开销与急躁争执"),
        JinFuNineStarInfo("煞贡", true, "金符第一大吉星：煞贡一星为大吉，百事顺遂、利推进要务"),
        JinFuNineStarInfo("直星", true, "金符吉星：直星行事可人心，利洽谈、汇报与日常落地"),
        JinFuNineStarInfo("卜木", false, "金符凶星：卜木角己为凶恶，重大动土或大变动宜改日"),
        JinFuNineStarInfo("角己", false, "金符凶星：诸事保守低调，远离口舌与高风险博弈"),
        JinFuNineStarInfo("人专", true, "金符吉星：人专诸事并清宁，利居家安顿、学习和合"),
        JinFuNineStarInfo("立早", false, "金符偏慎：宜早做预案、防临时变故，不打无准备之仗")
    )

    fun jinFuNineStar(lunarMonth: Int, dayGanZhiIndex: Int): JinFuNineStarInfo {
        val monthOffset = when (lunarMonth) {
            1, 4, 7, 10 -> 0 // 四孟甲子起妖星(0)
            2, 5, 8, 11 -> 1 // 四仲甲子起惑星(1)
            else -> 2        // 四季甲子起禾刀(2)
        }
        return JINFU_NINE_STARS[(dayGanZhiIndex + monthOffset) % 9]
    }

    // 卷二 p.91-93 更多精确神煞
    private val TIAN_ZEI = arrayOf("辰", "酉", "寅", "未", "子", "巳", "戌", "卯", "申", "丑", "午", "亥")

    private fun isXiaoHongSha(m: Int, branch: String): Boolean = when {
        m in listOf(1, 4, 7, 10) -> branch == "巳"
        m in listOf(2, 5, 8, 11) -> branch == "酉"
        else -> branch == "丑"
    }

    private fun isHuangSha(m: Int, branch: String): Boolean = when {
        m in listOf(1, 4, 7, 10) -> branch == "午"
        m in listOf(2, 5, 8, 11) -> branch == "寅"
        else -> branch == "子"
    }

    private fun isSiZhengFei(m: Int, gzText: String): Boolean = when (m) {
        in 1..3 -> gzText in setOf("庚申", "辛酉")
        in 4..6 -> gzText in setOf("壬子", "癸亥")
        in 7..9 -> gzText in setOf("甲寅", "乙卯")
        else -> gzText in setOf("丙午", "丁巳")
    }

    private fun isXiaoKongWang(m: Int, d: Int): Boolean {
        val start = when ((m - 1) % 6) {
            0 -> 2; 1 -> 1; 2 -> 8; 3 -> 7; 4 -> 6; else -> 5
        }
        return d >= start && (d - start) % 8 == 0
    }

    private fun siLiSiJueLabel(solarDate: java.time.LocalDate): String? {
        val tomorrow = solarDate.plusDays(1)
        val md = java.time.MonthDay.from(tomorrow)
        val siJue = setOf(
            java.time.MonthDay.of(2, 4), java.time.MonthDay.of(5, 5),
            java.time.MonthDay.of(8, 7), java.time.MonthDay.of(11, 7)
        )
        val siLi = setOf(
            java.time.MonthDay.of(3, 20), java.time.MonthDay.of(6, 21),
            java.time.MonthDay.of(9, 23), java.time.MonthDay.of(12, 21)
        )
        return when (md) {
            in siJue -> "四绝日（立春/立夏/立秋/立冬前一日，卷二提示忌出行/迁居/嫁娶）"
            in siLi -> "四离日（两分两至前一日，卷二提示节气交接气场变动，大事宜缓）"
            else -> null
        }
    }

    private fun isMuCang(m: Int, branch: String): Boolean = when (m) {
        in 1..3 -> branch in setOf("亥", "子")
        in 4..6 -> branch in setOf("寅", "卯")
        in 7..9 -> branch in setOf("辰", "戌", "丑", "未")
        else -> branch in setOf("申", "酉")
    }

    private fun isDaHongSha(m: Int, branch: String): Boolean = when {
        m in listOf(1, 4, 7, 10) -> branch in setOf("戌", "子")
        m in listOf(2, 5, 8, 11) -> branch in setOf("辰", "巳")
        else -> branch in setOf("午", "未")
    }

    private fun isDaKongWang(m: Int, d: Int): Boolean {
        val start = when (m % 6) {
            1 -> 6; 2 -> 5; 3 -> 4; 4 -> 3; 5 -> 2; else -> 1
        }
        return d >= start && (d - start) % 8 == 0
    }

    fun evaluate(snapshot: CalendarSnapshot): YuXiaJiDailyInfo {
        val gz = snapshot.dayGanZhi
        val m = snapshot.lunarDate.month.coerceIn(1, 12)
        val d = snapshot.lunarDate.day.coerceIn(1, 30)
        val mIdx = m - 1

        val auspicious = mutableListOf<String>()
        if (gz.stem == TIAN_DE[mIdx] || gz.branch == TIAN_DE[mIdx]) auspicious.add("天德日（百事吉）")
        if (gz.stem == TIAN_DE_HE[mIdx] || gz.branch == TIAN_DE_HE[mIdx]) auspicious.add("天德合（诸事得助）")
        if (gz.stem == YUE_DE[mIdx]) auspicious.add("月德日（百事吉）")
        if (gz.stem == YUE_DE_HE[mIdx]) auspicious.add("月德合（温和顺遂）")
        if (gz.branch == TIAN_XI[mIdx]) auspicious.add("天喜日（喜庆和合）")
        if (gz.branch == TIAN_FU[mIdx]) auspicious.add("天富日（百事吉）")
        if (gz.branch == TIAN_CHENG[mIdx]) auspicious.add("天成日（宜进用成事）")
        if (gz.branch == YUE_CAI[mIdx]) auspicious.add("月财日（宜开市理财）")
        if (gz.branch == DI_CAI[mIdx]) auspicious.add("地财日（宜入财纳库）")
        if (gz.text in TIAN_EN) auspicious.add("天恩吉日（上吉得惠）")
        if (gz.stem == YUE_EN[mIdx]) auspicious.add("月恩吉日（利拜访求成）")
        val isTianGui = (m in 1..3 && gz.stem in setOf("甲", "乙")) ||
            (m in 4..6 && gz.stem in setOf("丙", "丁")) ||
            (m in 7..9 && gz.stem in setOf("庚", "辛")) ||
            (m in 10..12 && gz.stem in setOf("壬", "癸"))
        if (isTianGui) auspicious.add("天贵日（贵人照临、百事吉）")
        if (isMuCang(m, gz.branch)) auspicious.add("母仓吉日（宜纳财、婚姻、修仓）")
        val isTianShe = (m in 1..3 && gz.text == "戊寅") ||
            (m in 4..6 && gz.text == "甲午") ||
            (m in 7..9 && gz.text == "戊申") ||
            (m in 10..12 && gz.text == "甲子")
        if (isTianShe) auspicious.add("天赦日（百事大吉、宜祈福化厄）")

        val warnings = mutableListOf<String>()
        siLiSiJueLabel(snapshot.effectiveDate)?.let { warnings.add(it) }
        if ((m to d) in YANG_GONG_DAYS) {
            warnings.add("杨公忌日（百事忌，举动须防多损失，宜静守）")
        }
        if (d == 5 || d == 14 || d == 23) {
            warnings.add("月忌日（初五/十四/廿三五黄入中宫，大事宜缓）")
        }
        if (isChiKouTabooDay(m, d)) {
            warnings.add("玉匣赤口日（忌争执交易、防口舌是非）")
        }
        if (isDaKongWang(m, d)) {
            warnings.add("大空亡日（卷二提示忌经商大额出入财物）")
        }
        if (isXiaoKongWang(m, d)) {
            warnings.add("小空亡日（卷二提示上官入宅宜谨慎）")
        }
        if (isDaHongSha(m, gz.branch)) {
            warnings.add("大红砂日（忌动土起造与仓促嫁娶）")
        }
        if (isXiaoHongSha(m, gz.branch)) {
            warnings.add("小红砂日（卷二歌诀提示忌出行嫁娶起造）")
        }
        if (isHuangSha(m, gz.branch)) {
            warnings.add("黄砂日（卷二提示远行需多加留心）")
        }
        if (isSiZhengFei(m, gz.text)) {
            warnings.add("四正废日（${gz.text}日，卷二提示百事多阻宜守静）")
        }
        if (gz.branch == TIAN_ZEI[mIdx]) {
            warnings.add("天贼日（卷二提示谨防财物遗失与合同漏洞）")
        }
        if (d == WANG_WANG_DAYS[mIdx]) {
            warnings.add("往亡日（忌长途远行与贸然赴任）")
        }
        if (d in FOUR_UNLUCKY_DAYS) {
            warnings.add("四不祥日（传统提示上官履新宜缓一步）")
        }
        if (gz.text in SHI_E_DA_BAI) {
            warnings.add("十恶大败日（无禄空耗之象，大额投资与签重约宜慎重）")
        }
        if (gz.text in TAN_BING_TABOO) {
            warnings.add("探病忌日（${gz.text}日，原书提示忌探病问疾）")
        }

        val feasts = mutableListOf<String>()
        val repoDeities = YuXiaJiAssetRepository.deitiesForLunarDate(m, d)
        if (repoDeities.isNotEmpty()) {
            feasts.add("传统神诞：${repoDeities.joinToString("；") { it.title }}")
        } else {
            TRADITIONAL_FEASTS[m to d]?.let { feasts.add("传统神诞节俗：$it") }
        }
        if (d in TEN_ZHAI_DAYS) {
            feasts.add("准提十斋日（卷一：宜清心素食、少烦躁）")
        }

        val jc = jianChu(snapshot.monthBranchIndex, gz.branchIndex)
        val dirs = godDirections(gz.stemIndex)
        val man = mansion(gz.branchIndex, snapshot.effectiveDate.dayOfWeek)
        val jfStar = jinFuNineStar(m, gz.index)
        val pengZuPlainFull = "${PENGZU_STEMS_PLAIN[gz.stemIndex]}；${PENGZU_BRANCHES_PLAIN[gz.branchIndex]}；${jc.pengZuPlain}。"

        return YuXiaJiDailyInfo(
            dayGanZhi = gz,
            directions = dirs,
            jianChu = jc,
            mansion = man,
            jinFuStar = jfStar,
            pengZuGan = PENGZU_STEMS[gz.stemIndex],
            pengZuZhi = PENGZU_BRANCHES[gz.branchIndex],
            pengZuPlainFull = pengZuPlainFull,
            clashText = clashInfo(gz.branchIndex),
            dayNobleText = dayNoble(gz.stemIndex),
            nightNobleText = nightNoble(gz.stemIndex),
            joyGodMood = joyGodMood(gz.stemIndex),
            renShenLocation = "在「${REN_SHEN_30[d - 1]}」（卷二提示：传统保健宜护此部位）",
            taiBaiDirection = TAIBAI_10[(d - 1) % 10],
            heShenDirection = heShenDirection(gz.index),
            festivalOrZhai = feasts,
            auspiciousTags = auspicious,
            tabooWarnings = warnings,
            huangDaoHours = huangDaoHours(gz.branchIndex)
        )
    }

    // 卷四 p.206-211 十二时辰杂占法原文 + 现代白话小注释（索引 0=子时 .. 11=亥时）
    private val OMEN_TABLES: Map<OmenCategory, List<OmenEntry>> = mapOf(
        OmenCategory.EYE_TWITCH to listOf(
            OmenEntry("左有贵人，右有酒食", "左眼跳易遇贵人相助或得指点，右眼跳主有聚餐美食、口福之喜。"),
            OmenEntry("左有忧疑，右有人悲", "左眼跳防心生疑虑想太多，右眼跳主身边人或自己情绪略低落，放宽心即可。"),
            OmenEntry("左远人来，右喜庆至", "左眼跳有久未联系的朋友或远方消息到来，右眼跳有顺心小喜事。"),
            OmenEntry("左贵人来，右平和吉", "左眼跳有贵人照应或好机会上门，右眼跳主一切平稳安顺。"),
            OmenEntry("左客人来，右损害事", "左眼跳有访客或合作联络，右眼跳提醒留心小磕碰或钱财小损耗。"),
            OmenEntry("左主酒食，右主凶事", "左眼跳有饭局或被人请客，右眼跳提醒做事稳妥、避开是非冲动。"),
            OmenEntry("左主饮食，右主凶事", "左眼跳有美食或欢聚机会，右眼跳主防突发小波折，遇事冷静。"),
            OmenEntry("左主吉昌，右有小喜", "左右眼皆偏吉：左主大局顺遂，右主迎来意料之外的小确幸。"),
            OmenEntry("左有财利，右有女思", "左眼跳利进账或小财运，右眼跳主有女性亲友、伴侣或熟人挂念你。"),
            OmenEntry("左有客至，右主亲来", "左眼跳有熟人或朋友来访联络，右眼跳主亲人相聚或收到家人消息。"),
            OmenEntry("左有酒食，右主聚财", "左眼跳有聚餐口福，右眼跳利理财聚财、收获好回馈。"),
            OmenEntry("左主有客，右主官事", "左眼跳有客来访或深夜消息，右眼跳提醒守规矩、防纠纷口舌。")
        ),
        OmenCategory.EAR_HEAT to listOf(
            OmenEntry("主有僧道来相议事", "可能有清高长辈、老师或有缘人来找你商量正经事。"),
            OmenEntry("主有喜事临身，大吉", "近期易有好消息或顺心事落到自己头上，吉兆。"),
            OmenEntry("主有酒食相会，大吉", "容易收到饭局、聚会或好友小酌的邀请，心情愉快。"),
            OmenEntry("主有远人来相见，吉", "久未谋面的朋友、同学或远方来客有望联系相见。"),
            OmenEntry("主有财喜人通达，吉", "财运与人脉都比较通顺，谈钱、办事都容易达成共识。"),
            OmenEntry("主失财物之事，不利", "提醒看管好随身财物，消费转账前多核对一次。"),
            OmenEntry("主有喜气事来，大吉", "午间耳热主阳气生喜，近期易传来让你开心的消息。"),
            OmenEntry("主有客至相求之事", "可能有熟人或同事找你咨询、求助或协商合作。"),
            OmenEntry("主有酒食宴乐事，吉", "利下班后聚餐娱乐或参加轻松愉快的社交活动。"),
            OmenEntry("主有女子至婚姻事", "主异性缘或感情方面的动静，单身或有伴者皆易有互动。"),
            OmenEntry("主有争讼口舌之事", "提醒控制语气，避免与人抬杠、扯皮或卷入是非。"),
            OmenEntry("主有口舌词讼之事", "深夜耳热防背后议论或言语误会，保持冷静少争执。")
        ),
        OmenCategory.EAR_RING to listOf(
            OmenEntry("左主女思，右主失财", "左耳鸣主有异性/女性亲友想念你，右耳鸣提醒防小破财或乱花钱。"),
            OmenEntry("左主口舌，右主争讼", "左右皆提醒慎言：少在背后议论他人，遇分歧以和为贵。"),
            OmenEntry("左主失财，右主心急", "左耳鸣留心财务小疏漏，右耳鸣提醒放慢节奏别焦虑急躁。"),
            OmenEntry("左主坎坷，右主客至", "左耳鸣提醒重要事务预留备选方案，右耳鸣主有访客或消息上门。"),
            OmenEntry("左主远行，右主客至", "左耳鸣主可能有出差出行计划，右耳鸣主有朋友联络或拜访。"),
            OmenEntry("左主凶事，右主大吉", "左耳鸣提醒做事谨慎避坑，右耳鸣反主大吉顺遂、诸事称心。"),
            OmenEntry("左主远信，右主亲来", "左耳鸣主收到远方消息或快递物流动态，右耳鸣主亲人相聚联络。"),
            OmenEntry("左主饮食，右主客至", "左耳鸣有美食口福，右耳鸣有熟人来找你聊天或谈事。"),
            OmenEntry("左主行人，右主大吉", "左耳鸣主出行在外的人有动静/归信，右耳鸣主大吉顺心。"),
            OmenEntry("左主失财，右主大吉", "左耳鸣防冲动消费，右耳鸣主逢凶化吉、收获好运。"),
            OmenEntry("左主酒食，右主客至", "左耳鸣利聚餐美食，右耳鸣有朋友晚间联络或相约。"),
            OmenEntry("左主大吉，右主酒食", "左右皆吉：左耳鸣主诸事安顺，右耳鸣主有口福好局。")
        ),
        OmenCategory.SNEEZE to listOf(
            OmenEntry("主逢吉人，酒食相会", "易遇到聊得来或能帮你的好人，适合一起吃顿饭叙叙旧。"),
            OmenEntry("女人思念，客人求事", "有女性亲友在惦记你，或近期有熟人想请你帮个小忙。"),
            OmenEntry("主女人相遇，有酒食", "容易与女性友人或同事巧遇、一起聚餐小聚。"),
            OmenEntry("主财喜，有客来同事", "有进财或合作共事的好兆头，适合和靠谱伙伴一起推进。"),
            OmenEntry("主人有酒食，大吉利", "今天口福不错，容易有请客聚餐或收到小礼物，大吉。"),
            OmenEntry("主有吉人来求财喜", "有合作方或贵人带着赚钱/双赢的想法来找你商量。"),
            OmenEntry("主有客旅，酒食宴饮", "可能有外地朋友来访或参加热闹的饭局聚会。"),
            OmenEntry("主酒食相会合之事", "利轻松社交、团队聚餐或与朋友拉近感情。"),
            OmenEntry("夜梦惊恐，酒食不利", "提醒晚上清淡饮食别吃太撑，早点放松助眠防做乱梦。"),
            OmenEntry("主妇人来求请问事", "可能有女性长辈、同事或朋友来向你请教、打听事情。"),
            OmenEntry("主妇人思会，和合事", "主感情融洽、人际和合，或有温柔亲友想约你见面。"),
            OmenEntry("主有虚惊，反得吉利", "就算遇到一点小插曲也只是虚惊一场，结果反而往好方向走。")
        ),
        OmenCategory.HEART_STARTLE to listOf(
            OmenEntry("主有女子思，喜事至", "主有人牵挂惦记，近期易有温和顺心的小喜事到来。"),
            OmenEntry("主有恶事临门，慎防", "提醒近日凡事多留心眼，注意出行与作息安全，别冒进。"),
            OmenEntry("主有客来饮食，大吉", "虚惊反吉，主有熟人来访相聚、一起用餐聊天。"),
            OmenEntry("主有酒食及外人来", "可能有不常联系的熟人到访或约饭，心态放松即可。"),
            OmenEntry("主成名喜事，大吉利", "主工作学习易出彩、得表扬或收获正向认可，大吉。"),
            OmenEntry("主妇人思，多喜事至", "主身边亲近的人在挂念你，整体运势偏喜庆顺遂。"),
            OmenEntry("主有酒食自来，大吉", "不请自来的口福或好安排，午间放松心情享受即可。"),
            OmenEntry("主有妇人思念，大吉", "主柔和人缘与亲友牵挂，主动发个问候会有好回应。"),
            OmenEntry("主有大喜之事至，吉", "心惊反为喜兆，有望迎来期待已久的好消息。"),
            OmenEntry("主有喜信至，大吉庆", "容易收到让你高兴的电话、信息、邮件或好结果。"),
            OmenEntry("主有贵人即至，大吉", "近期易得贵人提点或关键人物出手帮忙，安心即可。"),
            OmenEntry("主有小人烦扰，慎守", "提醒远离爱挑刺或制造焦虑的人，守好边界早点休息。")
        ),
        OmenCategory.MAGPIE to listOf(
            OmenEntry("主有远亲人至，大吉", "喜鹊报喜，主远方亲友联络或久别重逢，吉祥安康。"),
            OmenEntry("主有大喜之事，大吉", "好兆头，近期家宅或个人事务有望迎来大顺心之事。"),
            OmenEntry("主有词讼之事，小吉", "虽可能遇点小争执，但整体占理、最终能顺利化解。"),
            OmenEntry("主有酒食财喜，大吉", "利进财与聚餐欢庆，今天整体人缘与财运都不错。"),
            OmenEntry("主有远行人至家，吉", "出差在外的亲友有望顺利归来，或收到平安佳音。"),
            OmenEntry("主有喜事降临，大吉", "上午听鹊噪大吉，利推进重要沟通与等待好消息落地。"),
            OmenEntry("主有小疾，静养安吉", "提醒注意防疲惫受凉，抽空休息调养就能安然无恙。"),
            OmenEntry("主有财物遗落，留心", "出门或移动时顺手检查手机、钥匙和包袋，防小遗漏。"),
            OmenEntry("主有喜庆事，大吉昌", "下午喜鹊叫主大吉昌隆，利成果收获与开心聚会。"),
            OmenEntry("主有坎坷不宁之事", "提醒遇事放缓脚步，别因一时焦躁把小事放大。"),
            OmenEntry("主有财帛亨通，大吉", "财运流通顺畅，利谈收益、收账或规划理财。"),
            OmenEntry("主有口舌争斗之事", "提醒晚上少与人争论对错，温和沟通最重要。")
        ),
        OmenCategory.FACE_HEAT to listOf(
            OmenEntry("主喜庆吉，又主得财", "既有开心事又有小财运的好兆头，心情舒畅。"),
            OmenEntry("主有烦恼忧愁之事", "容易因琐事略感烦闷，早睡休息、别深夜内耗。"),
            OmenEntry("主有客来聚会，大吉", "利朋友相聚、团队热聊或迎接访客，氛围融洽。"),
            OmenEntry("主有酒食及外人至", "有聚餐饭局或外部合作方来交流，自然大方应对即可。"),
            OmenEntry("主有远客喜相逢，吉", "有望与久别故人或远道而来的朋友愉快碰面。"),
            OmenEntry("主有急事人来相见", "可能有临时要紧事需要当面沟通，预留一点机动时间。"),
            OmenEntry("主亲友来相见同坐", "适合与家人或挚友坐下喝茶吃饭、聊聊近况。"),
            OmenEntry("主有词讼口舌是非", "提醒管住脾气，避免在公开场合或群里陷入无谓争执。"),
            OmenEntry("主有高人贵客相见", "容易结识专业大牛、前辈或对你事业有启发的贵人。"),
            OmenEntry("主有贵人来会相见", "傍晚面热主贵人缘佳，适合虚心请教或维护关键人脉。"),
            OmenEntry("主有酒食不叫自来", "容易被动收获一顿好饭、下午茶或暖心招待。"),
            OmenEntry("主官非词讼不宁事", "提醒谨言慎行、远离是非纠纷，心态放平早点睡。")
        ),
        OmenCategory.FLESH_TWITCH to listOf(
            OmenEntry("主有尊长人来，大吉", "易有长辈、领导或资深前辈带来好消息或关怀。"),
            OmenEntry("主有吉祥临身，大吉", "吉祥顺遂之兆，保持轻松心态即可。"),
            OmenEntry("主有凶事化凶为吉", "原本担心的难题或卡点有望出现转机，化险为夷。"),
            OmenEntry("主有得财事，大吉利", "财运不错，利处理款项、兼职收益或小惊喜。"),
            OmenEntry("主有凶恶临身，慎防", "提醒今天办事多留余地，防疲劳与意外小磕碰。"),
            OmenEntry("主有大财见，大吉利", "上午肉颤主偏财与业绩亮点，适合专注推进正事。"),
            OmenEntry("主有忧疑事，自身吉", "虽然心里略犯嘀咕，但对你本人其实无碍，不必多虑。"),
            OmenEntry("主有喜事占身则吉", "主顺心好消息将近，心态保持明朗。"),
            OmenEntry("主有口舌，解之则吉", "提醒沟通时语气柔和一点，退一步立刻风平浪静。"),
            OmenEntry("主因财起祸事，慎防", "涉及花钱、借贷或利益分配务必算清楚，避免争执。"),
            OmenEntry("主有行人远来，大吉", "远方朋友、亲人或久等的重要回复即将到达。"),
            OmenEntry("主有大吉利喜庆事", "晚间肉颤主安乐喜庆，好眠迎好运。")
        ),
        OmenCategory.CLOTH_SNAG to listOf(
            OmenEntry("男主酒食，女主亲事", "主有聚餐口福或亲友相聚的温馨动静。"),
            OmenEntry("主有忧疑破财之事", "提醒留心小额消费与账单核对，别因心急出错。"),
            OmenEntry("亲人有至，忧凶不成", "有亲友联络之象，先前担心的小事并不会发生。"),
            OmenEntry("主酒食交友同会，吉", "适合与好友、同事轻松小聚，人际融洽。"),
            OmenEntry("主自失财忧灾，慎防", "出门顺手检查包袋、钥匙与手机，谨防小遗失。"),
            OmenEntry("谨防感情误会，本身无碍", "提醒伴侣或亲近人多坦诚沟通，自身平安无事。"),
            OmenEntry("主远人至得财，大吉", "易迎来外地客源、合作机会或意外小收益。"),
            OmenEntry("小惊虚险，化凶为吉", "出门走路开车多留神，终能有惊无险、平安顺遂。"),
            OmenEntry("主得外财，出入大吉", "利外出跑业务、谈交易或收获额外回馈。"),
            OmenEntry("主有客至破财，不利", "可能因应酬或招待花点小钱，提前做好预算。"),
            OmenEntry("主词讼得财，大吉利", "若遇维权、争议或讨账，往往对你有利、能成事。"),
            OmenEntry("主有喜事得财，大吉", "晚间衣被勾挂主留财留喜，顺心之兆。")
        ),
        OmenCategory.DOG_HOWL to listOf(
            OmenEntry("主有妇人不时争斗", "提醒家庭或团队内部少为鸡毛蒜皮拌嘴，和气生财。"),
            OmenEntry("主有忧闷忧心之事", "容易因夜深思虑过度而郁闷，放宽心安睡。"),
            OmenEntry("望夫进财昌，大吉利", "主家宅进财、家人事业顺遂的好兆头。"),
            OmenEntry("必得财，大吉", "清晨犬吠反主财气动，今天利正经求财与谈业务。"),
            OmenEntry("主喜事至，大亨通吉", "主顺心喜讯上门，推进事务格外顺利。"),
            OmenEntry("主有亲人音信至", "很快会收到家人、老友的消息或包裹快递。"),
            OmenEntry("主逢酒食宴会，大吉", "易有聚餐、下午茶或朋友热情款待。"),
            OmenEntry("主有家中内外破财", "提醒检查居家水电与网购账单，减少非必要开支。"),
            OmenEntry("主家宅小口微忧", "提醒多关心家里老人小孩或宠物的身体状况。"),
            OmenEntry("主进禄必定得财", "傍晚犬鸣主升职加薪或收获实质成果。"),
            OmenEntry("主有口舌之事，慎防", "晚上少卷入邻里、群聊或家庭争执。"),
            OmenEntry("主有官非词讼之事", "提醒凡事依规矩办、留好记录，远离麻烦是非。")
        ),
        OmenCategory.POT_RING to listOf(
            OmenEntry("主六畜安好，大吉利", "主居家安稳、宠物与家人平安顺心。"),
            OmenEntry("主家宅定富贵，大吉", "主家庭运势稳固、积蓄渐丰的好兆头。"),
            OmenEntry("主家宅微有不宁", "提醒检查厨房燃气水电安全，保持居家整洁安心。"),
            OmenEntry("主家门防意外波折", "清晨锅鸣提醒出门办事多留心安全，凡事缓一步。"),
            OmenEntry("主宜田蚕有利，大吉", "现代引申为主业与副业皆有好收成，耕耘见回报。"),
            OmenEntry("主有福至财来，大吉", "福气与财运双临，适合处理重要财务规划。"),
            OmenEntry("主官事消散，大吉昌", "原本困扰你的纠纷、投诉或烦心事有望迎刃而解。"),
            OmenEntry("主有波折之事，慎防", "提醒下午做事稳妥核对，避免因疏忽出纰漏。"),
            OmenEntry("主远人来昌盛，大吉", "远方亲友、老客户来访联络，带来好消息。"),
            OmenEntry("主有远行人来，大吉", "久候之人或期待的消息有望在近期抵达。"),
            OmenEntry("主有小喜亨通，大吉", "主日常小确幸不断，家里氛围温馨和乐。"),
            OmenEntry("主官事有理，大吉昌", "遇事占理得助，心安无忧。")
        ),
        OmenCategory.FIRE_FLARE to listOf(
            OmenEntry("主感情烦闷之事", "提醒伴侣之间多给彼此耐心，别因小误会憋闷。"),
            OmenEntry("主家内情绪微隙", "提醒留意家人心情，温和关怀胜过埋怨。"),
            OmenEntry("主小喜平安，大吉利", "主平安顺遂、小喜临门的好兆头。"),
            OmenEntry("主得财帛亨通之兆", "利求财、进账或资金流转顺畅。"),
            OmenEntry("主忧心防小口不适", "提醒留意家中晚辈或自身肠胃健康，饮食清淡。"),
            OmenEntry("主有喜事酒食相逢", "主聚会欢谈、喜讯伴美食而来。"),
            OmenEntry("防相争与用火安全", "午间火旺，既要注意用火用电安全，也要防脾气上头。"),
            OmenEntry("主得财喜昌盛之兆", "财运与喜气同步走旺，适合稳步推进计划。"),
            OmenEntry("主得财帛会合事吉", "利合作生财、账款回笼或项目促成。"),
            OmenEntry("主有突发变数之兆", "提醒傍晚核查行程与用火安全，遇变化沉着应对。"),
            OmenEntry("主忧心终得理之兆", "虽然略感操心，但最终讲得通、站得住理。"),
            OmenEntry("主身微恙不妨之兆", "提醒防着凉疲劳，早睡休养便很快恢复。")
        )
    )

    fun lookupOmenEntry(category: OmenCategory, shichenNumber: Int): OmenEntry {
        val list = OMEN_TABLES.getValue(category)
        return list[(shichenNumber - 1).coerceIn(0, 11)]
    }

    fun lookupOmen(category: OmenCategory, shichenNumber: Int): String =
        lookupOmenEntry(category, shichenNumber).original

    fun allOmensForCategory(category: OmenCategory): List<Pair<ShichenInfo, OmenEntry>> {
        val list = OMEN_TABLES.getValue(category)
        return LunarCalendar.ALL_SHICHEN.mapIndexed { idx, sc -> sc to list[idx] }
    }
}
