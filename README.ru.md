<div align="center">

**Русский** · [English](README.md)

</div>

<div align="center">
  <img src="assets/hero-ru.svg" width="100%" alt="GlassSchool — виджет расписания для Android 16 в стиле Crimson Glass">
</div>

<p align="center">
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassSchool/releases/latest"><img src="https://img.shields.io/badge/DOWNLOAD-APK%201.3.0-171013?style=for-the-badge&logo=android&logoColor=ff4d6d" alt="Скачать APK 1.3.0"></a>
  <a href="https://github.com/baouleerqewrtyew123-cloud/GlassSchool/actions/workflows/build.yml"><img src="https://github.com/baouleerqewrtyew123-cloud/GlassSchool/actions/workflows/build.yml/badge.svg" alt="Сборка APK"></a>
  <br>
  <img src="https://img.shields.io/badge/KOTLIN-2.1.21-171013?style=for-the-badge&logo=kotlin&logoColor=f5e6e9" alt="Kotlin 2.1.21">
  <img src="https://img.shields.io/badge/COMPOSE-171013?style=for-the-badge&logo=jetpackcompose&logoColor=f5e6e9" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/ANDROID-16%20(API%2036)-171013?style=for-the-badge&logo=android&logoColor=f5e6e9" alt="Android 16 (API 36)">
  <img src="https://img.shields.io/badge/VERSION-1.3.0-171013?style=for-the-badge&logo=git&logoColor=f5e6e9" alt="Версия 1.3.0">
  <img src="https://img.shields.io/badge/LICENSE-GPL--3.0--or--later-171013?style=for-the-badge&logo=opensourceinitiative&logoColor=f5e6e9" alt="Лицензия GPL-3.0-or-later">
</p>

<div align="center">
  <img src="assets/divider.svg" width="100%" alt="">
</div>

**GlassSchool** — Android-виджет расписания уроков на главном экране в авторском стиле Crimson Glass / Liquid Glass с AI-импортом по фото. Показывает текущий или следующий урок, день и живой отсчёт до звонка, перемены или конца уроков. Kotlin + Jetpack Compose, 10 тем, импорт своих шрифтов, размер текста 80–140% и формат времени 12/24 ч. Без Android Studio, рекламы и трекеров.

![Все 10 тем — концепт-превью](docs/preview-widget.png)

> Изображение выше — концепт-превью всех 10 тем, сгенерированное `tools/generate_assets.py`.

## Что умеет

### Виджет 4×2 (перетаскивается и растягивается)

- Показывает **текущий или следующий предмет**, **день** (`СЕГОДНЯ · ПОНЕДЕЛЬНИК`, `ЗАВТРА · ВТОРНИК`, `СЛЕДУЮЩИЙ ДЕНЬ · ПОНЕДЕЛЬНИК`) и **живой отсчёт**:
  - до начала уроков;
  - до перемены во время урока;
  - до звонка на урок во время перемены;
  - до конца уроков на последнем уроке;
  - до начала занятий после уроков, в выходной или на каникулах.
- Справа всегда виден следующий урок: время, предмет, кабинет (после последнего урока — следующий учебный день и его первый предмет).
- **Каникулы:** в «Настройки» → «Каникулы» можно добавить свои даты каникул (у каждой школы они свои). На виджете появляется плашка «ДО КАНИКУЛ · N ДН.», а во время каникул — режим каникул: название, сколько дней осталось и отсчёт до первого урока после каникул. В приложении под карточкой «Сегодня» также показывается обратный отсчёт.
- Отсчёт идёт каждую секунду нативным `Chronometer` прямо в лаунчере, поэтому батарея не расходуется на ежесекундные обновления.
- `AlarmManager` будит виджет на ближайшем звонке (точно, если системе разрешены точные будильники, иначе — idle-safe) плюс страховочное обновление раз в 6 часов. После перезагрузки, смены часового пояса и обновления приложения виджет пересчитывается.
- Кнопка `↻` на виджете обновляет его вручную, нажатие на карточку открывает приложение.
- **10 тем:** Glass Dark, Crimson Glass, Blue Glass, Violet Glass, Emerald Glass, Orange Glass, Solar Glass (жёлтая), Teal Glass, Rose Glass и Minimal. Тема меняет палитру приложения, фон и акцент виджета.
- **Формат времени 24 ч / 12 ч (AM/PM):** применяется к расписанию, карточке «сегодня», результату AI-импорта, редактору уроков и виджету.
- **Размер текста 80–140%:** слайдер в настройках; масштабирует интерфейс приложения и подписи/отсчёт на виджете.

### AI-импорт расписания по фото

- Выбор до **7 фото** за один импорт через системный Photo Picker (без разрешений на галерею).
- Поддержка:
  - **Google Gemini** — нативный `generateContent` (`x-goog-api-key`, JSON mode);
  - **OpenAI**, **OpenRouter** и любой **OpenAI-совместимый** `/chat/completions` (Groq, Mistral, Together, Ollama, LM Studio, vLLM и т. п.).
