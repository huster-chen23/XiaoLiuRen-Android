package com.xiaoliuren.app.core

enum class Palace(
    val index: Int,
    val displayName: String,
    val fiveElement: String,
    val sixGod: String,
    val nature: String,
    val responseNumbersText: String,
    val responseDays: List<Int>,
    val direction: String,
    val poemLines: List<String>,
    val isAuspicious: Boolean,
    val defaultSuitable: List<String>,
    val defaultAvoid: List<String>
) {
    DA_AN(
        index = 0,
        displayName = "大安",
        fiveElement = "木",
        sixGod = "青龙",
        nature = "身不动·吉庆安定",
        responseNumbersText = "一五七",
        responseDays = listOf(1, 5, 7),
        direction = "求财坤方(西南)",
        poemLines = listOf(
            "大安百事昌",
            "求财在坤方",
            "失物去不远",
            "宅舍保安康",
            "行人身未动",
            "病者主无妨",
            "将军回田野",
            "仔细与推详"
        ),
        isAuspicious = true,
        defaultSuitable = listOf("守成规划与稳步推进", "处理居家与团队事务", "向西南方洽谈求财", "复盘整理与静心决策"),
        defaultAvoid = listOf("盲目折腾与贸然变动", "急于求成打乱节奏", "无计划的跨界冲动", "轻信浮躁的短期诱惑")
    ),
    LIU_LIAN(
        index = 1,
        displayName = "留连",
        fiveElement = "水",
        sixGod = "玄武",
        nature = "暗昧纠缠·事难成",
        responseNumbersText = "二八十",
        responseDays = listOf(2, 8, 10),
        direction = "失物南方",
        poemLines = listOf(
            "留连事难成",
            "求谋日未明",
            "官事只宜缓",
            "去者只回程",
            "失物南方见",
            "急讨方称心",
            "更须防口舌",
            "人口且平平"
        ),
        isAuspicious = false,
        defaultSuitable = listOf("暂缓大事、留出缓冲期", "核对细节与追讨旧账", "清理积压琐事与复核", "低调行事、静观其变"),
        defaultAvoid = listOf("仓促拍板或签署重要协议", "陷入无谓争辩与口舌是非", "情绪化催促或强行推进", "盲目开启全新高风险项目")
    ),
    SU_XI(
        index = 2,
        displayName = "速喜",
        fiveElement = "火",
        sixGod = "朱雀",
        nature = "喜讯文书·贵时",
        responseNumbersText = "三六九",
        responseDays = listOf(3, 6, 9),
        direction = "求财向南",
        poemLines = listOf(
            "速喜喜来临",
            "求财向南行",
            "失物申未午",
            "逢人路上寻",
            "官事有福德",
            "病者无祸侵",
            "田家六畜吉",
            "行人有信音"
        ),
        isAuspicious = true,
        defaultSuitable = listOf("抓住贵时推进重要沟通", "处理文书、汇报与签约", "主动联络贵人与合作方", "向南方拓展业务与求财"),
        defaultAvoid = listOf("犹豫拖延错失良机", "光说不练流于表面", "急躁冒进忽略关键条款", "情绪亢奋导致过度承诺")
    ),
    CHI_KOU(
        index = 3,
        displayName = "赤口",
        fiveElement = "金",
        sixGod = "白虎",
        nature = "口舌争斗·凶",
        responseNumbersText = "四七十",
        responseDays = listOf(4, 7, 10),
        direction = "西方防是非",
        poemLines = listOf(
            "赤口主口舌",
            "是非切要防",
            "失物急去寻",
            "行人有惊慌",
            "难犬多作怪",
            "病者出西方",
            "更须防儿诅",
            "恐怕有瘟疫"
        ),
        isAuspicious = false,
        defaultSuitable = listOf("谨言慎行、减少正面冲突", "以书面留痕代替口头争论", "专注独立工作与内部修整", "检查健康与出行安全细节"),
        defaultAvoid = listOf("争强好胜引发口舌冲突", "在西方场合卷入是非议论", "情绪上头做出对抗性决定", "大额冒险投资或借贷担保")
    ),
    XIAO_JI(
        index = 4,
        displayName = "小吉",
        fiveElement = "木",
        sixGod = "六合",
        nature = "人来喜·和合",
        responseNumbersText = "一五七",
        responseDays = listOf(1, 5, 7),
        direction = "失物坤方(西南)",
        poemLines = listOf(
            "小吉最吉昌",
            "路上好商量",
            "阴人来报喜",
            "失物在坤方",
            "行人立便至",
            "交关甚是强",
            "凡事皆和合",
            "禳解保安康"
        ),
        isAuspicious = true,
        defaultSuitable = listOf("洽谈合作、拜访与社交联谊", "协商解决分歧促成和合", "出行办事与推进交易往来", "听取女性或温和派贵人建议"),
        defaultAvoid = listOf("孤僻闭塞拒绝他人善意", "因小利斤斤计较伤和气", "过度贪心忽视合作平衡", "敷衍承诺损害长期口碑")
    ),
    KONG_WANG(
        index = 5,
        displayName = "空亡",
        fiveElement = "土",
        sixGod = "勾陈",
        nature = "音信稀·落空",
        responseNumbersText = "三六九",
        responseDays = listOf(3, 6, 9),
        direction = "—",
        poemLines = listOf(
            "空亡事不长",
            "阴人小乖张",
            "求财无利益",
            "行人有灾殃",
            "失物寻不见",
            "官事有刑伤",
            "病人逢暗鬼",
            "到者禳上苍"
        ),
        isAuspicious = false,
        defaultSuitable = listOf("精简计划、断舍离与止损", "静心休养、读书与内省复盘", "二次确认消息以防遗漏落空", "保持低预期，守住现有成果"),
        defaultAvoid = listOf("强求钱财收益或高风险投机", "轻信口头画饼与未落地承诺", "勉强推进阻力重重的新事务", "忽略重要信息导致衔接失误")
    );

    val poemJoined: String
        get() = poemLines.joinToString("/")

    companion object {
        fun byIndex(idx: Int): Palace {
            val normalized = ((idx % 6) + 6) % 6
            return entries[normalized]
        }
    }
}
