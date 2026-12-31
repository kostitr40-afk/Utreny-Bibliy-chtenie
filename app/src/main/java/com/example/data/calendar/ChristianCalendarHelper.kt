package com.example.data.calendar

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ChristianFeastInfo(
    val title: String,
    val subtitle: String,
    val isMajorFeast: Boolean = false,
    val isNewYear: Boolean = false,
    val titleUk: String = title,
    val subtitleUk: String = subtitle,
    val greetingRu: String = "",
    val greetingUk: String = "",
    val instructionRu: String = "",
    val instructionUk: String = "",
    val verseRefRu: String = "",
    val verseRefUk: String = ""
) {
    fun localizedTitle(isUk: Boolean): String = if (isUk) titleUk else title
    fun localizedSubtitle(isUk: Boolean): String = if (isUk) subtitleUk else subtitle
    fun localizedGreeting(isUk: Boolean): String = if (isUk) greetingUk.ifBlank { greetingRu } else greetingRu
    fun localizedInstruction(isUk: Boolean): String = if (isUk) instructionUk.ifBlank { instructionRu } else instructionRu
    fun localizedVerseRef(isUk: Boolean): String = if (isUk) verseRefUk.ifBlank { verseRefRu } else verseRefRu
}

data class DayStreakCell(
    val dateKey: String,
    val dayLabel: String,
    val dayOfMonth: Int,
    val isToday: Boolean,
    val isCompleted: Boolean,
    val feast: ChristianFeastInfo? = null
)

/**
 * Computes Christian/Orthodox fixed & movable liturgical highlights (including Easter via Meeus-Julian
 * / Orthodox algorithm) and builds streak/calendar metrics for the morning prayer tracker.
 */
object ChristianCalendarHelper {

    private val dateKeyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String =
        dateKeyFormat.format(Date(nowMillis))

    fun formatRussianDate(dateKey: String): String = runCatching {
        val d = dateKeyFormat.parse(dateKey) ?: return dateKey
        SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru")).format(d)
    }.getOrDefault(dateKey)

