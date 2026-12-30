package com.lessonglass.widget.ai

import com.lessonglass.widget.data.Lesson
import com.lessonglass.widget.data.Schedule
import com.lessonglass.widget.data.Weekday
import com.lessonglass.widget.data.parseTimeRange
import com.lessonglass.widget.data.parseTimeToMinutes
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.util.ArrayDeque
import java.util.Locale

class AiException(message: String) : Exception(message)

/**
 * Tolerant parser for LLM output. Models are asked for one strict schema, but in practice
 * Gemini and OpenAI-compatible providers sometimes wrap JSON in prose/markdown or rename keys.
 */
object AiScheduleParser {
    private val ROOT_KEYS = listOf(
        "days", "schedule", "timetable", "расписание", "дни", "week",
    )
    private val LESSON_KEYS = listOf(
        "lessons", "items", "classes", "periods", "schedule", "уроки", "занятия",
    )
    private val DAY_KEYS = listOf(
        "day", "weekday", "day_of_week", "dayOfWeek", "день", "день_недели",
    )
    private val SUBJECT_KEYS = listOf(
        "subject", "name", "title", "lesson", "lesson_name", "предмет", "название", "урок",
    )
    private val START_KEYS = listOf(
        "start", "start_time", "startTime", "from", "begin", "begin_time", "начало",
    )
    private val END_KEYS = listOf(
        "end", "end_time", "endTime", "to", "finish", "finish_time", "конец",
    )
    private val TIME_KEYS = listOf("time", "time_range", "время")
    private val ROOM_KEYS = listOf(
        "room", "classroom", "class", "cabinet", "auditorium", "office",
        "кабинет", "класс", "аудитория", "комната",
    )
    private val TEACHER_KEYS = listOf(
        "teacher", "instructor", "professor", "преподаватель", "учитель",
    )

    fun parse(raw: String): Schedule {
        val jsonText = extractJson(raw)
            ?: throw AiException("Ответ модели не содержит JSON. Попробуйте ещё раз.")
        val root = try {
            JSONTokener(jsonText).nextValue()
        } catch (_: Exception) {
            throw AiException("Модель вернула некорректный JSON. Попробуйте ещё раз.")
        }

        val days = linkedMapOf<Weekday, MutableList<Lesson>>()
        when (root) {
            is JSONObject -> parseRoot(root, days, depth = 0)
            is JSONArray -> parseDayArray(root, days)
            else -> throw AiException("Неожиданный формат ответа модели.")
        }

        val schedule = Schedule(days.mapValues { it.value.toList() }).sanitized()
        if (!schedule.hasLessons) {
            throw AiException(
                "На фото не удалось найти уроки. Снимите расписание ближе и ровнее или добавьте уроки вручную.",
            )
        }
        return schedule
    }

    /**
     * Extracts the first balanced JSON object/array that actually parses, ignoring markdown
     * fences and prose (even if the prose contains stray braces).
     */
    fun extractJson(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        var searchFrom = 0
        while (searchFrom < text.length) {
            var start = -1
            for (index in searchFrom until text.length) {
                if (text[index] == '{' || text[index] == '[') {
                    start = index
                    break
                }
            }
            if (start < 0) return null

            val balanced = balancedJsonAt(text, start) ?: run {
                val lastClose = maxOf(text.lastIndexOf('}'), text.lastIndexOf(']'))
                if (lastClose > start) text.substring(start, lastClose + 1) else null
            }
            if (balanced != null) {
                val parsed = runCatching { JSONTokener(balanced).nextValue() }.getOrNull()
                if (parsed is JSONObject || parsed is JSONArray) return balanced
            }
            searchFrom = start + 1
        }
        return null
    }

