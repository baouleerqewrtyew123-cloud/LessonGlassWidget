package com.glassschool.widget

import com.glassschool.widget.ai.AiException
import com.glassschool.widget.ai.AiScheduleParser
import com.glassschool.widget.data.Weekday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AiScheduleParserTest {
    @Test
    fun parsesMarkdownFencedSchemaAnswer() {
        val raw = """
            Вот распознанное расписание:
            ```json
            {
              "days": [
                {
                  "day": "monday",
                  "lessons": [
                    {"start": "08:30", "end": "09:15", "subject": "Алгебра", "room": "204", "teacher": "Иванова И.И."},
                    {"start": "09:25", "end": "10:10", "subject": "Физика", "room": "305"}
                  ]
                },
                {"day": "вторник", "lessons": [
                  {"start": "08:00", "end": "08:45", "subject": "История", "room": "101"}
                ]}
              ]
            }
            ```
            Готово.
        """.trimIndent()

        val schedule = AiScheduleParser.parse(raw)
        assertEquals(3, schedule.totalLessons)
        val monday = schedule.lessonsFor(Weekday.MONDAY)
        assertEquals(2, monday.size)
        assertEquals("08:30", monday[0].startTime)
        assertEquals("09:15", monday[0].endTime)
        assertEquals("Алгебра", monday[0].subject)
        assertEquals("204", monday[0].room)
        assertEquals("Иванова И.И.", monday[0].teacher)
        assertEquals("09:25", monday[1].startTime)
        assertEquals("Физика", monday[1].subject)
        assertEquals(1, schedule.lessonsFor(Weekday.TUESDAY).size)
        assertEquals("История", schedule.lessonsFor(Weekday.TUESDAY)[0].subject)
    }

    @Test
    fun parsesDayKeyedScheduleWithLooseKeysAndTimeRanges() {
        val raw = """
            {
              "schedule": {
                "Пн": [
                  {"name": "Геометрия", "time": "8.30 - 9.15", "room": "12", "teacher": "Сидоров"},
                  {"name": "Химия", "time": "9:25–10:10", "cabinet": "Хим-1"}
                ],
                "ср": [
                  {"subject": "Биология", "begin": "10:15", "finish": "11:00", "classroom": "33"}
                ]
              }
            }
        """.trimIndent()

        val schedule = AiScheduleParser.parse(raw)
        assertEquals(3, schedule.totalLessons)
        val monday = schedule.lessonsFor(Weekday.MONDAY)
        assertEquals(2, monday.size)
        assertEquals(510, monday[0].startMin)
        assertEquals(555, monday[0].endMin)
        assertEquals("Геометрия", monday[0].subject)
        assertEquals("12", monday[0].room)
        assertEquals("Сидоров", monday[0].teacher)
        assertEquals("Химия", monday[1].subject)
        assertEquals("Хим-1", monday[1].room)
        assertEquals("Биология", schedule.lessonsFor(Weekday.WEDNESDAY)[0].subject)
    }

    @Test
    fun parsesRootArrayAndSecondsInTimeAndDefaultsMissingEnd() {
        val raw = """
            [
              {
                "weekday": "вторник",
                "classes": [
                  {"subject": "Химия", "start_time": "09:00:00", "end_time": "09:45:00", "class": "12"},
                  {"subject": "Черчение", "start_time": "10:00", "room": "7"}
                ]
              }
            ]
        """.trimIndent()

        val schedule = AiScheduleParser.parse(raw)
        val tuesday = schedule.lessonsFor(Weekday.TUESDAY)
        assertEquals(2, tuesday.size)
        assertEquals(540, tuesday[0].startMin)
        assertEquals(585, tuesday[0].endMin)
        assertEquals("12", tuesday[0].room)
        assertEquals(600, tuesday[1].startMin)
        assertEquals(645, tuesday[1].endMin)
        assertEquals("Черчение", tuesday[1].subject)
    }

    @Test
    fun parsesDeeplyNestedWrapperAndNumericDay() {
        val raw = """
            {
              "data": {
                "timetable": [
                  {"day": 5, "lessons": [{"subject": "Обществознание", "start": "08:00", "end": "08:45"}]}
                ]
              }
            }
        """.trimIndent()

        val schedule = AiScheduleParser.parse(raw)
        assertEquals(1, schedule.totalLessons)
        assertEquals("Обществознание", schedule.lessonsFor(Weekday.FRIDAY)[0].subject)
    }

    @Test
    fun extractJson_findsBalancedObjectInProse() {
        val raw = "text {not json} then ```json\n{\"days\":[{\"day\":\"monday\",\"lessons\":[{\"subject\":\"Право\",\"time\":\"08:00-08:45\"}]}]}\n``` end"
        val json = AiScheduleParser.extractJson(raw)
        assertTrue(json != null && json.startsWith("{"))
        assertEquals(1, AiScheduleParser.parse(raw).totalLessons)
    }

    @Test
    fun emptyDaysOrNonJson_throwAiException() {
        assertThrows(AiException::class.java) {
            AiScheduleParser.parse("""{"days": []}""")
        }
        assertThrows(AiException::class.java) {
            AiScheduleParser.parse("Не могу распознать это фото")
        }
    }
}