- Модель получает фото и возвращает JSON по строгой схеме; парсер терпимо относится к markdown-обёртке, русским/английским названиям дней, `time_range`, `start_time`, `class`, `cabinet` и т. д.
- Найденное расписание **само сохраняется по дням**, сортируется, чистится от дублей и сразу обновляет виджет. Если расписание уже было — приложение сначала спрашивает подтверждение на замену.
- Ключи API шифруются AES-256-GCM ключом из **Android Keystore** и не попадают в логи, бэкапы или репозиторий. Фото уходят только выбранному провайдеру.
- Если AI ошибся, расписание можно поправить вручную: добавить/редактировать/удалить урок, очистить день; проверяется формат `ЧЧ:ММ` или `Ч:ММ AM/PM`, конец позже начала и пересечения.

### Кастомизация шрифта и времени

- **Свой шрифт:** в «Настройки» → «Шрифт и размер текста» → «Импортировать шрифт» выберите `.ttf` или `.otf` из файлового менеджера. Файл копируется в приватную папку приложения, проверяется по сигнатуре и через `Font.Builder` (API 29+), после чего применяется ко всему интерфейсу Compose, включая кнопки, поля и заголовки.
- **Встроенные пресеты:** Системный, С засечками, Моно, Узкий — на случай, если свой шрифт не нужен.
- **Сброс/замена:** активный кастомный шрифт можно заменить или сбросить одной кнопкой; выбор пресета также отключает кастомный шрифт.
- **Размер текста:** 80%, 90%, 100%, 110%, 120%, 130%, 140% — меняется сразу при движении слайдера.
- **12/24 часа:** переключатель «24 часа» / «12 часов»; 12-часовой формат показывает `8:30 AM`, диапазоны — `8:30–9:15 AM` или `11:30 AM – 12:15 PM`. Редактор уроков принимает оба формата.
- Импортированный TTF/OTF применяется в интерфейсе приложения. На home-screen виджете через `RemoteViews` меняются размер текста и формат времени; произвольный файл шрифта в системный виджет Android передать нельзя, поэтому там остаётся системная гарнитура.

## Скачать APK

