
package com.alaatech.days90

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object HabitStore {
    private const val PREFS = "days90_prefs"
    private const val KEY = "habits"

    fun load(context: Context): MutableList<Habit> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, null) ?: return mutableListOf()

        return try {
            val array = JSONArray(raw)
            MutableList(array.length()) { index ->
                val item = array.getJSONObject(index)
                val days = mutableSetOf<Int>()
                val dayArray = item.optJSONArray("days") ?: JSONArray()
                for (i in 0 until dayArray.length()) {
                    days.add(dayArray.getInt(i))
                }

                Habit(
                    id = item.getInt("id"),
                    name = item.getString("name"),
                    completed = item.optBoolean("completed", false),
                    reminderEnabled = item.optBoolean("enabled", false),
                    reminderHour = item.optInt("hour", 20),
                    reminderMinute = item.optInt("minute", 0),
                    reminderDays = days
                )
            }
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    fun save(context: Context, habits: List<Habit>) {
        val array = JSONArray()

        habits.forEach { habit ->
            val item = JSONObject()
            item.put("id", habit.id)
            item.put("name", habit.name)
            item.put("completed", habit.completed)
            item.put("enabled", habit.reminderEnabled)
            item.put("hour", habit.reminderHour)
            item.put("minute", habit.reminderMinute)

            val days = JSONArray()
            habit.reminderDays.forEach { days.put(it) }
            item.put("days", days)

            array.put(item)
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, array.toString())
            .apply()
    }
}
