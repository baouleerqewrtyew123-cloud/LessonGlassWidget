package com.lessonglass.widget.data

import org.json.JSONArray
import org.json.JSONObject

/** Local, stable JSON format used by SharedPreferences and unit tests. */
object ScheduleJson {
    fun encode(schedule: Schedule): String {
        val clean = schedule.sanitized()
        val days = JSONArray()
        Weekday.entries.forEach { day ->
            val lessons = clean.lessonsFor(day)
            if (lessons.isNotEmpty()) {
                val dayObject = JSONObject()
                dayObject.put("day", day.name.lowercase())
                val lessonArray = JSONArray()
                lessons.forEach { lesson ->
                    lessonArray.put(
                        JSONObject()
                            .put("start", lesson.startTime)
                            .put("end", lesson.endTime)
                            .put("subject", lesson.subject)
                            .put("room", lesson.room)
                            .put("teacher", lesson.teacher),
                    )
                }
                dayObject.put("lessons", lessonArray)
                days.put(dayObject)
            }
        }
        return JSONObject().put("days", days).toString()
    }

    fun decode(raw: String?): Schedule {
        if (raw.isNullOrBlank()) return Schedule()
        return runCatching {
            val days = JSONObject(raw).optJSONArray("days") ?: return Schedule()
            val result = linkedMapOf<Weekday, List<Lesson>>()
            for (i in 0 until days.length()) {
                val dayObject = days.optJSONObject(i) ?: continue
                val day = Weekday.parse(dayObject.optString("day")) ?: continue
                val lessonArray = dayObject.optJSONArray("lessons") ?: continue
                val lessons = buildList {
                    for (j in 0 until lessonArray.length()) {
                        val item = lessonArray.optJSONObject(j) ?: continue
                        val start = parseTimeToMinutes(item.optString("start")) ?: continue
                        val end = parseTimeToMinutes(item.optString("end")) ?: continue
                        val subject = item.optString("subject").trim()
                        if (subject.isEmpty() || end <= start) continue
                        add(
                            Lesson(
                                startMin = start,
                                endMin = end,
                                subject = subject,
                                room = item.optString("room").trim(),
                                teacher = item.optString("teacher").trim(),
                            ),
                        )
                    }
                }
                if (lessons.isNotEmpty()) {
                    result[day] = result[day].orEmpty() + lessons
                }
            }
            Schedule(result).sanitized()
        }.getOrDefault(Schedule())
    }
}
