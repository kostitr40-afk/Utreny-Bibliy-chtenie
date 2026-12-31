(() => {
  'use strict';

  // ===== Book catalog (matches Android EthiopianCanonCatalog.kt) =====
  const BOOKS = [
    [1, 'Бытие', 'Буття', 'OLD'], [2, 'Исход', 'Вихід', 'OLD'], [3, 'Левит', 'Левит', 'OLD'],
    [4, 'Числа', 'Числа', 'OLD'], [5, 'Второзаконие', 'Повторення Закону', 'OLD'],
    [6, 'Иисус Навин', 'Ісуса Навина', 'OLD'], [7, 'Судьи', 'Суддів', 'OLD'], [8, 'Руфь', 'Рут', 'OLD'],
    [9, '1 Царств (1 Самуила)', '1 Самуїлова', 'OLD'], [10, '2 Царств (2 Самуила)', '2 Самуїлова', 'OLD'],
    [11, '3 Царств (1 Царей)', '1 Царів', 'OLD'], [12, '4 Царств (2 Царей)', '2 Царів', 'OLD'],
    [13, '1 Паралипоменон', '1 Хронік', 'OLD'], [14, '2 Паралипоменон', '2 Хронік', 'OLD'],
    [17, '1 Ездры (Ездра)', 'Ездри', 'OLD'], [18, 'Неемия', 'Неємії', 'OLD'],
    [20, 'Товит', 'Товит', 'OLD'], [21, 'Иудифь', 'Юдита', 'OLD'], [22, 'Есфирь', 'Естер', 'OLD'],
    [23, 'Псалтирь', 'Псалми', 'OLD'], [24, 'Притчи Соломона', 'Приповісті', 'OLD'],
    [26, 'Премудрость Соломона', 'Премудрість Соломона', 'OLD'], [27, 'Екклесиаст', 'Еклезіяст', 'OLD'],
    [28, 'Песнь Песней', 'Пісня над піснями', 'OLD'], [29, 'Премудрость Сираха', 'Сирах', 'OLD'],
    [30, 'Иов', 'Йова', 'OLD'], [31, 'Исаия', 'Ісаї', 'OLD'], [32, 'Иеремия', 'Єремії', 'OLD'],
    [33, 'Плач Иеремии', 'Плач Єремії', 'OLD'], [34, 'Варух', 'Варух', 'OLD'],
    [36, 'Иезекииль', 'Єзекіїля', 'OLD'], [37, 'Даниил', 'Даниїла', 'OLD'], [38, 'Осия', 'Осії', 'OLD'],
    [39, 'Амос', 'Амоса', 'OLD'], [40, 'Михей', 'Михея', 'OLD'], [41, 'Иоиль', 'Йоїля', 'OLD'],
    [42, 'Авдий', 'Авдія', 'OLD'], [43, 'Иона', 'Йони', 'OLD'],
    [82, 'Наум', 'Наума', 'OLD'], [83, 'Аввакум', 'Авакума', 'OLD'], [84, 'Софония', 'Софонії', 'OLD'],
    [85, 'Аггей', 'Аггея', 'OLD'], [86, 'Захария', 'Захарії', 'OLD'], [87, 'Малахия', 'Малахії', 'OLD'],
    [88, 'Молитва Манассии', 'Молитва Манасії', 'OLD'], [89, 'Послание Иеремии', 'Послання Єремії', 'OLD'],
    [90, '2 Ездры', '2 Ездри', 'OLD'], [19, '3 Ездры', '3 Ездри', 'OLD'],
    [91, '1 Маккавейская', '1 Макавеїв', 'OLD'], [92, '2 Маккавейская', '2 Макавеїв', 'OLD'], [93, '3 Маккавейская', '3 Макавеїв', 'OLD'],
    [47, 'Евангелие от Матфея', 'Від Матвія', 'NEW'], [48, 'Евангелие от Марка', 'Від Марка', 'NEW'],
    [49, 'Евангелие от Луки', 'Від Луки', 'NEW'], [50, 'Евангелие от Иоанна', 'Від Івана', 'NEW'],
    [51, 'Деяния Апостолов', 'Дії Апостолів', 'NEW'], [52, 'К Римлянам', 'До Римлян', 'NEW'],
    [53, '1 Коринфянам', '1 до Коринтян', 'NEW'], [54, '2 Коринфянам', '2 до Коринтян', 'NEW'],
    [55, 'К Галатам', 'До Галатів', 'NEW'], [56, 'К Ефесянам', 'До Ефесян', 'NEW'],
    [57, 'К Филиппийцам', "До Филип'ян", 'NEW'], [58, 'К Колоссянам', 'До Колосян', 'NEW'],
    [59, '1 Фессалоникийцам', '1 до Солунян', 'NEW'], [60, '2 Фессалоникийцам', '2 до Солунян', 'NEW'],
    [61, '1 Тимофею', '1 до Тимофія', 'NEW'], [62, '2 Тимофею', '2 до Тимофія', 'NEW'],
    [63, 'К Титу', 'До Тита', 'NEW'], [64, 'К Филимону', 'До Филимона', 'NEW'],
    [65, 'К Евреям', 'До Євреїв', 'NEW'], [66, '1 Петра', '1 Петра', 'NEW'],
    [67, '2 Петра', '2 Петра', 'NEW'], [68, '1 Иоанна', '1 Івана', 'NEW'],
    [69, '2 Иоанна', '2 Івана', 'NEW'], [70, '3 Иоанна', '3 Івана', 'NEW'],
    [71, 'Иакова', 'Якова', 'NEW'], [72, 'Иуды', 'Юди', 'NEW'],
    [73, 'Откровение Иоанна', "Об'явлення Івана", 'NEW']
  ];
  const BOOK_MAP = new Map(BOOKS.map((b) => [b[0], { num: b[0], ru: b[1], uk: b[2], testament: b[3] }]));

  // ===== Verified Christian radio presets (HTTPS first for iPhone Safari compatibility) =====
  const RADIO_PRESETS = [
    { id: 'grad', title: 'Радио «Град Петров»', sub: 'Христианское радио • HTTPS', url: 'https://stream.grad-petrov.ru:8094/aac', badge: 'РАДИО' },
    { id: 'afr_music', title: 'Ancient Faith Music', sub: 'Православные хоры и песнопения • HTTPS', url: 'https://ancientfaith.streamguys1.com/music', badge: 'ХОР' },
    { id: 'afr_talk', title: 'Ancient Faith Talk', sub: 'Проповеди и Писание (EN) • HTTPS', url: 'https://ancientfaith.streamguys1.com/talk', badge: 'СЛОВО' },
    { id: 'vera', title: 'Радио ВЕРА', sub: 'Православное радио • тихая музыка и слово', url: 'http://radiovera.hostingradio.ru:8007/radiovera_128', badge: 'HTTP' },
    { id: 'radonezh', title: 'Радио «Радонеж»', sub: 'Духовные беседы и песнопения', url: 'http://icecast.radonezh.cdnvideo.ru:8000/rad128', badge: 'HTTP' },
    { id: 'zradio', title: 'ZRadio Christian Worship', sub: 'Христианское прославление', url: 'http://ice1.zradio.org:80/c/high.mp3', badge: 'HTTP' }
  ];

  // ===== Curated morning promises (matches DailyDevotionalSeed.kt) =====
  const PROMISES = [
    [33, 3, 23, 'Плач Иеремии 3:22–23', 'Плач Єремії 3:22–23', 'Милосердие Господа обновляется каждое утро; велика верность Твоя!', 'Начни это утро с благодарности: вчерашние ошибки не определяют сегодняшний день.'],
    [23, 22, 1, 'Псалом 22:1–2', 'Псалом 22:1–2', 'Господь — Пастырь мой; я ни в чём не буду нуждаться. Он водит меня к водам тихим.', 'Позволь Господу вести темп твоего утра — не в суете, а в покое.'],
    [31, 40, 31, 'Исаия 40:31', 'Ісаї 40:31', 'Надеющиеся на Господа обновятся в силе: поднимут крылья, как орлы.', 'Ожидание в молитве — источник свежих сил.'],
    [57, 4, 19, 'Филиппийцам 4:19', "Филип'ян 4:19", 'Бог мой да восполнит всякую нужду вашу, по богатству Своему в славе, Христом Иисусом.', 'Принеси свои сегодняшние заботы Отцу.'],
    [24, 3, 5, 'Притчи 3:5–6', 'Приповісті 3:5–6', 'Надейся на Господа всем сердцем твоим... и Он направит стези твои.', 'Один верный шаг в доверии сегодня ценнее тревожных планов.'],
    [23, 90, 11, 'Псалом 90:11', 'Псалом 90:11', 'Ибо Ангелам Своим заповедает о тебе — охранять тебя на всех путях твоих.', 'Выходи из дома с миром: ты не одинок.'],
    [52, 8, 28, 'Римлянам 8:28', 'Римлян 8:28', 'Любящим Бога, призванным по Его изволению, всё содействует ко благу.', 'Даже сложное сегодня может стать почвой для роста.'],
    [50, 14, 27, 'Иоанна 14:27', 'Івана 14:27', 'Мир оставляю вам, мир Мой даю вам... Да не смущается сердце ваше.', 'Мир Христов хранит сердце изнутри.'],
    [23, 45, 6, 'Псалом 45:6', 'Псалом 45:6', 'Бог посреди его; он не поколеблется: Бог поможет ему с раннего утра.', 'Господь готов поддержать тебя с самого утра.'],
    [47, 6, 33, 'Матфея 6:33', 'Матвія 6:33', 'Ищите же прежде Царства Божия и правды Его, и это всё приложится вам.', 'Поставь встречу с Богом на первое место.']
  ];

  const I18N = {
    ru: {
      tabMorning: 'Утро', tabBible: 'Библия', tabMusic: 'Музыка', tabSettings: 'Ещё',
      greeting: 'Слава Богу\nза новое утро', dayPrefix: 'День',
      continueReading: 'Продолжить чтение', offlinePadShort: 'Тихий фон', radioShort: 'Радио', ownMusicShort: 'Свои песни',
      prayerTitle: 'Утренняя молитва',
      prayerText: 'Господи, благодарю Тебя за новое утро, за жизнь и Твою милость. Благослови этот день, направь мои шаги, дай мир моему сердцу и мудрость для добрых дел. Аминь.',
      promiseTitle: 'Обетование дня', openInBible: 'В Библии', listen: 'Слушать', stop: 'Остановить',
      search: 'Поиск', bookmarks: 'Закладки', font: 'Шрифт',
      prevChapter: 'Пред.', nextChapter: 'След.', readDoneShort: 'Прочитано',
      chapterWord: 'Глава', selectBook: 'Выбрать книгу',
      booksTitle: 'Книги Библии', allBooks: 'Все', oldTest: 'Ветхий', newTest: 'Новый',
      searchTitle: 'Поиск по Библии', searchPlaceholder: 'Например: свет, Пастырь, утро...',
      fontSettingsTitle: 'Удобство чтения', fontBook: 'Книжный', fontSimple: 'Простой',
      textSize: 'Размер текста', lineHeight: 'Расстояние между строками',
      musicDefaultTitle: 'Музыка прославления', musicDefaultHint: 'Нажмите, чтобы включить',
      radioHeader: 'Христианское радио (нужен интернет)',
      radioHttpsHint: 'Первые три станции лучше всего работают на iPhone. «Тихий фон» работает всегда — даже без интернета.',
      radioConnecting: 'Подключаюсь к радио...',
      radioFailed: 'Радио не ответило (или Safari заблокировал HTTP) — включён тихий фон.',
      retry: 'Попробовать снова',
      langTitle: 'Язык меню и Библии', themeTitle: 'Тема оформления', themeDark: 'Тёмная', themeLight: 'Светлая',
      bibleStatusTitle: 'Полные офлайн-Библии',
      chooseBibleFile: 'Выбрать файл Библии (.tsv)',
      localFileHint: 'Если вы открыли файл прямо с телефона, выберите файл Библии (.tsv) из этой же папки один раз — он сохранится навсегда:',
      loadingBible: 'Загрузка полной Библии...',
      iphoneTipTitle: 'Как поставить на экран iPhone',
      iphoneTipBody: 'Откройте эту страницу в Safari → нажмите «Поделиться» (квадрат со стрелкой вверх) → «На экран «Домой»».',
      step1: 'Откройте эту страницу в браузере Safari.',
      step2: 'Нажмите «Поделиться» (квадрат со стрелкой вверх внизу экрана).',
      step3: 'Выберите «На экран «Домой»» → «Добавить».',
      emptyBookmarks: 'Закладок пока нет. Нажмите на значок 🔖 рядом с любым стихом.',
      padTitle: 'Рассветный аккорд (офлайн)', padSub: 'Тихий фон для молитвы • без интернета',
      readyBooksSuffix: 'книг'
    },
    uk: {
      tabMorning: 'Ранок', tabBible: 'Біблія', tabMusic: 'Музика', tabSettings: 'Ще',
      greeting: 'Слава Богу\nза новий ранок', dayPrefix: 'День',
      continueReading: 'Продовжити читання', offlinePadShort: 'Тихий фон', radioShort: 'Радіо', ownMusicShort: 'Свої пісні',
      prayerTitle: 'Ранкова молитва',
      prayerText: 'Господи, дякую Тобі за новий ранок, за життя і Твою милість. Благослови цей день, направ мої кроки, дай мир моєму серцю і мудрість для добрих справ. Амінь.',
      promiseTitle: 'Обітниця дня', openInBible: 'У Біблії', listen: 'Слухати', stop: 'Зупинити',
      search: 'Пошук', bookmarks: 'Закладки', font: 'Шрифт',
      prevChapter: 'Попер.', nextChapter: 'Наст.', readDoneShort: 'Прочитано',
      chapterWord: 'Розділ', selectBook: 'Обрати книгу',
      booksTitle: 'Книги Біблії', allBooks: 'Усі', oldTest: 'Старий', newTest: 'Новий',
      searchTitle: 'Пошук по Біблії', searchPlaceholder: 'Наприклад: світло, Пастир, ранок...',
      fontSettingsTitle: 'Зручність читання', fontBook: 'Книжковий', fontSimple: 'Простий',
      textSize: 'Розмір тексту', lineHeight: 'Відстань між рядками',
      musicDefaultTitle: 'Музика прославлення', musicDefaultHint: 'Натисніть, щоб увімкнути',
      radioHeader: 'Християнське радіо (потрібен інтернет)',
      radioHttpsHint: 'Перші три станції найкраще працюють на iPhone. «Тихий фон» працює завжди — навіть без інтернету.',
      radioConnecting: 'Підключаюся до радіо...',
      radioFailed: 'Радіо не відповіло — увімкнено тихий фон.',
      retry: 'Спробувати знову',
      langTitle: 'Мова меню та Біблії', themeTitle: 'Тема оформлення', themeDark: 'Темна', themeLight: 'Світла',
      bibleStatusTitle: 'Повні офлайн-Біблії',
      chooseBibleFile: 'Обрати файл Біблії (.tsv)',
      localFileHint: 'Якщо ви відкрили файл прямо з телефона, оберіть файл Біблії (.tsv) із цієї ж папки один раз — він збережеться назавжди:',
      loadingBible: 'Завантаження повної Біблії...',
      iphoneTipTitle: 'Як поставити на екран iPhone',
      iphoneTipBody: 'Відкрийте цю сторінку в Safari → натисніть «Поділитися» → «На початковий екран».',
      step1: 'Відкрийте цю сторінку в браузері Safari.',
      step2: 'Натисніть «Поділитися» (квадрат зі стрілкою вгору внизу екрана).',
      step3: 'Оберіть «На початковий екран» → «Додати».',
      emptyBookmarks: 'Закладок поки немає. Натисніть значок 🔖 поруч із будь-яким віршем.',
      padTitle: 'Світанковий акорд (офлайн)', padSub: 'Тихий фон для молитви • без інтернету',
      readyBooksSuffix: 'книг'
    }
  };

  // ===== State =====
  const PREFS_KEY = 'mb_web_prefs_v1';
  const defaultPrefs = {
    lang: 'ru',
    theme: 'dark',
    fontStyle: 'serif',
    fontSize: 20,
    lineHeight: 1.6,
    book: 23,
    chapter: 22,
    volume: 0.75,
    bookmarks: [],
    readChapters: []
  };
  let prefs = { ...defaultPrefs, ...safeJsonParse(localStorage.getItem(PREFS_KEY)) };
  let activeTab = 'morning';
  let bibleCache = { ru: null, uk: null }; // Map<book, Map<ch, Array<[verse, text]>>>
  let testamentFilter = 'ALL';
  let pickerSelectedBook = null;
  let lastRadio = null;

  // Audio state
  const audioEl = document.getElementById('audio-player');
  let padCtx = null;
  let padMaster = null;
  let padActive = false;
  let mode = 'idle'; // 'idle' | 'pad' | 'radio' | 'local'
  let isBuffering = false;
  let localObjectUrl = null;

  // Speech state
  let speaking = false;
  let speechQueue = [];
  let speechIdx = 0;

  function safeJsonParse(raw) {
    try { return raw ? JSON.parse(raw) : {}; } catch { return {}; }
  }
  function savePrefs() {
    localStorage.setItem(PREFS_KEY, JSON.stringify(prefs));
  }
  function t(key) {
    return (I18N[prefs.lang] && I18N[prefs.lang][key]) || I18N.ru[key] || key;
  }
  function bookName(num) {
    const info = BOOK_MAP.get(num);
    if (!info) return `Книга ${num}`;
    return prefs.lang === 'uk' ? info.uk : info.ru;
  }
  function getDayOfYear() {
    const now = new Date();
    const start = new Date(now.getFullYear(), 0, 0);
    return Math.floor((now - start) / 86400000);
  }

  // ===== IndexedDB for offline full Bible caching =====
  function openDb() {
    return new Promise((resolve, reject) => {
      const req = indexedDB.open('morning_bible_web_db', 1);
      req.onupgradeneeded = () => {
        if (!req.result.objectStoreNames.contains('bibles')) {
          req.result.createObjectStore('bibles');
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }
  async function idbGet(key) {
    try {
      const db = await openDb();
      return await new Promise((res, rej) => {
        const tx = db.transaction('bibles', 'readonly');
        const r = tx.objectStore('bibles').get(key);
        r.onsuccess = () => res(r.result || null);
        r.onerror = () => rej(r.error);
      });
    } catch { return null; }
  }
  async function idbSet(key, val) {
    try {
      const db = await openDb();
      await new Promise((res, rej) => {
        const tx = db.transaction('bibles', 'readwrite');
        const r = tx.objectStore('bibles').put(val, key);
        r.onsuccess = () => res();
        r.onerror = () => rej(r.error);
      });
    } catch {}
  }

  function parseTsv(tsvText) {
    const byBook = new Map();
    let count = 0;
    const lines = tsvText.split(/\r?\n/);
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      if (!line) continue;
      const p1 = line.indexOf('\t');
      if (p1 < 0) continue;
      const p2 = line.indexOf('\t', p1 + 1);
      if (p2 < 0) continue;
      const p3 = line.indexOf('\t', p2 + 1);
      if (p3 < 0) continue;
      const b = parseInt(line.slice(0, p1), 10);
      const c = parseInt(line.slice(p1 + 1, p2), 10);
      const v = parseInt(line.slice(p2 + 1, p3), 10);
      const text = line.slice(p3 + 1).trim();
      if (!b || !c || !v || !text) continue;
      let chMap = byBook.get(b);
      if (!chMap) { chMap = new Map(); byBook.set(b, chMap); }
      let arr = chMap.get(c);
      if (!arr) { arr = []; chMap.set(c, arr); }
      arr.push([v, text]);
      count++;
    }
    return { byBook, bookCount: byBook.size, verseCount: count };
  }

  async function ensureBibleLoaded(lang) {
    if (bibleCache[lang]) return bibleCache[lang];
    const banner = document.getElementById('bible-load-banner');
    const title = document.getElementById('bible-load-title');
    const desc = document.getElementById('bible-load-desc');
    const fallback = document.getElementById('bible-file-fallback');
    banner.classList.remove('hidden');
    fallback.classList.add('hidden');
    title.textContent = t('loadingBible');
    desc.textContent = lang.toUpperCase();

    // 1. Try IndexedDB first (instant, 100% offline)
    const cachedTsv = await idbGet(`tsv_${lang}`);
    if (cachedTsv) {
      bibleCache[lang] = parseTsv(cachedTsv);
      banner.classList.add('hidden');
      updateSettingsBibleStatus();
      return bibleCache[lang];
    }

    // 2. Try fetching ./data/bible_{lang}_full.tsv (works on GitHub Pages / HTTPS)
    const url = `./data/bible_${lang}_full.tsv`;
    try {
      const resp = await fetch(url);
      if (!resp.ok) throw new Error('HTTP ' + resp.status);
      const text = await resp.text();
      if (text.length < 50000) throw new Error('Empty TSV');
      await idbSet(`tsv_${lang}`, text);
      bibleCache[lang] = parseTsv(text);
      banner.classList.add('hidden');
      updateSettingsBibleStatus();
      return bibleCache[lang];
    } catch {
      // 3. Fallback: friendly file picker for local ZIP opening
      title.textContent = t('bibleStatusTitle');
      desc.textContent = '';
      fallback.classList.remove('hidden');
      updateSettingsBibleStatus();
      return null;
    }
  }

  async function handlePickedBibleFile(file) {
    if (!file) return;
    let text = '';
    if (file.name.endsWith('.gz') && 'DecompressionStream' in window) {
      const ds = new DecompressionStream('gzip');
      const stream = file.stream().pipeThrough(ds);
      text = await new Response(stream).text();
    } else {
      text = await file.text();
    }
    const targetLang = file.name.toLowerCase().includes('uk') ? 'uk' : (file.name.toLowerCase().includes('ru') ? 'ru' : prefs.lang);
    await idbSet(`tsv_${targetLang}`, text);
    bibleCache[targetLang] = parseTsv(text);
    if (targetLang !== prefs.lang) {
      prefs.lang = targetLang;
      savePrefs();
      applyLanguageAndTheme();
    }
    document.getElementById('bible-load-banner').classList.add('hidden');
    updateSettingsBibleStatus();
    renderReader();
  }

  function updateSettingsBibleStatus() {
    const el = document.getElementById('settings-bible-status');
    const ru = bibleCache.ru ? `RU: ${bibleCache.ru.bookCount} книг, ${bibleCache.ru.verseCount}` : 'RU: не загружена';
    const uk = bibleCache.uk ? `UK: ${bibleCache.uk.bookCount} книг, ${bibleCache.uk.verseCount}` : 'UK: не завантажена';
    el.textContent = `${ru} • ${uk}`;
  }

  // ===== UI Language & Theme =====
  function applyLanguageAndTheme() {
    document.body.classList.toggle('theme-light', prefs.theme === 'light');
    document.body.classList.toggle('theme-dark', prefs.theme !== 'light');
    document.documentElement.lang = prefs.lang;
    document.documentElement.style.setProperty('--reader-font', prefs.fontStyle === 'serif' ? 'Georgia, "Times New Roman", serif' : '-apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif');
    document.documentElement.style.setProperty('--reader-size', `${prefs.fontSize}px`);
    document.documentElement.style.setProperty('--reader-lh', String(prefs.lineHeight));

    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const k = el.getAttribute('data-i18n');
      if (k) el.textContent = t(k);
    });
    document.getElementById('hero-greeting').innerHTML = t('greeting').replace('\n', '<br/>');
    document.getElementById('prayer-text').textContent = t('prayerText');
    document.getElementById('input-verse-search').placeholder = t('searchPlaceholder');

    document.getElementById('btn-lang-ru').classList.toggle('active', prefs.lang === 'ru');
    document.getElementById('btn-lang-uk').classList.toggle('active', prefs.lang === 'uk');
    document.getElementById('btn-theme-dark').classList.toggle('active', prefs.theme !== 'light');
    document.getElementById('btn-theme-light').classList.toggle('active', prefs.theme === 'light');
    document.getElementById('btn-font-serif').classList.toggle('active', prefs.fontStyle === 'serif');
    document.getElementById('btn-font-sans').classList.toggle('active', prefs.fontStyle === 'sans');
    document.getElementById('input-font-size').value = prefs.fontSize;
    document.getElementById('font-size-val').textContent = String(prefs.fontSize);
    document.getElementById('input-line-height').value = Math.round(prefs.lineHeight * 10);
    document.getElementById('line-height-val').textContent = prefs.lineHeight.toFixed(1);

    renderMorning();
    renderReader();
    renderRadioList();
    updateSettingsBibleStatus();
  }

  function switchTab(tab) {
    activeTab = tab;
    document.querySelectorAll('.view').forEach((v) => v.classList.remove('active'));
    document.getElementById(`view-${tab}`).classList.add('active');
    document.querySelectorAll('.nav-btn').forEach((b) => b.classList.toggle('active', b.dataset.tab === tab));
    if (tab === 'bible') {
      ensureBibleLoaded(prefs.lang).then(() => renderReader());
    }
  }

  // ===== Morning Screen =====
  function renderMorning() {
    const doy = getDayOfYear();
    document.getElementById('hero-day-badge').textContent = `${t('dayPrefix')} ${doy} / 366`;
    const fmt = new Intl.DateTimeFormat(prefs.lang === 'uk' ? 'uk-UA' : 'ru-RU', { weekday: 'long', day: 'numeric', month: 'long' });
    const dStr = fmt.format(new Date());
    document.getElementById('hero-date').textContent = dStr.charAt(0).toUpperCase() + dStr.slice(1);

    const p = PROMISES[doy % PROMISES.length];
    document.getElementById('promise-ref').textContent = prefs.lang === 'uk' ? p[4] : p[3];
    document.getElementById('promise-text').textContent = `«${p[5]}»`;
    document.getElementById('promise-sub').textContent = p[6];
  }

  // ===== Bible Reader =====
  function renderReader() {
    const data = bibleCache[prefs.lang];
    const bName = bookName(prefs.book);
    document.getElementById('reader-book-title').textContent = `${bName} • ${t('chapterWord')} ${prefs.chapter}`;
    document.getElementById('reader-book-meta').textContent = data
      ? `${prefs.lang.toUpperCase()} • ${data.bookCount} ${t('readyBooksSuffix')} • ${t('selectBook')}`
      : `${prefs.lang.toUpperCase()} • ${t('selectBook')}`;

    const chipsEl = document.getElementById('chapter-chips');
    const versesEl = document.getElementById('bible-verses-container');
    chipsEl.innerHTML = '';
    versesEl.innerHTML = '';

    if (!data) return;
    let chMap = data.byBook.get(prefs.book);
    if (!chMap) {
      prefs.book = 23;
      prefs.chapter = 23;
      chMap = data.byBook.get(23) || data.byBook.values().next().value;
      savePrefs();
    }
    const chapters = Array.from(chMap.keys()).sort((a, b) => a - b);
    if (!chMap.has(prefs.chapter)) {
      prefs.chapter = chapters[0] || 1;
      savePrefs();
    }

    const readSet = new Set(prefs.readChapters);
    chapters.forEach((ch) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      const key = `${prefs.book}:${ch}`;
      btn.className = 'ch-chip' + (ch === prefs.chapter ? ' active' : (readSet.has(key) ? ' read' : ''));
      btn.textContent = `${ch}`;
      btn.onclick = () => {
        stopSpeech();
        prefs.chapter = ch;
        savePrefs();
        renderReader();
        window.scrollTo({ top: 0, behavior: 'instant' });
      };
      chipsEl.appendChild(btn);
    });

    const head = document.createElement('div');
    head.className = 'chapter-heading';
    head.innerHTML = `<h2>${escapeHtml(bName)} ${prefs.chapter}</h2>`;
    versesEl.appendChild(head);

    const bmSet = new Set(prefs.bookmarks.map((bm) => `${bm.b}:${bm.c}:${bm.v}`));
    const verses = chMap.get(prefs.chapter) || [];
    verses.forEach(([vNum, vText]) => {
      const row = document.createElement('div');
      row.className = 'verse-row';
      row.dataset.verse = String(vNum);
      const body = document.createElement('div');
      body.className = 'verse-body';
      body.innerHTML = `<span class="verse-num">${vNum}</span>${escapeHtml(vText)}`;
      const bmBtn = document.createElement('button');
      bmBtn.type = 'button';
      const saved = bmSet.has(`${prefs.book}:${prefs.chapter}:${vNum}`);
      bmBtn.className = 'verse-bm' + (saved ? ' saved' : '');
      bmBtn.textContent = saved ? '★' : '☆';
      bmBtn.setAttribute('aria-label', 'Закладка');
      bmBtn.onclick = () => toggleBookmark(prefs.book, prefs.chapter, vNum, bName, vText);
      row.appendChild(body);
      row.appendChild(bmBtn);
      versesEl.appendChild(row);
    });

    const curRead = readSet.has(`${prefs.book}:${prefs.chapter}`);
    const markBtn = document.getElementById('btn-mark-read');
    markBtn.classList.toggle('primary', curRead);
    markBtn.classList.toggle('tonal', !curRead);
  }

  function toggleBookmark(b, c, v, name, text) {
    const idx = prefs.bookmarks.findIndex((x) => x.b === b && x.c === c && x.v === v);
    if (idx >= 0) prefs.bookmarks.splice(idx, 1);
    else prefs.bookmarks.unshift({ b, c, v, name, text: text.slice(0, 140) });
    savePrefs();
    renderReader();
  }

  function stepChapter(delta) {
    const data = bibleCache[prefs.lang];
    if (!data) return;
    const chMap = data.byBook.get(prefs.book);
    if (!chMap) return;
    const chapters = Array.from(chMap.keys()).sort((a, b) => a - b);
    const idx = chapters.indexOf(prefs.chapter);
    if (idx + delta >= 0 && idx + delta < chapters.length) {
      stopSpeech();
      prefs.chapter = chapters[idx + delta];
      savePrefs();
      renderReader();
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  }

  function openScripture(book, chapter) {
    stopSpeech();
    prefs.book = book;
    prefs.chapter = chapter;
    savePrefs();
    switchTab('bible');
    window.scrollTo({ top: 0, behavior: 'instant' });
  }

  // ===== Book & Chapter Picker Modal =====
  function openBookModal() {
    pickerSelectedBook = null;
    document.getElementById('modal-books').classList.remove('hidden');
    renderBookPicker();
  }
  function renderBookPicker() {
    const data = bibleCache[prefs.lang];
    const titleEl = document.getElementById('modal-books-title');
    const backBtn = document.getElementById('btn-books-back');
    const filterWrap = document.getElementById('books-filter-wrap');
    const listEl = document.getElementById('books-list');
    const gridEl = document.getElementById('chapters-grid');

    if (pickerSelectedBook == null) {
      titleEl.textContent = t('booksTitle');
      backBtn.classList.add('hidden');
      filterWrap.classList.remove('hidden');
      gridEl.classList.add('hidden');
      const q = document.getElementById('input-book-filter').value.trim().toLowerCase();
      listEl.innerHTML = '';
      BOOKS.filter((b) => {
        if (data && !data.byBook.has(b[0])) return false;
        if (testamentFilter !== 'ALL' && b[3] !== testamentFilter) return false;
        const name = prefs.lang === 'uk' ? b[2] : b[1];
        return !q || name.toLowerCase().includes(q);
      }).forEach((b) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'book-row' + (b[0] === prefs.book ? ' current' : '');
        const count = data && data.byBook.get(b[0]) ? data.byBook.get(b[0]).size : '';
        btn.innerHTML = `<span>${escapeHtml(prefs.lang === 'uk' ? b[2] : b[1])}</span><span class="muted small">${count}</span>`;
        btn.onclick = () => {
          pickerSelectedBook = b[0];
          renderBookPicker();
        };
        listEl.appendChild(btn);
      });
    } else {
      titleEl.textContent = bookName(pickerSelectedBook);
      backBtn.classList.remove('hidden');
      filterWrap.classList.add('hidden');
      gridEl.classList.remove('hidden');
      gridEl.innerHTML = '';
      const chMap = data && data.byBook.get(pickerSelectedBook);
      const chapters = chMap ? Array.from(chMap.keys()).sort((a, b) => a - b) : [1];
      const readSet = new Set(prefs.readChapters);
      chapters.forEach((ch) => {
        const cell = document.createElement('button');
        cell.type = 'button';
        const isCurrent = pickerSelectedBook === prefs.book && ch === prefs.chapter;
        const isRead = readSet.has(`${pickerSelectedBook}:${ch}`);
        cell.className = 'ch-cell' + (isCurrent ? ' current' : (isRead ? ' read' : ''));
        cell.textContent = String(ch);
        cell.onclick = () => {
          document.getElementById('modal-books').classList.add('hidden');
          openScripture(pickerSelectedBook, ch);
        };
        gridEl.appendChild(cell);
      });
    }
  }

  // ===== Search & Bookmarks Modals =====
  function runBibleSearch(q) {
    const out = document.getElementById('search-results');
    out.innerHTML = '';
    const data = bibleCache[prefs.lang];
    const query = q.trim().toLowerCase();
    if (!data || query.length < 2) return;
    let found = 0;
    for (const [bNum, chMap] of data.byBook.entries()) {
      for (const [chNum, verses] of chMap.entries()) {
        for (const [vNum, text] of verses) {
          if (text.toLowerCase().includes(query)) {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'book-row';
            btn.style.flexDirection = 'column';
            btn.style.alignItems = 'flex-start';
            btn.innerHTML = `<strong class="gold-text">${escapeHtml(bookName(bNum))} ${chNum}:${vNum}</strong><span class="small muted">${escapeHtml(text.slice(0, 140))}</span>`;
            btn.onclick = () => {
              document.getElementById('modal-search').classList.add('hidden');
              openScripture(bNum, chNum);
            };
            out.appendChild(btn);
            if (++found >= 60) return;
          }
        }
      }
    }
  }

  function renderBookmarksModal() {
    const out = document.getElementById('bookmarks-list');
    out.innerHTML = '';
    if (!prefs.bookmarks.length) {
      out.innerHTML = `<p class="muted center-text">${escapeHtml(t('emptyBookmarks'))}</p>`;
      return;
    }
    prefs.bookmarks.forEach((bm, idx) => {
      const row = document.createElement('div');
      row.className = 'track-row';
      row.innerHTML = `<div class="track-info"><strong class="gold-text">${escapeHtml(bm.name)} ${bm.c}:${bm.v}</strong><small>${escapeHtml(bm.text)}</small></div>`;
      row.onclick = () => {
        document.getElementById('modal-bookmarks').classList.add('hidden');
        openScripture(bm.b, bm.c);
      };
      const del = document.createElement('button');
      del.type = 'button';
      del.className = 'icon-btn';
      del.textContent = '✕';
      del.onclick = (e) => {
        e.stopPropagation();
        prefs.bookmarks.splice(idx, 1);
        savePrefs();
        renderBookmarksModal();
        renderReader();
      };
      row.appendChild(del);
      out.appendChild(row);
    });
  }

  // ===== Offline Dawn Chord (Web Audio API — works 100% offline on iPhone!) =====
  function startOfflinePad() {
    stopRadioElement();
    mode = 'pad';
    isBuffering = false;
    hideMusicError();
    try {
      if (!padCtx) {
        const AC = window.AudioContext || window.webkitAudioContext;
        padCtx = new AC();
        padMaster = padCtx.createGain();
        padMaster.gain.value = 0;
        const filter = padCtx.createBiquadFilter();
        filter.type = 'lowpass';
        filter.frequency.value = 520;
        padMaster.connect(filter);
        filter.connect(padCtx.destination);
        // Warm Fmaj9-like prayer chord
        [174.61, 220.0, 261.63, 329.63].forEach((freq, i) => {
          const osc = padCtx.createOscillator();
          osc.type = i % 2 === 0 ? 'sine' : 'triangle';
          osc.frequency.value = freq;
          const g = padCtx.createGain();
          g.gain.value = i === 0 ? 0.22 : 0.11;
          osc.connect(g);
          g.connect(padMaster);
          osc.start();
        });
      }
      if (padCtx.state === 'suspended') padCtx.resume();
      padMaster.gain.setTargetAtTime(prefs.volume * 0.45, padCtx.currentTime, 0.35);
      padActive = true;
    } catch {
      showMusicError(t('radioFailed'), false);
    }
    updateMusicUi(t('padTitle'), t('padSub'), true);
  }
  function stopOfflinePad() {
    padActive = false;
    if (padMaster && padCtx) {
      padMaster.gain.setTargetAtTime(0, padCtx.currentTime, 0.15);
    }
  }

  function stopRadioElement() {
    audioEl.pause();
    audioEl.removeAttribute('src');
    audioEl.load();
  }

  function playRadio(preset) {
    stopOfflinePad();
    lastRadio = preset;
    mode = 'radio';
    isBuffering = true;
    hideMusicError();
    updateMusicUi(preset.title, t('radioConnecting'), false);
    audioEl.volume = prefs.volume;
    audioEl.src = preset.url;
    audioEl.play().catch(() => {
      isBuffering = false;
      startOfflinePad();
      showMusicError(t('radioFailed'), true);
    });
  }

  function playLocalAudioFile(file) {
    if (!file) return;
    stopOfflinePad();
    if (localObjectUrl) URL.revokeObjectURL(localObjectUrl);
    localObjectUrl = URL.createObjectURL(file);
    mode = 'local';
    isBuffering = false;
    hideMusicError();
    audioEl.volume = prefs.volume;
    audioEl.src = localObjectUrl;
    audioEl.play().catch(() => {});
    updateMusicUi(file.name.replace(/\.[^.]+$/, ''), t('ownMusicShort'), true);
  }

  function stopAllAudio() {
    stopOfflinePad();
    stopRadioElement();
    mode = 'idle';
    isBuffering = false;
    hideMusicError();
    updateMusicUi(t('musicDefaultTitle'), t('musicDefaultHint'), false);
  }

  function showMusicError(msg, canRetry) {
    document.getElementById('music-error-box').classList.remove('hidden');
    document.getElementById('music-error-text').textContent = msg;
    document.getElementById('btn-music-retry').classList.toggle('hidden', !canRetry);
  }
  function hideMusicError() {
    document.getElementById('music-error-box').classList.add('hidden');
  }
  function updateMusicUi(title, sub, playing) {
    document.getElementById('music-now-title').textContent = title;
    document.getElementById('music-now-sub').textContent = sub;
    const playBtn = document.getElementById('btn-music-main-play');
    playBtn.textContent = isBuffering ? '⋯' : (playing ? '⏸' : '▶');
    playBtn.classList.toggle('playing', playing);
    document.getElementById('btn-quick-pad').classList.toggle('active', mode === 'pad' && padActive);
    document.getElementById('btn-quick-radio').classList.toggle('active', mode === 'radio' && playing);
    renderRadioList();
  }

  audioEl.addEventListener('playing', () => {
    isBuffering = false;
    if (mode === 'radio' && lastRadio) {
      updateMusicUi(lastRadio.title, lastRadio.sub, true);
    } else if (mode === 'local') {
      updateMusicUi(document.getElementById('music-now-title').textContent, t('ownMusicShort'), true);
    }
  });
  audioEl.addEventListener('waiting', () => {
    if (mode === 'radio' && lastRadio) {
      isBuffering = true;
      updateMusicUi(lastRadio.title, t('radioConnecting'), false);
    }
  });
  audioEl.addEventListener('error', () => {
    if (mode === 'radio') {
      isBuffering = false;
      startOfflinePad();
      showMusicError(t('radioFailed'), true);
    }
  });

  function renderRadioList() {
    const list = document.getElementById('radio-list');
    list.innerHTML = '';
    RADIO_PRESETS.forEach((p) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      const active = mode === 'radio' && lastRadio && lastRadio.id === p.id;
      btn.className = 'track-row' + (active ? ' active' : '');
      btn.innerHTML = `<span>▶</span><div class="track-info"><strong>${escapeHtml(p.title)}</strong><small>${escapeHtml(p.sub)}</small></div><span class="pill gold">${p.badge}</span>`;
      btn.onclick = () => playRadio(p);
      list.appendChild(btn);
    });
  }

  // ===== SpeechSynthesis Read Aloud =====
  function stopSpeech() {
    speaking = false;
    speechQueue = [];
    if ('speechSynthesis' in window) window.speechSynthesis.cancel();
    document.getElementById('btn-reader-listen').classList.remove('active');
    document.getElementById('btn-reader-listen').querySelector('small').textContent = t('listen');
    document.querySelectorAll('.verse-row.speaking').forEach((el) => el.classList.remove('speaking'));
  }
  function speakSingleText(text) {
    if (!('speechSynthesis' in window)) return;
    stopSpeech();
    const u = new SpeechSynthesisUtterance(text);
    u.lang = prefs.lang === 'uk' ? 'uk-UA' : 'ru-RU';
    u.rate = 0.95;
    window.speechSynthesis.speak(u);
  }
  function readChapterAloud() {
    if (speaking) { stopSpeech(); return; }
    if (!('speechSynthesis' in window)) return;
    const data = bibleCache[prefs.lang];
    const verses = data && data.byBook.get(prefs.book) && data.byBook.get(prefs.book).get(prefs.chapter);
    if (!verses || !verses.length) return;
    speaking = true;
    speechQueue = verses;
    speechIdx = 0;
    const btn = document.getElementById('btn-reader-listen');
    btn.classList.add('active');
    btn.querySelector('small').textContent = t('stop');
    speakNextVerse();
  }
  function speakNextVerse() {
    if (!speaking || speechIdx >= speechQueue.length) { stopSpeech(); return; }
    const [vNum, vText] = speechQueue[speechIdx];
    document.querySelectorAll('.verse-row.speaking').forEach((el) => el.classList.remove('speaking'));
    const row = document.querySelector(`.verse-row[data-verse="${vNum}"]`);
    if (row) {
      row.classList.add('speaking');
      row.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
    const u = new SpeechSynthesisUtterance(vText);
    u.lang = prefs.lang === 'uk' ? 'uk-UA' : 'ru-RU';
    u.rate = 0.95;
    u.onend = () => { speechIdx++; speakNextVerse(); };
    u.onerror = () => { stopSpeech(); };
    window.speechSynthesis.speak(u);
  }

  function escapeHtml(str) {
    return String(str).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  // ===== Wire Events =====
  document.querySelectorAll('.nav-btn').forEach((b) => {
    b.onclick = () => switchTab(b.dataset.tab);
  });
  document.getElementById('btn-home-continue').onclick = () => switchTab('bible');
  document.getElementById('btn-home-pad').onclick = () => { switchTab('music'); startOfflinePad(); };
  document.getElementById('btn-home-radio').onclick = () => { switchTab('music'); playRadio(RADIO_PRESETS[0]); };
  document.getElementById('btn-speak-prayer').onclick = () => speakSingleText(t('prayerText'));
  document.getElementById('btn-promise-open').onclick = () => {
    const p = PROMISES[getDayOfYear() % PROMISES.length];
    openScripture(p[0], p[1]);
  };
  document.getElementById('btn-promise-listen').onclick = () => {
    const p = PROMISES[getDayOfYear() % PROMISES.length];
    speakSingleText(`${p[5]} ${p[6]}`);
  };

  document.getElementById('btn-pick-book').onclick = openBookModal;
  document.getElementById('btn-books-back').onclick = () => { pickerSelectedBook = null; renderBookPicker(); };
  document.getElementById('btn-books-close').onclick = () => document.getElementById('modal-books').classList.add('hidden');
  document.getElementById('input-book-filter').oninput = () => renderBookPicker();
  document.querySelectorAll('#books-filter-wrap [data-testament]').forEach((btn) => {
    btn.onclick = () => {
      testamentFilter = btn.dataset.testament;
      document.querySelectorAll('#books-filter-wrap [data-testament]').forEach((x) => x.classList.toggle('active', x === btn));
      renderBookPicker();
    };
  });

  document.getElementById('btn-reader-listen').onclick = readChapterAloud;
  document.getElementById('btn-reader-search').onclick = () => {
    document.getElementById('modal-search').classList.remove('hidden');
    document.getElementById('input-verse-search').focus();
  };
  document.getElementById('btn-search-close').onclick = () => document.getElementById('modal-search').classList.add('hidden');
  document.getElementById('input-verse-search').oninput = (e) => runBibleSearch(e.target.value);

  document.getElementById('btn-reader-bookmarks').onclick = () => {
    renderBookmarksModal();
    document.getElementById('modal-bookmarks').classList.remove('hidden');
  };
  document.getElementById('btn-bookmarks-close').onclick = () => document.getElementById('modal-bookmarks').classList.add('hidden');

  document.getElementById('btn-reader-font').onclick = () => document.getElementById('modal-font').classList.remove('hidden');
  document.getElementById('btn-font-close').onclick = () => document.getElementById('modal-font').classList.add('hidden');
  document.getElementById('btn-font-serif').onclick = () => { prefs.fontStyle = 'serif'; savePrefs(); applyLanguageAndTheme(); };
  document.getElementById('btn-font-sans').onclick = () => { prefs.fontStyle = 'sans'; savePrefs(); applyLanguageAndTheme(); };
  document.getElementById('input-font-size').oninput = (e) => { prefs.fontSize = Number(e.target.value); savePrefs(); applyLanguageAndTheme(); };
  document.getElementById('input-line-height').oninput = (e) => { prefs.lineHeight = Number(e.target.value) / 10; savePrefs(); applyLanguageAndTheme(); };

  document.getElementById('btn-prev-chapter').onclick = () => stepChapter(-1);
  document.getElementById('btn-next-chapter').onclick = () => stepChapter(1);
  document.getElementById('btn-mark-read').onclick = () => {
    const key = `${prefs.book}:${prefs.chapter}`;
    const idx = prefs.readChapters.indexOf(key);
    if (idx >= 0) prefs.readChapters.splice(idx, 1); else prefs.readChapters.push(key);
    savePrefs();
    renderReader();
  };

  document.getElementById('input-bible-file').onchange = (e) => handlePickedBibleFile(e.target.files[0]);
  document.getElementById('input-bible-file-settings').onchange = (e) => handlePickedBibleFile(e.target.files[0]);

  document.getElementById('btn-music-main-play').onclick = () => {
    if (mode === 'pad' && padActive) stopAllAudio();
    else if (mode === 'radio' && !audioEl.paused) stopAllAudio();
    else if (mode === 'local' && !audioEl.paused) stopAllAudio();
    else startOfflinePad();
  };
  document.getElementById('btn-quick-pad').onclick = startOfflinePad;
  document.getElementById('btn-quick-radio').onclick = () => playRadio(lastRadio || RADIO_PRESETS[0]);
  document.getElementById('btn-music-retry').onclick = () => playRadio(lastRadio || RADIO_PRESETS[0]);
  document.getElementById('btn-music-stop').onclick = stopAllAudio;
  document.getElementById('input-local-audio').onchange = (e) => playLocalAudioFile(e.target.files[0]);

  const volSlider = document.getElementById('music-volume');
  volSlider.value = String(Math.round(prefs.volume * 100));
  document.getElementById('music-volume-val').textContent = `${volSlider.value}%`;
  volSlider.oninput = (e) => {
    prefs.volume = Number(e.target.value) / 100;
    document.getElementById('music-volume-val').textContent = `${e.target.value}%`;
    audioEl.volume = prefs.volume;
    if (padActive && padMaster && padCtx) {
      padMaster.gain.setTargetAtTime(prefs.volume * 0.45, padCtx.currentTime, 0.1);
    }
    savePrefs();
  };

  document.getElementById('btn-lang-ru').onclick = () => {
    prefs.lang = 'ru'; savePrefs(); applyLanguageAndTheme();
    if (activeTab === 'bible') ensureBibleLoaded('ru').then(() => renderReader());
  };
  document.getElementById('btn-lang-uk').onclick = () => {
    prefs.lang = 'uk'; savePrefs(); applyLanguageAndTheme();
    if (activeTab === 'bible') ensureBibleLoaded('uk').then(() => renderReader());
  };
  document.getElementById('btn-theme-dark').onclick = () => { prefs.theme = 'dark'; savePrefs(); applyLanguageAndTheme(); };
  document.getElementById('btn-theme-light').onclick = () => { prefs.theme = 'light'; savePrefs(); applyLanguageAndTheme(); };

  // Close modal on backdrop tap
  document.querySelectorAll('.modal').forEach((m) => {
    m.onclick = (e) => { if (e.target === m) m.classList.add('hidden'); };
  });

  // Register Service Worker when served over HTTPS/localhost
  if ('serviceWorker' in navigator && /^https?:/.test(location.protocol)) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }

  applyLanguageAndTheme();
  // Silently preload active Bible in background if hosted online
  if (/^https?:/.test(location.protocol)) {
    ensureBibleLoaded(prefs.lang);
  }
})();
