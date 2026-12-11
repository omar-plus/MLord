package com.mlord.data.fake

import com.mlord.domain.model.Chapter
import com.mlord.domain.model.ChapterNumber
import com.mlord.domain.model.Genre
import com.mlord.domain.model.Manga
import com.mlord.domain.model.MangaStatus

/**
 * Demo catalogue. Titles, authors and descriptions are fictional, and every
 * cover is a locally generated abstract artwork.
 */
object FakeCatalog {

    val mangas: List<Manga> = listOf(
        Manga(
            id = "shadow-wind",
            title = "ظل الرياح",
            author = "ريم الحربي",
            description = "فتاة تسمع همس الرياح فتكتشف أن لكل عاصفة ذكرى. تبدأ رحلتها بحثاً عن أخيها المفقود في أرض تتغير حدودها كل ليلة.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.FANTASY, Genre.ADVENTURE, Genre.MYSTERY),
            coverSeed = 1,
            totalChapters = 84,
        ),
        Manga(
            id = "dawn-blade",
            title = "نصل الفجر",
            author = "سامي العتيبي",
            description = "سياف شاب يحمل سيفاً لا يقطع إلا عند الفجر. بين واجبه تجاه مدينته ونداء قلبه، يختار طريقاً لا يعرفه أحد.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.ACTION, Genre.DRAMA),
            coverSeed = 2,
            totalChapters = 61,
        ),
        Manga(
            id = "last-moon",
            title = "حكاية القمر الأخير",
            author = "نورة القحطاني",
            description = "في مدينة تغفو تحت قمر اصطناعي، تحلم مهندسة شابة بإعادة النجوم إلى السماء. لكن كل نجمة تعود تكلفها ذكرى.",
            status = MangaStatus.COMPLETED,
            genres = listOf(Genre.SCI_FI, Genre.ROMANCE, Genre.DRAMA),
            coverSeed = 3,
            totalChapters = 40,
        ),
        Manga(
            id = "spirit-school",
            title = "مدرسة الأرواح",
            author = "خالد الشمري",
            description = "مدرسة داخلية لا يظهر بابها إلا لمن يحتاجها. طالب جديد يكتشف أن الصفوف تُدرّس فيها أرواح من ماضيه.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.SUPERNATURAL, Genre.MYSTERY, Genre.SLICE_OF_LIFE),
            coverSeed = 4,
            totalChapters = 72,
        ),
        Manga(
            id = "ink-journey",
            title = "رحلة الحبر",
            author = "ليلى مبارك",
            description = "رسام فقير يشتري قلماً قديماً فيجد أن كل ما يرسمه يحدث بعد يوم. يحاول أن يرسم عالماً أفضل، لكن الحبر له رأي آخر.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.FANTASY, Genre.DRAMA),
            coverSeed = 5,
            totalChapters = 55,
        ),
        Manga(
            id = "ash-sky",
            title = "سماء من رماد",
            author = "عمر الزهراني",
            description = "بعد حريق غامض، تعود طبيبة إلى قريتها لتجد أن الرماد يحفظ وجوه من رحلوا. كل قشة تحكي حكاية.",
            status = MangaStatus.HIATUS,
            genres = listOf(Genre.MYSTERY, Genre.HORROR, Genre.DRAMA),
            coverSeed = 6,
            totalChapters = 33,
        ),
        Manga(
            id = "ocean-oath",
            title = "عهد المحيط",
            author = "هند الغامدي",
            description = "قبطانة شابة تقود سفينة ورثتها عن أبيها. في أعماق الماء ينتظرها عهد قديم، ومخلوقات لا تحب من ينسى وعوده.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.ADVENTURE, Genre.FANTASY),
            coverSeed = 7,
            totalChapters = 98,
        ),
        Manga(
            id = "desert-song",
            title = "أغنية الصحراء",
            author = "فيصل الدوسري",
            description = "مغنٍّ متجول يبحث عن اللحن الذي أوقف الحرب قبل قرن. الرمل يحفظ الصوت، لكنه يطلب ثمناً لكل استماع.",
            status = MangaStatus.COMPLETED,
            genres = listOf(Genre.DRAMA, Genre.ROMANCE, Genre.SLICE_OF_LIFE),
            coverSeed = 8,
            totalChapters = 27,
        ),
        Manga(
            id = "crown-sword",
            title = "سيف التاج",
            author = "ماجد العنزي",
            description = "ملك صغير يواجه تمرداً في أول أسبوع من حكمه. ليس لديه جيش، لكن لديه خريطة رسمها أعداؤه بأنفسهم.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.ACTION, Genre.ADVENTURE, Genre.DRAMA),
            coverSeed = 9,
            totalChapters = 110,
        ),
        Manga(
            id = "autumn-pages",
            title = "أوراق الخريف",
            author = "سارة الحمد",
            description = "طالبة جامعية تعمل في مكتبة قديمة. كل كتاب تعيد ترتيبه يفتح لها يوماً من ماضي شخص لم تلتق به بعد.",
            status = MangaStatus.COMPLETED,
            genres = listOf(Genre.ROMANCE, Genre.SLICE_OF_LIFE, Genre.MYSTERY),
            coverSeed = 10,
            totalChapters = 21,
        ),
        Manga(
            id = "echo-city",
            title = "مدينة الصدى",
            author = "تركي المطيري",
            description = "محقق يبحث عن صوت يسمعه كل ليلة في شوارع المدينة. القضية الوحيدة التي لم تُحل منذ عشرين عاماً تعود إليه.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.MYSTERY, Genre.SCI_FI, Genre.ACTION),
            coverSeed = 11,
            totalChapters = 67,
        ),
        Manga(
            id = "forest-chronicles",
            title = "وقائع الغابة",
            author = "دانة الرشيد",
            description = "حرّاسة غابة تكتب تقاريرها لشجرة عمرها ألف عام. يوم يظهر في التقرير سطر لم تكتبه، تبدأ الغابة تتغير.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.FANTASY, Genre.SUPERNATURAL, Genre.ADVENTURE),
            coverSeed = 12,
            totalChapters = 48,
        ),
        Manga(
            id = "clock-heart",
            title = "قلب الساعة",
            author = "بدر الشهري",
            description = "ساعاتي يصلح ساعة توقفت قبل أن تولد حبيبته. كل دورة عقرب تعيد له دقيقة من يوم لم يعشه.",
            status = MangaStatus.COMPLETED,
            genres = listOf(Genre.ROMANCE, Genre.SCI_FI, Genre.DRAMA),
            coverSeed = 13,
            totalChapters = 36,
        ),
        Manga(
            id = "gate-keeper",
            title = "حارس البوابة",
            author = "مي العسيري",
            description = "حارس بوابة قديمة في قرية صغيرة. عندما يطلب منه طفل عابر أن يفتحها، يدرك أنه نسي كيف كان الباب يعمل.",
            status = MangaStatus.HIATUS,
            genres = listOf(Genre.FANTASY, Genre.MYSTERY),
            coverSeed = 14,
            totalChapters = 29,
        ),
        Manga(
            id = "starlight-night",
            title = "ليلة النجوم",
            author = "يوسف الأنصاري",
            description = "فريق تصوير يطارد سماء صافية لليلة واحدة كل عام. بين الطرق الجبلية والكاميرات القديمة، تتشكل صداقات لا تتكرر.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.SLICE_OF_LIFE, Genre.COMEDY, Genre.DRAMA),
            coverSeed = 15,
            totalChapters = 44,
        ),
        Manga(
            id = "peace-road",
            title = "طريق السلام",
            author = "أمل الجهني",
            description = "عدّاء يقطع البلاد من أجل رسالة موقعة من ملك ميت. كل مدينة على الطريق تطلب منه تعديل كلمة واحدة.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.SPORTS, Genre.ADVENTURE, Genre.DRAMA),
            coverSeed = 16,
            totalChapters = 58,
        ),
        Manga(
            id = "silent-notes",
            title = "نوتات صامتة",
            author = "جواد البحراني",
            description = "عازف بيانو فقد سمعه في حادث. يعيد بناء عالمه عبر النوتات التي يراها في اهتزاز الأجسام حوله.",
            status = MangaStatus.ONGOING,
            genres = listOf(Genre.DRAMA, Genre.ROMANCE, Genre.SLICE_OF_LIFE),
            coverSeed = 17,
            totalChapters = 39,
        ),
        Manga(
            id = "red-thread",
            title = "الخيط الأحمر",
            author = "غادة السالم",
            description = "خياطة تجد خيطاً أحمر لا ينتهي. كل من تخيط له ثوباً يجد شخصاً فقده منذ زمن، لكن الخيط يقصر كل مرة.",
            status = MangaStatus.COMPLETED,
            genres = listOf(Genre.MYSTERY, Genre.SUPERNATURAL, Genre.ROMANCE),
            coverSeed = 18,
            totalChapters = 25,
        ),
    )