    private fun balancedJsonAt(text: String, start: Int): String? {
        val stack = ArrayDeque<Char>()
        var inString = false
        var escaped = false
        for (index in start until text.length) {
            val char = text[index]
            if (inString) {
                when {
                    escaped -> escaped = false
                    char == '\\' -> escaped = true
                    char == '"' -> inString = false
                }
                continue
            }
            when (char) {
                '"' -> inString = true
                '{' -> stack.addLast('}')
                '[' -> stack.addLast(']')
                '}', ']' -> {
                    if (stack.isNotEmpty() && stack.last() == char) {
                        stack.removeLast()
                        if (stack.isEmpty()) return text.substring(start, index + 1)
                    }
                }
            }
        }
        return null
    }

    private fun parseRoot(
        root: JSONObject,
        out: MutableMap<Weekday, MutableList<Lesson>>,
        depth: Int,
    ) {
        for (key in ROOT_KEYS) {
            val value = valueByKeys(root, listOf(key)) ?: continue
            val found = linkedMapOf<Weekday, MutableList<Lesson>>()
            when (value) {
                is JSONArray -> parseDayArray(value, found)
                is JSONObject -> parseDayContainer(value, found, depth + 1)
            }
            if (found.isNotEmpty()) {
                merge(found, out)
                return
            }
        }

        val dayKeyed = linkedMapOf<Weekday, MutableList<Lesson>>()
        parseDayKeyedObject(root, dayKeyed)
        if (dayKeyed.isNotEmpty()) {
            merge(dayKeyed, out)
            return
        }

        val singleDay = linkedMapOf<Weekday, MutableList<Lesson>>()
        parseDayObject(root, singleDay)
        if (singleDay.isNotEmpty()) {
            merge(singleDay, out)
            return
        }

        if (depth < 2) {
            val keys = root.keys()
            while (keys.hasNext()) {
                val child = root.opt(keys.next())
                val nested = linkedMapOf<Weekday, MutableList<Lesson>>()
                when (child) {
                    is JSONArray -> parseDayArray(child, nested)
                    is JSONObject -> parseRoot(child, nested, depth + 1)
                }
                if (nested.isNotEmpty()) {
                    merge(nested, out)
                    return
                }
            }
        }
    }

    private fun parseDayContainer(
        container: JSONObject,
        out: MutableMap<Weekday, MutableList<Lesson>>,
        depth: Int,
    ) {
        val dayKeyed = linkedMapOf<Weekday, MutableList<Lesson>>()
        parseDayKeyedObject(container, dayKeyed)
        if (dayKeyed.isNotEmpty()) {
            merge(dayKeyed, out)
            return
        }

        val singleDay = linkedMapOf<Weekday, MutableList<Lesson>>()
        parseDayObject(container, singleDay)
        if (singleDay.isNotEmpty()) {
            merge(singleDay, out)
            return
        }

        if (depth < 2) {
            val keys = container.keys()
            while (keys.hasNext()) {
                val child = container.opt(keys.next())
                val nested = linkedMapOf<Weekday, MutableList<Lesson>>()
                when (child) {
                    is JSONArray -> parseDayArray(child, nested)
                    is JSONObject -> parseDayContainer(child, nested, depth + 1)
                }
                if (nested.isNotEmpty()) {
                    merge(nested, out)
                    return
                }
            }
        }
    }