    fun calculateCurrentStreak(completedKeys: Set<String>, nowMillis: Long = System.currentTimeMillis()): Int {
        if (completedKeys.isEmpty()) return 0
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val today = dateKeyFormat.format(cal.time)
        // Allow active streak if user completed today OR yesterday
        if (today !in completedKeys) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = dateKeyFormat.format(cal.time)
            if (yesterday !in completedKeys) return 0
        }
        var streak = 0
        while (dateKeyFormat.format(cal.time) in completedKeys) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun calculateBestStreak(completedKeys: Set<String>): Int {
        if (completedKeys.isEmpty()) return 0
        val sorted = completedKeys.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            val prev = runCatching { dateKeyFormat.parse(sorted[i - 1])?.time }.getOrNull() ?: continue
            val curr = runCatching { dateKeyFormat.parse(sorted[i])?.time }.getOrNull() ?: continue
            val diffDays = Math.round((curr - prev) / 86_400_000.0).toInt()
            if (diffDays == 1) {
                current++
                if (current > best) best = current
            } else if (diffDays > 1) {
                current = 1
            }
        }
        return best
    }

    fun buildLast7Days(completedKeys: Set<String>, nowMillis: Long = System.currentTimeMillis()): List<DayStreakCell> {
        val todayK = todayKey(nowMillis)
        val dayShortNames = mapOf(
            Calendar.MONDAY to "Пн",
            Calendar.TUESDAY to "Вт",
            Calendar.WEDNESDAY to "Ср",
            Calendar.THURSDAY to "Чт",
            Calendar.FRIDAY to "Пт",
            Calendar.SATURDAY to "Сб",
            Calendar.SUNDAY to "Вс"
        )
        return (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = dateKeyFormat.format(cal.time)
            DayStreakCell(
                dateKey = key,
                dayLabel = dayShortNames[cal.get(Calendar.DAY_OF_WEEK)] ?: "",
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                isToday = key == todayK,
                isCompleted = key in completedKeys,
                feast = getFeastForDate(cal)
            )
        }
    }

    fun buildMonthCells(
        year: Int,
        monthZeroBased: Int,
        completedKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DayStreakCell?> {
        val todayK = todayKey(nowMillis)
        val first = Calendar.getInstance().apply {
            set(year, monthZeroBased, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstDayWeek = first.get(Calendar.DAY_OF_WEEK)
        // Monday-first offset: Mon=0 .. Sun=6
        val leadingBlanks = (firstDayWeek + 5) % 7
        val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<DayStreakCell?>()
        repeat(leadingBlanks) { cells.add(null) }
        for (day in 1..daysInMonth) {
            val cal = Calendar.getInstance().apply {
                set(year, monthZeroBased, day, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val key = dateKeyFormat.format(cal.time)
            cells.add(
                DayStreakCell(
                    dateKey = key,
                    dayLabel = "",
                    dayOfMonth = day,
                    isToday = key == todayK,
                    isCompleted = key in completedKeys,
                    feast = getFeastForDate(cal)
                )
            )
        }
        return cells
    }

    fun getTodayFeast(nowMillis: Long = System.currentTimeMillis()): ChristianFeastInfo {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return getFeastForDate(cal) ?: when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> ChristianFeastInfo(
                title = "Воскресный день",
                subtitle = "День Воскресения Христова",
                isMajorFeast = true,
                titleUk = "Недільний день",
                subtitleUk = "День Воскресіння Христового",
                greetingRu = "С воскресным днём! Мира и света вашему дому.",
                greetingUk = "З недільним днем! Миру і світла вашому дому.",
                instructionRu = "Отложите суету, поблагодарите Бога за неделю и уделите время молитве и общению с близкими.",
                instructionUk = "Відкладіть метушню, подякуйте Богові за тиждень і приділіть час молитві та спілкуванню з близькими.",
                verseRefRu = "Пс. 117:24",
                verseRefUk = "Пс. 118:24"
            )
            Calendar.WEDNESDAY -> ChristianFeastInfo(
                title = "Среда",
                subtitle = "Традиционный день молитвы и воздержания",
                titleUk = "Середа",
                subtitleUk = "Традиційний день молитви і стриманості"
            )
            Calendar.FRIDAY -> ChristianFeastInfo(
                title = "Пятница",
                subtitle = "День памяти Крестной жертвы Христа",
                titleUk = "П'ятниця",
                subtitleUk = "День пам'яті Хресної жертви Христа"
            )
            else -> ChristianFeastInfo(
                title = "Утреннее правило",
                subtitle = "Время тишины, слова и благодарности",
                titleUk = "Ранкове правило",
                subtitleUk = "Час тиші, Слова і вдячності"
            )
        }
    }

    fun getFeastForDate(cal: Calendar): ChristianFeastInfo? {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1 // 1..12
        val day = cal.get(Calendar.DAY_OF_MONTH)

        // Major fixed Christian & New Year holidays with warm greetings & spiritual reflections
        val fixed = when (month to day) {
            1 to 1 -> ChristianFeastInfo(
                title = "С Новым годом!",
                subtitle = "Благословенный праздник начала нового года",
                isMajorFeast = true,
                isNewYear = true,
                titleUk = "З Новим роком!",
                subtitleUk = "Благословенне свято початку нового року",
                greetingRu = "Поздравляем с Новым годом! Пусть Господь благословит каждый день миром, здоровьем и светом.",
                greetingUk = "Вітаємо з Новим роком! Нехай Господь благословить кожен день миром, здоров'ям і світлом.",
                instructionRu = "Посвятите первый день года Богу: отпустите старые обиды, сформулируйте одно доброе намерение и просите мудрости на весь год.",
                instructionUk = "Присвятіть перший день року Богові: відпустіть старі образи, визначте один добрий намір і просіть мудрості на весь рік.",
                verseRefRu = "Чис. 6:24–26",
                verseRefUk = "Чис. 6:24–26"
            )
            12 to 31 -> ChristianFeastInfo(
                title = "Канун Нового года",
                subtitle = "Праздничный день благодарности за уходящий год",
                isMajorFeast = true,
                isNewYear = true,
                titleUk = "Переддень Нового року",
                subtitleUk = "Святковий день подяки за рік, що минає",
                greetingRu = "С наступающим Новым годом! Благословенного завершения года и тихой радости.",
                greetingUk = "З прийдешнім Новим роком! Благословенного завершення року та тихої радості.",
                instructionRu = "Вспомните три добрых дела или ответа на молитву в этом году и войдите в новый год с лёгким, благодарным сердцем.",
                instructionUk = "Згадайте три добрі справи або відповіді на молитву цього року й увійдіть у новий рік із легким, вдячним серцем.",
                verseRefRu = "Пс. 64:12",
                verseRefUk = "Пс. 65:11"
            )
            1 to 7 -> ChristianFeastInfo(
                title = "Рождество Христово",
                subtitle = "Великий праздник воплощения Спасителя",
                isMajorFeast = true,
                titleUk = "Різдво Христове",
                subtitleUk = "Велике свято втілення Спасителя",
                greetingRu = "С Рождеством Христовым! Пусть свет Вифлеемской звезды согревает ваш дом и сердце.",
                greetingUk = "З Різдвом Христовим! Нехай світло Вифлеємської зірки зігріває ваш дім і серце.",
                instructionRu = "Поблагодарите Отца за величайший Дар — Иисуса Христа. Подарите тепло тому, кто сегодня нуждается в добром слове.",
                instructionUk = "Подякуйте Отцю за найбільший Дар — Ісуса Христа. Подаруйте тепло тому, хто сьогодні потребує доброго слова.",
                verseRefRu = "Лк. 2:10–11",
                verseRefUk = "Лк. 2:10–11"
            )
            1 to 19 -> ChristianFeastInfo(
                title = "Крещение Господне",
                subtitle = "Богоявление — обновление духа",
                isMajorFeast = true,
                titleUk = "Водохреще Господнє",
                subtitleUk = "Богоявлення — оновлення духу",
                greetingRu = "Со светлым праздником Крещения Господня! Чистоты мыслей, мира и Божьего покрова.",
                greetingUk = "Зі світлим святом Водохреща Господнього! Чистоти думок, миру і Божого покрову.",
                instructionRu = "Попросите Господа обновить ваше сердце так же чисто, как живая вода, и укрепить в верности Его пути.",
                instructionUk = "Попросіть Господа оновити ваше серце так само чисто, як жива вода, і зміцнити у вірності Його шляху.",
                verseRefRu = "Мф. 3:17",
                verseRefUk = "Мт. 3:17"
            )
            2 to 15 -> ChristianFeastInfo(
                title = "Сретение Господне",
                subtitle = "Встреча с праведным Симеоном",
                isMajorFeast = true,
                titleUk = "Стрітення Господнє",
                subtitleUk = "Зустріч із праведним Симеоном",
                greetingRu = "Со Сретением Господним! Пусть каждая встреча с Богом приносит покой душе.",
                greetingUk = "Зі Стрітенням Господнім! Нехай кожна зустріч із Богом приносить спокій душі.",
                instructionRu = "Учитесь терпеливому ожиданию, как Симеон: доверяйте Божьим срокам и замечайте Его свет в обычном дне.",
                instructionUk = "Вчіться терплячому очікуванню, як Симеон: довіряйте Божим строкам і помічайте Його світло у звичайному дні.",
                verseRefRu = "Лк. 2:29–30",
                verseRefUk = "Лк. 2:29–30"
            )
            4 to 7 -> ChristianFeastInfo(
                title = "Благовещение",
                subtitle = "Благая весть Пресвятой Богородице",
                isMajorFeast = true,
                titleUk = "Благовіщення",
                subtitleUk = "Блага вість Пресвятій Богородиці",
                greetingRu = "С праздником Благовещения! Радостных вестей, надежды и послушания любви Божьей.",
                greetingUk = "Зі святом Благовіщення! Радісних звісток, надії та послуху Божій любові.",
                instructionRu = "Скажите Богу простое и доверчивое «да» на то доброе дело, которое Он сегодня кладёт вам на сердце.",
                instructionUk = "Скажіть Богові просте й довірливе «так» на ту добру справу, яку Він сьогодні кладе вам на серце.",
                verseRefRu = "Лк. 1:38",
                verseRefUk = "Лк. 1:38"
            )
            8 to 19 -> ChristianFeastInfo(
                title = "Преображение Господне",
                subtitle = "Фаворский свет и обновление сердца",
                isMajorFeast = true,
                titleUk = "Преображення Господнє",
                subtitleUk = "Фаворське світло та оновлення серця",
                greetingRu = "С Преображением Господним! Пусть свет Христов преображает мысли, слова и дела.",
                greetingUk = "З Преображенням Господнім! Нехай світло Христове преображає думки, слова і справи.",
                instructionRu = "Остановитесь на минуту в тишине и попросите, чтобы в вашем характере стало больше кротости и света.",
                instructionUk = "Зупиніться на хвилину в тиші й попросіть, щоб у вашому характері стало більше лагідності та світла.",
                verseRefRu = "Мф. 17:2",
                verseRefUk = "Мт. 17:2"
            )
            8 to 28 -> ChristianFeastInfo(
                title = "Успение Богородицы",
                subtitle = "Праздник надежды и мира",
                isMajorFeast = true,
                titleUk = "Успіння Богородиці",
                subtitleUk = "Свято надії та миру",
                greetingRu = "С праздником Успения! Глубокого мира, тихой радости и твёрдой надежды на вечность.",
                greetingUk = "Зі святом Успіння! Глибокого миру, тихої радості та твердої надії на вічність.",
                instructionRu = "Вспомните с благодарностью родных и помолитесь о мире в сердцах тех, кто сегодня переживает утрату.",
                instructionUk = "Згадайте з вдячністю рідних і помоліться про мир у серцях тих, хто сьогодні переживає втрату.",
                verseRefRu = "Ин. 14:27",
                verseRefUk = "Ів. 14:27"
            )
            9 to 21 -> ChristianFeastInfo(
                title = "Рождество Богородицы",
                subtitle = "Начало спасительного пути",
                isMajorFeast = true,
                titleUk = "Різдво Богородиці",
                subtitleUk = "Початок спасительного шляху",
                greetingRu = "С Рождеством Пресвятой Богородицы! Пусть в доме царят любовь, согласие и тепло.",
                greetingUk = "З Різдвом Пресвятої Богородиці! Нехай у домі панують любов, злагода і тепло.",
                instructionRu = "Поблагодарите Бога за матерей и близких, через которых в вашу жизнь пришла забота и вера.",
                instructionUk = "Подякуйте Богові за матерів і близьких, через яких у ваше життя прийшла турбота й віра.",
                verseRefRu = "Лк. 1:46–47",
                verseRefUk = "Лк. 1:46–47"
            )
            9 to 27 -> ChristianFeastInfo(
                title = "Воздвижение Креста",
                subtitle = "День прославления Креста Господня",
                isMajorFeast = true,
                titleUk = "Воздвиження Хреста",
                subtitleUk = "День прославлення Хреста Господнього",
                greetingRu = "С праздником Воздвижения Креста Господня! Силы духа, терпения и защиты свыше.",
                greetingUk = "Зі святом Воздвиження Хреста Господнього! Сили духу, терпіння і захисту згори.",
                instructionRu = "Нести свой крест — значит не терять любви даже в трудностях. Доверьте свою главную тяжесть Христу.",
                instructionUk = "Нести свій хрест — означає не втрачати любові навіть у труднощах. Довірте свій головний тягар Христу.",
                verseRefRu = "1 Кор. 1:18",
                verseRefUk = "1 Кор. 1:18"
            )
            10 to 14 -> ChristianFeastInfo(
                title = "Покров Богородицы",
                subtitle = "Молитва о мире и защите",
                isMajorFeast = true,
                titleUk = "Покрова Богородиці",
                subtitleUk = "Молитва про мир і захист",
                greetingRu = "С Покровом! Пусть Господь укроет вас и ваших близких Своим миром и сохранит от тревог.",
                greetingUk = "З Покровою! Нехай Господь укриє вас і ваших близьких Своїм миром та береже від тривог.",
                instructionRu = "Уделите минуту молитве о защите семьи, друзей и тех, кто находится в трудных обстоятельствах.",
                instructionUk = "Приділіть хвилину молитві про захист родини, друзів і тих, хто перебуває у складних обставинах.",
                verseRefRu = "Пс. 90:1–2",
                verseRefUk = "Пс. 91:1–2"
            )
            12 to 4 -> ChristianFeastInfo(
                title = "Введение во храм",
                subtitle = "Посвящение жизни Богу",
                isMajorFeast = true,
                titleUk = "Введення у храм",
                subtitleUk = "Присвячення життя Богові",
                greetingRu = "С праздником Введения во храм! Пусть ваше сердце всегда остаётся тихим храмом молитвы.",
                greetingUk = "Зі святом Введення у храм! Нехай ваше серце завжди залишається тихим храмом молитви.",
                instructionRu = "Наведите порядок в мыслях и посвятите сегодняшнее утро не спешке, а тихому пребыванию в Божьем Слове.",
                instructionUk = "Наведіть лад у думках і присвятіть сьогоднішній ранок не поспіху, а тихому перебуванню в Божому Слові.",
                verseRefRu = "1 Кор. 3:16",
                verseRefUk = "1 Кор. 3:16"
            )
            12 to 25 -> ChristianFeastInfo(
                title = "Рождество Христово (25 дек.)",
                subtitle = "Светлый праздник Рождества",
                isMajorFeast = true,
                titleUk = "Різдво Христове",
                subtitleUk = "Світле свято Різдва",
                greetingRu = "Со светлым Рождеством Христовым! Мира, радости и Божьего благословения вашей семье.",
                greetingUk = "Зі світлим Різдвом Христовим! Миру, радості та Божого благословення вашій родині.",
                instructionRu = "Вспомните о смирении яслей в Вифлееме: настоящее величие начинается с простоты, доброты и любви.",
                instructionUk = "Згадайте про смирення ясел у Вифлеємі: справжня велич починається з простоти, доброти й любові.",
                verseRefRu = "Ин. 1:5",
                verseRefUk = "Ів. 1:5"
            )
            else -> null
        }
        if (fixed != null) return fixed

        // Movable Orthodox Easter & related feasts
        val easter = computeOrthodoxEaster(year)
        val easterDayOfYear = easter.get(Calendar.DAY_OF_YEAR)
        val currYearMatches = easter.get(Calendar.YEAR) == year
        if (currYearMatches) {
            val diff = cal.get(Calendar.DAY_OF_YEAR) - easterDayOfYear
            return when (diff) {
                -48 -> ChristianFeastInfo(
                    title = "Начало Великого поста",
                    subtitle = "Чистый понедельник — путь к Пасхе",
                    titleUk = "Початок Великого посту",
                    subtitleUk = "Чистий понеділок — шлях до Великодня",
                    greetingRu = "Благословенного начала поста! Мира в душе и духовного обновления.",
                    greetingUk = "Благословенного початку посту! Миру в душі та духовного оновлення.",
                    instructionRu = "Пусть главным постом станет отказ от раздражения и осуждения — освободите место для молитвы и милосердия.",
                    instructionUk = "Нехай головним постом стане відмова від роздратування й осуду — звільніть місце для молитви та милосердя.",
                    verseRefRu = "Ис. 58:6–7",
                    verseRefUk = "Іс. 58:6–7"
                )
                -7 -> ChristianFeastInfo(
                    title = "Вербное воскресенье",
                    subtitle = "Вход Господень в Иерусалим",
                    isMajorFeast = true,
                    titleUk = "Вербна неділя",
                    subtitleUk = "Вхід Господній до Єрусалиму",
                    greetingRu = "С Вербным воскресеньем! Пусть сердце радостно встречает Христа миром и благодарностью.",
                    greetingUk = "З Вербною неділею! Нехай серце радісно зустрічає Христа миром і вдячністю.",
                    instructionRu = "Встречайте Господа не только словами, но и постоянством любви, смирением и заботой о ближних.",
                    instructionUk = "Зустрічайте Господа не лише словами, а й постійністю любові, смиренням і турботою про ближніх.",
                    verseRefRu = "Ин. 12:13",
                    verseRefUk = "Ів. 12:13"
                )
                -2 -> ChristianFeastInfo(
                    title = "Страстная пятница",
                    subtitle = "День Крестной жертвы Христа",
                    isMajorFeast = true,
                    titleUk = "Страсна п'ятниця",
                    subtitleUk = "День Хресної жертви Христа",
                    greetingRu = "Тихой, благоговейной Страстной пятницы.",
                    greetingUk = "Тихої, благоговійної Страсної п'ятниці.",
                    instructionRu = "Проведите этот день с благодарной тишиной, размышляя о цене спасения и прощении, дарованном нам на Кресте.",
                    instructionUk = "Проведіть цей день у вдячній тиші, роздумуючи про ціну спасіння і прощення, дароване нам на Хресті.",
                    verseRefRu = "Ин. 19:30",
                    verseRefUk = "Ів. 19:30"
                )
                0 -> ChristianFeastInfo(
                    title = "Светлая Пасха",
                    subtitle = "Христос Воскресе! Праздник праздников",
                    isMajorFeast = true,
                    titleUk = "Світлий Великдень",
                    subtitleUk = "Христос Воскрес! Свято над святами",
                    greetingRu = "Христос Воскресе! С великой Пасхой — победы жизни, света и вечной надежды!",
                    greetingUk = "Христос Воскрес! З великим Великоднем — перемоги життя, світла й вічної надії!",
                    instructionRu = "Делитесь пасхальной радостью щедро: прощайте от всего сердца, звоните родным и благодарите Воскресшего Спасителя.",
                    instructionUk = "Діліться великодньою радістю щедро: прощайте від усього серця, телефонуйте рідним і дякуйте Воскреслому Спасителю.",
                    verseRefRu = "Мф. 28:6",
                    verseRefUk = "Мт. 28:6"
                )
                39 -> ChristianFeastInfo(
                    title = "Вознесение Господне",
                    subtitle = "Слава Воскресшего Спасителя",
                    isMajorFeast = true,
                    titleUk = "Вознесіння Господнє",
                    subtitleUk = "Слава Воскреслого Спасителя",
                    greetingRu = "Со светлым праздником Вознесения Господня! Пусть надежда всегда ведёт ваши мысли вверх.",
                    greetingUk = "Зі світлим святом Вознесіння Господнього! Нехай надія завжди веде ваші думки догори.",
                    instructionRu = "Помните обетование: Христос не оставил нас одних — Он всегда с нами до скончания века.",
                    instructionUk = "Пам'ятайте обітницю: Христос не залишив нас самих — Він завжди з нами до кінця віку.",
                    verseRefRu = "Мф. 28:20",
                    verseRefUk = "Мт. 28:20"
                )
                49 -> ChristianFeastInfo(
                    title = "День Святой Троицы",
                    subtitle = "Пятидесятница — сошествие Святого Духа",
                    isMajorFeast = true,
                    titleUk = "День Святої Трійці",
                    subtitleUk = "П'ятидесятниця — зішестя Святого Духа",
                    greetingRu = "С Днём Святой Троицы! Пусть Святой Дух наполнит сердце миром, любовью и мудростью.",
                    greetingUk = "З Днем Святої Трійці! Нехай Святий Дух наповнить серце миром, любов'ю та мудрістю.",
                    instructionRu = "Попросите у Бога плоды Духа на каждый день: любовь, радость, мир, долготерпение, благость и кротость.",
                    instructionUk = "Попросіть у Бога плоди Духа на кожен день: любов, радість, мир, довготерпіння, доброту й лагідність.",
                    verseRefRu = "Гал. 5:22–23",
                    verseRefUk = "Гал. 5:22–23"
                )
                else -> null
            }
        }
        return null
    }

    /**
     * Meeus's Julian algorithm converted to Gregorian calendar for Orthodox Pascha.
     */
    private fun computeOrthodoxEaster(year: Int): Calendar {
        val a = year % 4
        val b = year % 7
        val c = year % 19
        val d = (19 * c + 15) % 30
        val e = (2 * a + 4 * b - d + 34) % 7
        val month = (d + e + 114) / 31
        val day = ((d + e + 114) % 31) + 1
        // Julian -> Gregorian offset (+13 days for 1900-2099)
        val julianOffset = if (year >= 2100) 14 else 13
        return Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, julianOffset)
        }
    }
}