1. Откройте [последний релиз](https://github.com/baouleerqewrtyew123-cloud/GlassSchool/releases/latest) и скачайте `GlassSchool-1.3.0.apk` (release-сборка, подписана ключом проекта из GitHub Secrets; рядом лежит `GlassSchool-debug.apk`).
2. Разрешите установку из неизвестных источников и откройте файл.
3. Добавьте виджет: удерживайте палец на рабочем столе → **Виджеты** → **GlassSchool** → перетащите «Расписание · GlassSchool».
4. Откройте приложение → **AI-импорт** → выберите фото → **Распознать и сохранить**.

> **Переименование в v1.3.0.** Lesson Glass Widget теперь называется **GlassSchool** и использует пакет `com.glassschool.widget`, поэтому ставится отдельным приложением рядом со старым: удалите старую сборку Lesson Glass, установите GlassSchool и заново добавьте виджет. Все сборки GlassSchool подписываются одним и тем же ключом проекта, так что следующие версии будут ставиться обычным обновлением, без удаления.

APK также собирается как артефакт каждого запуска workflow: вкладка **Actions** → последний успешный run → **Artifacts** → `GlassSchool-<sha>`.

Требования: Android 8.0+ (API 26+), цель — Android 16 (API 36). Для AI-импорта нужен интернет и API-ключ.

## Настройка AI

Вкладка **Настройки** → **Нейросеть для фото**:

| Провайдер | Base URL | Пример модели | Ключ |
| --- | --- | --- | --- |
| Gemini | `https://generativelanguage.googleapis.com` | `gemini-2.5-flash` | из Google AI Studio (`AIza…`) |
| OpenAI | `https://api.openai.com/v1` | `gpt-4.1-mini` | `sk-…` |
| OpenRouter | `https://openrouter.ai/api/v1` | `google/gemini-2.5-flash` | `sk-or-v1-…` |
| Свой API | например `http://10.0.2.2:11434/v1` (Ollama) | `qwen2.5vl:7b` | обычно не нужен |

Нужна **vision-модель**, которая принимает изображения. Base URL можно указывать с `/v1` или полным путём `…/chat/completions`; для локальных HTTP-адресов cleartext разрешён (используйте HTTPS для внешних API, если это важно). Модели и адреса редактируются — если у провайдера вышла новая модель, просто впишите её имя.

## Как это собрано

- **Kotlin 2.1.21**, **Jetpack Compose** (BOM 2025.05.01, Material 3), **AGP 8.11.1**, **Gradle 8.13**.
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`; edge-to-edge через `enableEdgeToEdge()`, тёмная палитра.
- Сеть — `HttpURLConnection` + `org.json` (без лишних зависимостей). Изображения декодируются через `ImageDecoder` (API 28+) с fallback на `BitmapFactory` + EXIF.
- Виджет — `AppWidgetProvider` + `RemoteViews`; фон — векторные shape/layer-list drawables с градиентами, бликами и полупрозрачной обводкой.

### Структура

```
app/src/main/java/com/glassschool/widget/
├── MainActivity.kt, MainViewModel.kt
├── ai/
│   ├── AiScheduleParser.kt      # терпимый парсер JSON от LLM
│   ├── ImagePreparer.kt         # фото → JPEG Base64 (1600 px, EXIF)
│   └── ScheduleAiClient.kt      # Gemini + OpenAI-compatible
├── core/
│   └── ScheduleEngine.kt        # чистая логика фаз и таргетов для отсчёта
├── data/
│   ├── Models.kt, AppearanceSettings.kt, ScheduleJson.kt
│   ├── VacationModels.kt, VacationJson.kt
│   ├── AiSettings.kt, SecretStore.kt, ScheduleRepository.kt
├── ui/
│   ├── GlassSchoolApp.kt, ScheduleScreen.kt
│   ├── ImportScreen.kt, SettingsScreen.kt, Components.kt
│   └── theme/Theme.kt
└── widget/
    ├── ScheduleWidgetProvider.kt, WidgetRenderer.kt
    ├── WidgetAlarmScheduler.kt, WidgetSystemReceiver.kt
```

### GitHub Actions: сборка без Android Studio

В репозитории нет и не требуется Android Studio. Всё делает [`.github/workflows/build.yml`](.github/workflows/build.yml):

1. JDK 17 (Temurin) + Android command-line tools + `platforms;android-36` + `build-tools;36.0.0`.
2. Восстановление keystore из секрета `KEYSTORE_BASE64`. **Если секрет отсутствует, сборка падает** (предупреждение допускается только для `pull_request`): workflow больше никогда не подписывает релиз одноразовым debug-ключом runner'а — такой APK имеет другую подпись на каждом запуске и не ставится поверх предыдущей сборки.
3. `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease`.
4. Проверка подписи release-APK (`apksigner --print-certs`): сборка падает, если подписант содержит `CN=Android Debug` — именно это даёт `INSTALL_FAILED_UPDATE_INCOMPATIBLE` («Приложение не установлено») при установке поверх уже установленного приложения.
5. Публикация `GlassSchool-<версия>.apk` (версия берётся из `app/build.gradle.kts`), `GlassSchool-debug.apk` и `SHA256SUMS.txt` в артефакт и (для тега `v*`) в GitHub Release.

Секреты репозитория для стабильной подписи: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. Для этого репозитория они уже настроены; храните резервную копию keystore — при его потере следующие сборки получат другую подпись, и пользователям придётся удалять приложение перед обновлением.

Локальная сборка (если есть JDK 17 и Android SDK с API 36):

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Перегенерировать иконки и превью: `python3 tools/generate_assets.py` (нужны Pillow и NumPy).

## Тесты

`app/src/test/...` — 30 JVM-тестов без Android-эмулятора:

- `ScheduleEngineTest` — все фазы (до школы, урок, перемена, последний урок, после уроков, выходной, пустое расписание), точные границы звонков, таргеты отсчёта, 12-часовой вывод;
- `AiScheduleParserTest` — markdown-фенсы, русские дни, `Пн`/`ср`/числа, `time_range`, секунды во времени, отсутствующий конец (по умолчанию +45 мин), вложенные обёртки, мусор в ответе;
- `ScheduleJsonTest` — сериализация, очистка, парсинг дней/времени/кабинетов, склонения, форматы `8:30 AM`, `12:30 PM`, `1:45 p.m.`;
- `VacationTest` — свои даты каникул, фазы «скоро/идут/закончились», отсчёт дней и до первого урока после каникул, JSON каникул.

## Приватность и ограничения

- Приложение не содержит рекламы, аналитики и трекеров; `allowBackup=false`.
- Ключи API шифруются Android Keystore. При сбросе данных приложения или потере ключа Keystore ключи придётся ввести заново.
- Фото расписания отправляются напрямую выбранному провайдеру AI (Google/OpenAI/OpenRouter/ваш сервер). Не отправляйте документы, которые нельзя передавать третьим лицам.
- AI может ошибиться в названии, времени или дне — проверяйте импортированное расписание.
- Точные будильники не запрашиваются: если система не разрешает их приложению, переключение фазы на виджете в режиме Doze может задержаться; сам отсчёт `Chronometer` при этом продолжает идти, а кнопка `↻` обновляет состояние мгновенно.
- Release-сборка намеренно без R8/сжатия ресурсов, чтобы CI-артефакт был предсказуем без прогона на эмуляторе.

## Лицензия

Проект распространяется под лицензией **GPL-3.0-or-later** — см. [LICENSE](LICENSE). Вы можете использовать, изучать, изменять и распространять GlassSchool; любая изменённая версия, которую вы распространяете, должна оставаться свободной на тех же условиях.
