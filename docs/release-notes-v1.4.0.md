<div align="center">

# GlassSchool 1.4.0

<img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/hero-en.svg" width="100%" alt="GlassSchool — Android 16 schedule widget in Crimson Glass style">

**English** · [Русский](#русский)

</div>

A big update for **GlassSchool**: a guided welcome tour, custom photo backgrounds with frosted glass, day-offs with your own text, school reminders and a much clearer countdown.

## ✨ What's new

### 🧭 Onboarding & polished UI
- New welcome tour shown on first launch: what GlassSchool can do, how to fill in the schedule (AI photo import or manually), how to add the widget, allow notifications and set up a custom background.
- The Today card was redesigned: the countdown is now the main element in a highlighted glass panel, not a tiny caption.
- The tour can be replayed any time from **Настройки → Пройти обучение заново**.

### 🔢 Countdown in days and hours
- Long countdowns now read **«15 дней 8 ч»** instead of «368:15:20» — both in the app and on the widget.
- On the widget the days + hours line is the main, large accent text. Once less than 24 hours remain, it switches to the live per-second `Chronometer`.
- While the countdown is shown in days, the widget refreshes at every hour boundary.

### 🌴 Day-offs with custom text
- Mark any date or date range as a day off, or toggle weekdays (e.g. Saturday) in **Настройки → Выходные**.
- When a marked day off arrives, the widget shows your text — by default **«Сегодня выходной — отдыхай»** — and a countdown to the next school day.
- Priorities: active vacation → marked day off → regular schedule day.

### 🔔 School reminders
- Notification before the first lesson of the next school day: pick **15 / 30 / 45 / 60 / 90 / 120 minutes** and write your own text, e.g. **«Пора выходить в школу и собрать портфель»**.
- The notification includes the lesson time and subject.
- Weekends without lessons, vacations and marked days off are skipped; reminders are rescheduled after reboot, app updates and time zone changes.
- Supports exact alarms when allowed by the system and falls back to idle-safe alarms otherwise.

### 🖼 Custom background, frosted glass & transparent widget
- Put **your own photo** behind the app: blur and dim sliders plus a **glass opacity** slider for cards.
- Widget background modes in **Настройки → Фон и стекло**:
  - **Тема** — the 10 built-in glass themes;
  - **Прозрачный** — see your home screen wallpaper right through the widget;
  - **Своё фото** — the same photo with its own blur and dim sliders.
- 10 glass themes, custom fonts, 80–140% text scale and 12/24-hour time are still there.

### 🧹 Clean-up
- Preferences migrated to the new `glass_school_prefs` storage (existing schedules, vacations and settings are kept).
- Removed leftover Lesson Glass identifiers, stale TODO comments and outdated docs.

## ✅ Quality

- **All 44 unit tests pass** in CI: schedule engine, AI parser, JSON, vacations, day-offs, reminders, countdown formatting.
- **Tested on a real Android 16 device**: onboarding, schedule import, day offs, reminders, custom backgrounds and the transparent widget — everything works as expected.
- Release APK is signed with the project key (`CN=GlassSchool`, SHA-256 `76:71:18:…`) and installs over previous GlassSchool builds.

## 📦 Download & install

1. Download **`GlassSchool-1.4.0.apk`** below (`GlassSchool-debug.apk` is there for debugging).
2. Open the APK and allow installation from unknown sources if asked.
3. Add the widget: long-press an empty spot on the home screen → **Widgets** → **GlassSchool** → drag «Расписание · GlassSchool».

<div align="center">
  <img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/docs/preview-widget.png" width="88%" alt="GlassSchool themes preview">
</div>

Checksums: see `SHA256SUMS.txt` in the release assets.

---

<div align="center">

## Русский

<img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/hero-ru.svg" width="100%" alt="GlassSchool — виджет расписания для Android 16 в стиле Crimson Glass">

</div>

Большое обновление **GlassSchool**: приветственный экран с обучением, свой фон с матовым стеклом, выходные с собственным текстом, напоминания о школе и понятный отсчёт.

## ✨ Что нового

### 🧭 Обучение и обновлённый интерфейс
- При первом запуске открывается экран приветствия: что умеет GlassSchool, как заполнить расписание (AI-импорт по фото или вручную), как добавить виджет, разрешить уведомления и настроить свой фон.
- Карточка «Сегодня» переработана: отсчёт стал главным элементом в отдельной стеклянной плашке, а не мелкой подписью.
- Обучение можно пройти заново в **Настройки → Пройти обучение заново**.

### 🔢 Отсчёт в днях и часах
- Долгие отсчёты теперь показываются как **«15 дней 8 ч»** вместо «368:15:20» — и в приложении, и на виджете.
- На виджете строка «дни + часы» — крупный акцентный текст. Когда до цели остаётся меньше 24 часов, она сменяется живым `Chronometer` с секундами.
- Пока отсчёт показан в днях, виджет обновляется каждый час.

### 🌴 Выходные с собственным текстом
- Отмечайте любую дату или период как выходной либо включайте дни недели (например, субботу) в **Настройки → Выходные**.
- В отмеченный выходной виджет крупно пишет ваш текст — по умолчанию **«Сегодня выходной — отдыхай»** — и показывает отсчёт до следующего учебного дня.
- Приоритет: активные каникулы → отмеченный выходной → обычный учебный день.

### 🔔 Напоминания о школе
- Уведомление перед первым уроком следующего учебного дня: выберите **15 / 30 / 45 / 60 / 90 / 120 минут** и свой текст, например **«Пора выходить в школу и собрать портфель»**.
- В уведомлении есть время урока и предмет.
- Выходные без уроков, каникулы и отмеченные выходные пропускаются; напоминания пересоздаются после перезагрузки, обновления приложения и смены часового пояса.
- Используются точные будильники, если система их разрешает, иначе — idle-safe.

### 🖼 Свой фон, матовое стекло и прозрачный виджет
- Поставьте **своё фото** на фон приложения: слайдеры размытия и затемнения плюс **плотность стекла** для карточек.
- Режимы фона виджета в **Настройки → Фон и стекло**:
  - **Тема** — 10 встроенных стеклянных тем;
  - **Прозрачный** — сквозь виджет видны обои рабочего стола;
  - **Своё фото** — то же фото со своими слайдерами размытия и затемнения.
- 10 тем, свои шрифты, размер текста 80–140% и формат 12/24 ч остались на месте.

### 🧹 Чистка
- Настройки переехали в новое хранилище `glass_school_prefs` (расписание, каникулы и настройки сохраняются).
- Убраны оставшиеся идентификаторы Lesson Glass, устаревшие TODO-комментарии и неактуальные описания.

## ✅ Качество

- **Все 44 юнит-теста прошли успешно** в CI: движок расписания, AI-парсер, JSON, каникулы, выходные, напоминания, форматирование отсчёта.
- **Проверено на реальном устройстве (Android 16)**: обучение, импорт расписания, выходные, напоминания, свой фон и прозрачный виджет — всё работает.
- Release-APK подписан ключом проекта (`CN=GlassSchool`, SHA-256 `76:71:18:…`) и ставится поверх предыдущих сборок GlassSchool.

## 📦 Установка

1. Скачайте **`GlassSchool-1.4.0.apk`** ниже (`GlassSchool-debug.apk` — рядом для отладки).
2. Откройте APK и разрешите установку из неизвестных источников, если попросит система.
3. Добавьте виджет: удерживайте палец на свободном месте рабочего стола → **Виджеты** → **GlassSchool** → перетащите «Расписание · GlassSchool».

Контрольные суммы: см. `SHA256SUMS.txt` в файлах релиза.
