package com.countdown.widgets.data

import org.json.JSONObject

data class Photo(val path: String, val name: String, val cx: Float = 0f, val cy: Float = 0f, val cw: Float = 1f, val ch: Float = 1f)

data class TaskItem(
    val text: String,
    val done: Boolean,
    val rem: Boolean = false,
    val date: String = "",
    val time: String = "",
    val rep: String = "none",
    val list: Int = 0,
    val id: Long = 0L,
    val lastFired: Long = 0L
)

/** Thin wrapper over the JSON the editor saves. Field names match www/index.html. */
class WidgetConfig(val raw: JSONObject) {
    val id: Int get() = raw.optInt("id", 0)
    val type: String get() = raw.optString("type", "text")
    val appWidgetId: Int get() = raw.optInt("appWidgetId", 0)

    fun str(k: String, d: String = ""): String = raw.optString(k, d)
    fun int(k: String, d: Int = 0): Int = raw.optInt(k, d)
    fun long(k: String, d: Long = 0L): Long = raw.optLong(k, d)
    fun dbl(k: String, d: Double = 0.0): Double = raw.optDouble(k, d)
    fun bool(k: String, d: Boolean = false): Boolean = raw.optBoolean(k, d)
    fun unit(k: String): Boolean = raw.optJSONObject("units")?.optBoolean(k, false) ?: false

    val photos: List<Photo>
        get() {
            val a = raw.optJSONArray("photos") ?: return emptyList()
            return (0 until a.length()).map {
                val o = a.optJSONObject(it)
                val cr = o?.optJSONObject("crop")
                                Photo(o?.optString("path", "") ?: "", o?.optString("name", "") ?: "",
                                    (cr?.optDouble("x", 0.0) ?: 0.0).toFloat().coerceIn(0f, 0.95f),
                                    (cr?.optDouble("y", 0.0) ?: 0.0).toFloat().coerceIn(0f, 0.95f),
                                    (cr?.optDouble("w", 1.0) ?: 1.0).toFloat().coerceIn(0.05f, 1f),
                                    (cr?.optDouble("h", 1.0) ?: 1.0).toFloat().coerceIn(0.05f, 1f))
            }
        }

    val tasks: List<TaskItem>
            get() {
                val a = raw.optJSONArray("items") ?: return emptyList()
                return (0 until a.length()).map {
                    val o = a.optJSONObject(it)
                    TaskItem(
                                            o?.optString("t", "") ?: "",
                                            o?.optBoolean("d", false) ?: false,
                                            o?.optBoolean("rem", false) ?: false,
                                            o?.optString("date", "") ?: "",
                                            o?.optString("time", "") ?: "",
                                            o?.optString("rep", "none") ?: "none",
                                            o?.optInt("l", 0) ?: 0,
                                            o?.optLong("i", 0L) ?: 0L,
                                            o?.optLong("rl", 0L) ?: 0L
                                        )
                }
            }

        val lists: List<String>
                get() {
                    val a = raw.optJSONArray("lists") ?: return listOf("To-do")
                    val out = (0 until a.length()).map { a.optString(it, "") }
                    return if (out.isEmpty()) listOf("To-do") else out
                }

            companion object {
        fun parse(s: String): WidgetConfig? = try {
            WidgetConfig(JSONObject(s))
        } catch (e: Exception) {
            null
        }
    }

}
