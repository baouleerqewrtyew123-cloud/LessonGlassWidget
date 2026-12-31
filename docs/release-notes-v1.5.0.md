<div align="center">

# GlassSchool 1.5.0

<img src="https://raw.githubusercontent.com/baouleerqewrtyew123-cloud/GlassSchool/main/assets/hero-en.svg" width="100%" alt="GlassSchool — Android 16 schedule widget in Crimson Glass style">

**English** · [Русский](#русский)

</div>

A design-focused update for **GlassSchool**: the whole interface is now animated, Crimson Glass is the default theme right from the first welcome screen, and buttons keep readable contrast in every state.

## ✨ What's new

### 🎬 Fully animated UI
- **Glass dock (bottom navigation)** — a floating translucent bar with a soft accent glow:
  - the glowing selection pill slides between items with a spring animation;
  - only the active item expands its label (animated expand/shrink);
  - every tap gets a bounce and a ripple; the dock itself slides up on first frame.
- **Welcome screen** — rotating gradient ring around a softly floating calendar icon, pulsing glow, shimmering gradient “GlassSchool” title, animated step transitions (slide + fade + scale) and spring-animated progress dots.
- **Theme switching** — the entire palette (background, glass, accent, blobs, Material color scheme) morphs smoothly over 420 ms instead of snapping; theme swatches scale with a spring and cross-fade the theme name.
- **Cards & headers** — glass cards glide up and fade in (also when lazily scrolled into view), tappable cards have press-scale + ripple; headers have an animated eyebrow pill with a pulsing dot and a gradient title; the Day card hero text, LIVE dot and big countdown animate on change.
- **Interactive elements** — primary buttons (gradient fill + moving shimmer sweep, press spring), secondary buttons, glass pills, icon buttons, theme tiles, provider chips, photo tiles and the “Add photo” tile all react to touch with springy scale and ripples.
- **Liquid background** — four drifting color blobs with independent 15–21 s periods plus a slow diagonal light sweep.

### 🎨 Crimson Glass by default — with a theme picker on the welcome screen
- `Crimson Glass` is now the default theme in storage, in the palette locals and on the very first onboarding screen.
- The **welcome screen itself** contains a color-theme picker: all 10 themes as animated gradient swatches (Crimson preselected with a “По умолчанию” badge). Tap a swatch — the whole screen recolors immediately.

### 🖤 Button contrast fixed
- Root cause removed: the app-wide text style no longer forces `Color.White`, so Material components and buttons use their proper `contentColor` / `LocalContentColor`.
- **Primary buttons**: dark ink (`onAccent`) on the bright accent→accentSecondary gradient — readable for every theme, including the near-white Minimal theme. Disabled state = dim dark surface with white 78% label.
- **Secondary buttons**: dark translucent glass fill with white 96% label and an accent border — high contrast on any background or custom photo; pressed state adds a thicker border, disabled state dims to a readable 55% white.
- A new **unit test** verifies WCAG contrast (≥ 4.5:1) for accent, accent-secondary and accent-on-background labels across all 10 themes.

### ✨ Polish
- Modernized glass inputs, rounded 20 dp buttons, pill section markers, gradient section titles, tighter spacing and brighter secondary text.
- Version bumped to **1.5.0** (versionCode 6); no functional changes to schedule logic, widget, reminders or AI import.

## ✅ Quality

- Build, unit tests and APK signing run **only in GitHub Actions** (`Build & Release APK` workflow) — no local builds.
- CI runs: unit tests (schedule engine, AI parser, JSON, vacations, day-offs, reminders, countdown, **theme contrast**) + debug & release APKs.
- Release APK is signed with the project key and installs over previous GlassSchool builds.

## 📦 Download & install

1. Download **`GlassSchool-1.5.0.apk`** below (`GlassSchool-debug.apk` is there for debugging).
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

Обновление **GlassSchool**, посвящённое дизайну: интерфейс полностью анимирован, Crimson Glass стоит по умолчанию уже на экране приветствия, а кнопки сохраняют читаемый контраст в любом состоянии.

## ✨ Что нового

### 🎬 Полностью анимированный интерфейс
- **Стеклянный док (нижняя навигация)** — парящая полупрозрачная панель с мягким акцентным свечением:
  - светящаяся плашка выделения плавно переезжает между пунктами на пружине;
  - подпись раскрывается только у активного пункта (анимированное расширение/сжатие);
  - каждое нажатие отзывается пружинкой и ripple; сам док выезжает снизу при первом кадре.
- **Экран приветствия** — вращающееся градиентное кольцо вокруг парящей иконки календаря, пульсирующее свечение, переливающийся градиентный заголовок «GlassSchool», анимированные переходы шагов (сдвиг + затухание + масштаб) и точки прогресса на пружинах.
- **Смена темы** — вся палитра (фон, стекло, акцент, пятна фона, схема Material) плавно перетекает за 420 мс вместо резкой смены; образцы тем увеличиваются на пружине, а название темы меняется с cross-fade.
- **Карточки и заголовки** — стеклянные карточки всплывают и проявляются (в том числе при прокрутке списка), нажимаемые карточки сжимаются и дают ripple; у заголовков — пилюля-надпись с пульсирующей точкой и градиентный заголовок; главный текст карточки «Сегодня», точка LIVE и крупный отсчёт анимируются при изменении.
- **Интерактивные элементы** — основные кнопки (градиент + пробегающий блик + пружина нажатия), второстепенные кнопки, стеклянные пилюли, иконки-кнопки, плитки тем, чипы провайдеров, плитки фото и «Ещё фото» реагируют на нажатие пружинным масштабом и ripple.
- **Жидкий фон** — четыре плывущих цветных пятна с независимыми периодами 15–21 с и медленный диагональный световой блик.

### 🎨 Crimson Glass по умолчанию — с выбором темы на приветствии
- `Crimson Glass` теперь тема по умолчанию в хранилище, в локальных палитрах и на первом же экране обучения.
- **На самом экране приветствия** появился выбор цветовой темы: все 10 тем в виде анимированных градиентных кружков (Crimson выбрана заранее, с бейджем «По умолчанию»). Нажмите на кружок — экран сразу перекрасится.

### 🖤 Исправлен контраст кнопок
- Устранена причина: глобальный стиль текста больше не навязывает `Color.White`, поэтому компоненты Material и кнопки используют корректный `contentColor` / `LocalContentColor`.
- **Основные кнопки**: тёмный текст (`onAccent`) на ярком градиенте accent→accentSecondary — читается во всех темах, включая почти белую Minimal. Disabled — приглушённая тёмная поверхность с белой подписью 78%.
- **Второстепенные кнопки**: тёмное полупрозрачное стекло с белой подписью 96% и акцентной рамкой — высокий контраст на любом фоне и своём фото; при нажатии рамка толще, в disabled — читаемые 55% белого.
- Новый **юнит-тест** проверяет контраст по WCAG (≥ 4.5:1) для акцента, accentSecondary и акцентного текста на фоне во всех 10 темах.

### ✨ Прочее
- Современные стеклянные поля ввода, кнопки со скруглением 20 dp, пилюли-маркеры секций, градиентные заголовки секций, аккуратные отступы и более яркий вторичный текст.
- Версия поднята до **1.5.0** (versionCode 6); логика расписания, виджет, напоминания и AI-импорт не менялись.

## ✅ Качество

- Сборка, юнит-тесты и подпись APK выполняются **только в GitHub Actions** (workflow `Build & Release APK`) — без локальных сборок.
- В CI прогоняются: юнит-тесты (движок расписания, AI-парсер, JSON, каникулы, выходные, напоминания, форматирование отсчёта, **контраст тем**) + debug и release APK.
- Release-APK подписан ключом проекта и ставится поверх предыдущих сборок GlassSchool.

## 📦 Установка

1. Скачайте **`GlassSchool-1.5.0.apk`** ниже (`GlassSchool-debug.apk` — рядом для отладки).
2. Откройте APK и разрешите установку из неизвестных источников, если попросит система.
3. Добавьте виджет: удерживайте палец на свободном месте рабочего стола → **Виджеты** → **GlassSchool** → перетащите «Расписание · GlassSchool».

Контрольные суммы: см. `SHA256SUMS.txt` в файлах релиза.