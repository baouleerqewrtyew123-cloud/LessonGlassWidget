package com.glassschool.widget.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Local JSON format for user-defined school vacation dates. */
object VacationJson {
    fun encode(periods: List<VacationPeriod>): String {
        val array = JSONArray()
        VacationCalendar.sanitize(periods).forEach { period ->
            array.put(
                JSONObject()
                    .put("start", period.start.toString())
                    .put("end", period.end.toString())
                    .put("title", period.title),
            )
        }
        return JSONObject().put("vacations", array).toString()
    }

    fun decode(raw: String?): List<VacationPeriod> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONObject(raw).optJSONArray("vacations") ?: return emptyList()
            val periods = buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val start = runCatching { LocalDate.parse(item.optString("start")) }.getOrNull()
                        ?: continue
                    val end = runCatching { LocalDate.parse(item.optString("end")) }.getOrNull()
                        ?: continue
                    add(
                        VacationPeriod(
                            start = start,
                            end = end,
                            title = item.optString("title"),
                        ),
                    )
                }
            }
            VacationCalendar.sanitize(periods)
        }.getOrDefault(emptyList())
    }
}
