package com.xiaoliuren.app.core

/**
 * Unified Chinese relevance-ranking search engine for 《玉匣记》 & 《周公解梦》.
 * Eliminates category-name pollution, supports conversational filler stripping,
 * synonym expansion, unspaced Chinese tokenization, and strict tiered relevance scoring.
 */
object SmartChineseSearch {

    private val CHAR_NORMALIZE = mapOf(
        '噩' to '恶',
        '裡' to '里',
        '竈' to '灶',
        '剋' to '克',
        '臺' to '台',
        '萬' to '万',
        '龍' to '龙',
        '鳳' to '凤',
        '龜' to '龟',
        '魚' to '鱼',
        '馬' to '马',
        '鳥' to '鸟',
        '門' to '门',
        '車' to '车',
        '書' to '书',
        '財' to '财',
        '夢' to '梦'
    )

    private val DREAM_FILLERS = listOf(
        "我昨晚梦见", "我昨天梦见", "昨天晚上梦见", "昨晚梦见", "昨晚梦到",
        "昨天梦见", "昨天梦到", "我梦见", "我梦到", "梦见了", "梦到了",
        "梦见", "梦到", "做梦梦到了", "做梦梦见", "做梦梦到", "做梦", "梦里",
        "怎么解", "什么意思", "好不好", "吉凶"
    )

    private val SYNONYM_GROUPS: List<List<String>> = listOf(
        listOf("水", "大水", "洪水", "河水", "井水", "饮水", "落水", "游泳", "江海", "流水"),
        listOf("火", "大火", "着火", "火灾", "火焰", "灯火", "蜡烛"),
        listOf("掉牙", "齿自落", "齿落", "牙齿", "牙"),
        listOf("钱", "财", "金银", "金钱", "发财", "钱财", "珠宝", "宝"),
        listOf("鬼", "阴司", "邪祟", "暗鬼"),
        listOf("死", "亡", "去世", "丧", "先亡", "亡人"),
        listOf("结婚", "嫁娶", "婚", "夫妻", "迎亲", "新婚", "定亲"),
        listOf("搬家", "入宅", "移居", "迁居", "乔迁", "新宅"),
        listOf("开车", "驾车", "行车", "坐车", "车", "舟车"),
        listOf("考试", "应试", "赴举", "读书", "文章", "黄甲", "入学"),
        listOf("工作", "官", "禄位", "升职", "上官", "赴任", "职场"),
        listOf("老板", "领导", "贵人", "帝王", "尊长"),
        listOf("装修", "起造", "动土", "修造", "上梁", "盖屋", "安床"),
        listOf("观音", "观世音"),
        listOf("玉帝", "玉皇", "玉皇上帝"),
        listOf("关公", "关圣", "关帝", "关圣帝君"),
        listOf("财神", "玄坛", "赵玄坛", "五路财神", "月财"),
        listOf("妈祖", "天后"),
        listOf("灶王", "灶王爷", "灶君", "司命灶君", "祭灶"),
        listOf("土地公", "土地", "福德正神"),
        listOf("佛祖", "释迦", "如来", "释迦文佛"),
        listOf("阎王", "阎君", "十殿阎君", "十殿"),
        listOf("恶梦", "镇恶梦", "惊梦"),
        listOf("狗", "犬"),
        listOf("猪", "豕"),
        listOf("猫", "猫儿", "纳猫"),
        listOf("蛇", "蟒蛇", "龙蛇"),
        listOf("血", "流血", "出血", "见血"),
        listOf("哭", "哭泣", "大哭"),
        listOf("粪", "大便", "屎", "尿", "厕所", "厕")
    )