    val librarySeedIds: Set<String> = setOf("shadow-wind", "dawn-blade", "last-moon", "ocean-oath", "autumn-pages")

    fun chapters(now: Long): Map<String, List<Chapter>> = mangas.associate { manga ->
        val count = minOf(manga.totalChapters, 24)
        val list = (1..count).map { index ->
            val daysAgo = (count - index) * 3L + (manga.coverSeed % 3)
            Chapter(
                id = "${manga.id}-c$index",
                mangaId = manga.id,
                number = ChapterNumber.Decimal(index.toDouble()),
                releasedAt = now - daysAgo * 86_400_000L - index * 3_600_000L,
                pageCount = 16 + (index % 5),
            )
        }.toMutableList()
        if (manga.coverSeed % 3 == 0) {
            list.add(
                Chapter(
                    id = "${manga.id}-extra",
                    mangaId = manga.id,
                    number = ChapterNumber.Special("Extra", count + 0.5),
                    releasedAt = now - 2 * 86_400_000L,
                    pageCount = 24,
                ),
            )
        }
        manga.id to list.sortedBy { it.number.order }
    }

    fun initialReadChapterIds(): Set<String> = buildSet {
        librarySeedIds.forEach { id ->
            add("$id-c1")
            add("$id-c2")
        }
    }

    fun historySeed(now: Long): List<com.mlord.domain.model.HistoryEntry> {
        val ids = listOf("shadow-wind", "dawn-blade", "echo-city", "ocean-oath", "autumn-pages", "spirit-school", "clock-heart")
        val offsets = listOf(
            45L * 60_000L,
            3L * 3_600_000L,
            9L * 3_600_000L,
            26L * 3_600_000L,
            30L * 3_600_000L,
            55L * 3_600_000L,
            6L * 86_400_000L,
        )
        return ids.mapIndexedNotNull { index, id ->
            val manga = mangas.firstOrNull { it.id == id } ?: return@mapIndexedNotNull null
            com.mlord.domain.model.HistoryEntry(
                id = "history-$id",
                manga = manga,
                chapterNumber = ChapterNumber.Decimal((index + 3).toDouble()),
                openedAt = now - offsets[index],
            )
        }.sortedByDescending { it.openedAt }
    }
}