    /** Handles {"monday":[...], "вторник":[...]} and {"пн": {"lessons":[...]}}. */
    private fun parseDayKeyedObject(
        obj: JSONObject,
        out: MutableMap<Weekday, MutableList<Lesson>>,
    ) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val day = Weekday.parse(key) ?: continue
            when (val value = obj.opt(key)) {
                is JSONArray -> parseLessonArray(value, day, out)
                is JSONObject -> {
                    when (val lessons = valueByKeys(value, LESSON_KEYS)) {
                        is JSONArray -> parseLessonArray(lessons, day, out)
                        is JSONObject -> parseLessonArray(JSONArray().put(lessons), day, out)
                        else -> if (looksLikeLesson(value)) {
                            parseLessonArray(JSONArray().put(value), day, out)
                        }
                    }
                }
            }
        }
    }

    /** Handles [{"day":"monday","lessons":[...]}, ...]. */
    private fun parseDayArray(
        array: JSONArray,
        out: MutableMap<Weekday, MutableList<Lesson>>,
    ) {
        for (index in 0 until array.length()) {
            val objectItem = array.optJSONObject(index) ?: continue
            val day = Weekday.parse(firstString(objectItem, DAY_KEYS))
            if (day != null) {
                when (val lessons = valueByKeys(objectItem, LESSON_KEYS)) {
                    is JSONArray -> parseLessonArray(lessons, day, out)
                    is JSONObject -> parseLessonArray(JSONArray().put(lessons), day, out)
                    else -> if (looksLikeLesson(objectItem)) {
                        parseLessonArray(JSONArray().put(objectItem), day, out)
                    }
                }
            } else {
                parseDayKeyedObject(objectItem, out)
            }
        }
    }

    private fun parseDayObject(
        obj: JSONObject,
        out: MutableMap<Weekday, MutableList<Lesson>>,
    ) {
        val day = Weekday.parse(firstString(obj, DAY_KEYS)) ?: return
        val lessons = when (val value = valueByKeys(obj, LESSON_KEYS)) {
            is JSONArray -> value
            is JSONObject -> JSONArray().put(value)
            else -> JSONArray().put(obj)
        }
        parseLessonArray(lessons, day, out)
    }

    private fun parseLessonArray(
        array: JSONArray,
        day: Weekday,
        out: MutableMap<Weekday, MutableList<Lesson>>,
    ) {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val lesson = parseLesson(item) ?: continue
            out.getOrPut(day) { mutableListOf() }.add(lesson)
        }
    }

    private fun parseLesson(obj: JSONObject): Lesson? {
        val subject = firstString(obj, SUBJECT_KEYS)
        if (subject.isBlank()) return null

        val startRaw = firstString(obj, START_KEYS)
        val endRaw = firstString(obj, END_KEYS)
        val timeRaw = firstString(obj, TIME_KEYS)
        val range = parseTimeRange(timeRaw) ?: parseTimeRange(startRaw) ?: parseTimeRange(endRaw)

        val start = parseTimeToMinutes(startRaw) ?: range?.first ?: return null
        val end = parseTimeToMinutes(endRaw) ?: range?.second ?: (start + 45)
        if (end <= start) return null

        return Lesson(
            startMin = start,
            endMin = end,
            subject = subject,
            room = firstString(obj, ROOM_KEYS),
            teacher = firstString(obj, TEACHER_KEYS),
        )
    }

    private fun looksLikeLesson(obj: JSONObject): Boolean =
        firstString(obj, SUBJECT_KEYS).isNotBlank() &&
            (firstString(obj, START_KEYS).isNotBlank() || firstString(obj, TIME_KEYS).isNotBlank())

    private fun merge(
        from: Map<Weekday, MutableList<Lesson>>,
        to: MutableMap<Weekday, MutableList<Lesson>>,
    ) {
        from.forEach { (day, lessons) ->
            to.getOrPut(day) { mutableListOf() }.addAll(lessons)
        }
    }

    private fun valueByKeys(obj: JSONObject, keys: List<String>): Any? {
        val wanted = keys.map { normalizeKey(it) }.toSet()
        val iterator = obj.keys()
        while (iterator.hasNext()) {
            val key = iterator.next()
            if (normalizeKey(key) in wanted) {
                val value = obj.opt(key)
                if (value != null && value != JSONObject.NULL) return value
            }
        }
        return null
    }

    private fun firstString(obj: JSONObject, keys: List<String>): String =
        stringify(valueByKeys(obj, keys)).trim()

    private fun stringify(value: Any?): String = when (value) {
        null, JSONObject.NULL -> ""
        is String -> value
        is Number, is Boolean -> value.toString()
        is JSONArray -> (0 until value.length())
            .mapNotNull { index -> stringify(value.opt(index)).takeIf { it.isNotBlank() } }
            .joinToString(", ")
        is JSONObject -> stringify(value.opt("name")).ifBlank { stringify(value.opt("title")) }
        else -> value.toString()
    }

    private fun normalizeKey(key: String): String =
        key.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }
}