    fun normalize(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw.trim()) {
            sb.append(CHAR_NORMALIZE[ch] ?: ch)
        }
        return sb.toString().lowercase()
    }

    fun cleanDreamQuery(raw: String): String {
        var q = normalize(raw)
        for (filler in DREAM_FILLERS) {
            q = q.replace(filler, " ")
        }
        q = q.replace(Regex("[，。？！、,.?!]+"), " ").trim()
        return q.ifBlank { normalize(raw) }
    }

    /**
     * Split query into primary terms (whitespace-separated; if a single 4+ char Chinese phrase,
     * also extracts 2-char sub-tokens for fallback matching like "观音圣诞" -> ["观音", "圣诞"]).
     */
    fun extractPrimaryTerms(normalizedQuery: String): List<String> {
        val base = normalizedQuery.split(Regex("[\\s,，、/]+")).filter { it.isNotBlank() }
        return base.distinct()
    }

    fun extractSubTokens(term: String): List<String> {
        if (term.length <= 2) return emptyList()
        val subs = mutableListOf<String>()
        // Non-overlapping pairs first (e.g. 观音圣诞 -> 观音, 圣诞)
        if (term.length % 2 == 0) {
            var i = 0
            while (i + 2 <= term.length) {
                subs.add(term.substring(i, i + 2))
                i += 2
            }
        }
        // Sliding 2-grams for 3+ char phrases (e.g. 观世音 -> 观世, 世音)
        for (i in 0 until term.length - 1) {
            subs.add(term.substring(i, i + 2))
        }
        return subs.distinct()
    }

    /** Returns related synonyms (excluding the term itself) for secondary expansion. */
    fun synonymsFor(term: String): List<String> {
        val out = LinkedHashSet<String>()
        for (group in SYNONYM_GROUPS) {
            if (group.any { it == term }) {
                group.forEach { if (it != term) out.add(it) }
            }
        }
        return out.toList()
    }

    fun countOccurrences(haystack: String, needle: String, cap: Int = 4): Int {
        if (needle.isEmpty() || haystack.isEmpty()) return 0
        var count = 0
        var idx = haystack.indexOf(needle)
        while (idx >= 0 && count < cap) {
            count++
            idx = haystack.indexOf(needle, idx + needle.length)
        }
        return count
    }

    /**
     * Score a text item across weighted fields.
     * IMPORTANT: `categoryTag` is ONLY used as a tiny tie-breaker when content already matched,
     * OR when the query explicitly equals/matches a 2+ char category name — never polluting single-char searches!
     */
    fun scoreRecord(
        rawQuery: String,
        primaryTitle: String = "",
        keywords: List<String> = emptyList(),
        originalText: String = "",
        plainNote: String = "",
        categoryTag: String = "",
        isDreamQuery: Boolean = false
    ): Int = scorePreNormalized(
        rawQuery = rawQuery,
        normTitle = normalize(primaryTitle),
        normKeywords = keywords.map { normalize(it) }.filter { it.isNotBlank() },
        normOriginal = normalize(originalText),
        normPlain = normalize(plainNote),
        normCategory = normalize(categoryTag),
        isDreamQuery = isDreamQuery
    )

    /**
     * Zero-allocation fast path when corpus records have already been pre-normalized once at load time.
     */
    fun scorePreNormalized(
        rawQuery: String,
        normTitle: String = "",
        normKeywords: List<String> = emptyList(),
        normOriginal: String = "",
        normPlain: String = "",
        normCategory: String = "",
        isDreamQuery: Boolean = false
    ): Int {
        val q = if (isDreamQuery) cleanDreamQuery(rawQuery) else normalize(rawQuery)
        if (q.isEmpty()) return 1

        val title = normTitle
        val kwNorm = normKeywords
        val orig = normOriginal
        val plain = normPlain
        val cat = normCategory

        // Split classical dream clause into subject part (before 主/大吉/皆吉/必主/者) and verdict part
        val subjectPart = if (isDreamQuery && orig.isNotEmpty()) {
            val cut = listOf("主", "大吉", "大凶", "皆吉", "皆凶", "者", "则").mapNotNull { m ->
                val i = orig.indexOf(m)
                if (i >= 1) i else null
            }.minOrNull()
            if (cut != null) orig.substring(0, cut) else orig
        } else {
            orig
        }

        val terms = extractPrimaryTerms(q)
        var totalScore = 0
        var matchedDirectTerms = 0

        for (term in terms) {
            var termScore = 0

            // 1. Exact keyword token match (highest priority!)
            if (kwNorm.any { it == term }) {
                termScore += 140
            } else if (kwNorm.any { it.startsWith(term) || it.endsWith(term) }) {
                termScore += 105
            } else if (kwNorm.any { it.contains(term) }) {
                termScore += 85
            }

            // 2. Primary title match
            if (title.isNotEmpty()) {
                when {
                    title == term -> termScore += 135
                    title.startsWith(term) -> termScore += 105
                    title.contains(term) -> termScore += 80
                }
            }

            // 3. Original classical text / Dream subject match
            if (orig.isNotEmpty()) {
                if (subjectPart.startsWith(term)) {
                    termScore += 115
                } else if (subjectPart.contains(term)) {
                    termScore += 90
                } else if (orig.contains(term)) {
                    termScore += 55
                }
                val occ = countOccurrences(orig, term, cap = 4)
                if (occ > 1) termScore += (occ - 1) * 10
            }

            // 4. Plain-language note match (lower than original/keyword)
            if (plain.isNotEmpty() && plain.contains(term)) {
                termScore += 28
            }

            if (termScore > 0) {
                matchedDirectTerms++
                totalScore += termScore
            } else {
                // 5. Try synonyms (strictly lower score than direct hit!)
                var synBest = 0
                for (syn in synonymsFor(term)) {
                    val sHit = when {
                        kwNorm.any { it == syn } -> 42
                        kwNorm.any { it.contains(syn) } -> 34
                        title.contains(syn) -> 36
                        subjectPart.contains(syn) -> 32
                        orig.contains(syn) -> 22
                        plain.contains(syn) -> 12
                        else -> 0
                    }
                    if (sHit > synBest) synBest = sHit
                }
                if (synBest > 0) {
                    totalScore += synBest
                } else if (term.length >= 3) {
                    // 6. Unspaced Chinese phrase fallback (e.g. "观音圣诞" -> "观音" + "圣诞")
                    val subs = extractSubTokens(term)
                    var subHits = 0
                    var subScore = 0
                    for (sub in subs) {
                        val directSub = title.contains(sub) || orig.contains(sub) || kwNorm.any { it.contains(sub) }
                        val synSub = !directSub && synonymsFor(sub).any { s ->
                            title.contains(s) || orig.contains(s) || kwNorm.any { it.contains(s) }
                        }
                        if (directSub) {
                            subHits++
                            subScore += 30
                        } else if (synSub) {
                            subHits++
                            subScore += 18
                        }
                    }
                    if (subHits >= 2 || (term.length == 3 && subHits >= 1)) {
                        totalScore += subScore
                    }
                }
            }
        }

        // Bonus when ALL user query terms matched directly
        if (terms.size > 1 && matchedDirectTerms == terms.size) {
            totalScore += 45
        }

        // Category/section tie-breaker ONLY:
        // - If content already matched (totalScore > 0), a matching category adds a small +6 boost.
        // - If content didn't match, ONLY allow category match when query is >= 2 chars AND matches whole category name!
        if (cat.isNotEmpty()) {
            if (totalScore > 0 && terms.any { cat.contains(it) }) {
                totalScore += 6
            } else if (totalScore == 0 && q.length >= 2 && cat.contains(q)) {
                totalScore += 15
            }
        }

        return totalScore
    }
}
