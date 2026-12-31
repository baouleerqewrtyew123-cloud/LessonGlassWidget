# Тематические баннеры GlassSchool

Сезонные баннеры для документации (1280×600, SVG): продолжение фирменного
стиля `assets/hero-*.svg`, но по одному сюжету на каждый сезон учебного года.
Лежат отдельно от `assets/`, чтобы не засорять основные асеты README, и
никогда не попадают в APK или в ассеты GitHub Release.

| Файл | Тема | Стиль |
| --- | --- | --- |
| `newyear-en.svg` · `newyear-ru.svg` | Новый год и зимние каникулы | Liquid Glass, полночь + золото |
| `september-en.svg` · `september-ru.svg` | 1 сентября, первый звонок | Liquid Glass, янтарь + изумруд |
| `summer-en.svg` · `summer-ru.svg` | Летние каникулы | Frosted Glass, аква + солнце |
| `lastbell-en.svg` · `lastbell-ru.svg` | Последний звонок | Liquid Glass, фиолетовый + золото |

Генератор (без ручной правки SVG):

```bash
python3 tools/generate_thematic_banners.py
```

Чтобы поставить сезонный баннер в README или в тело релиза, достаточно
подставить его относительный путь `docs/banners/<имя>.svg` (в README) или
абсолютный raw-URL (в релизе).
