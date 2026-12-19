package com.example.asdscreening.data

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import com.example.asdscreening.input.PenSample
import com.example.asdscreening.ui.screens.SessionConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Логгер одной пробы. Формат — раздел 5 ТЗ:
 *   файл кинематики  [subject_id]_[trial_type]_[timestamp].csv
 *   метаданные       session_metadata.csv (строка добавляется при смене subject/возраста/руки)
 * Строки копятся в памяти и пишутся на диск при выходе из пробы (finish()).
 * Папка: Android/data/<пакет>/files/sessions/ (доступна по USB и в Device File Explorer).
 *
 * TODO: gaze_x/gaze_y пока пустые — заполнит модуль айтрекинга.
 */
class TrialLogger(
    context: Context,
    private val session: SessionConfig,
    private val trialType: String,   // например "praxis_pattern"
) {
    private val appContext = context.applicationContext
    private val startUptime = SystemClock.uptimeMillis()
    private val startDate = Date()
    private val rows = StringBuilder()
    private var rowCount = 0
    private var finished = false

    // для оценки реальной частоты: интервалы между соседними MOVE внутри одного штриха
    private val dts = ArrayList<Int>()
    private var lastMoveTime = -1L

    fun log(s: PenSample, isError: Boolean) {
        val t = s.eventTimeMs - startUptime
        rows.append(
            String.format(
                Locale.US, "%d,%s,%s,%.2f,%.2f,%.3f,%.1f,,,%d\n",
                t, trialType, s.type, s.x, s.y, s.pressure, s.tiltDeg, if (isError) 1 else 0,
            )
        )
        rowCount++
        if (s.type == "MOVE") {
            if (lastMoveTime >= 0) dts.add((s.eventTimeMs - lastMoveTime).toInt())
            lastMoveTime = s.eventTimeMs
        } else {
            lastMoveTime = -1L
        }
    }

    /** Вызывать при выходе из пробы. Безопасно вызывать повторно. */
    fun finish() {
        if (finished) return
        finished = true
        logStats()
        if (rowCount == 0) return   // ребёнок ничего не рисовал — пустой файл не создаём

        val dir = sessionsDir(appContext)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(startDate)
        val fileName = "${safe(session.subjectId)}_${trialType}_$stamp.csv"
        val data = HEADER + rows.toString()

        // метаданные считаем здесь (читаем состояние настроек в UI-потоке), пишем в фоне
        val metaKey = "${session.subjectId}|${session.ageMonths}|${session.hand}"
        val metaLine = if (session.lastMetaKey != metaKey) {
            session.lastMetaKey = metaKey
            listOf(
                session.subjectId, session.ageMonths, session.gender, handCode(session.hand),
                session.diagnosisGroup,
                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(startDate),
                "${Build.MANUFACTURER} ${Build.MODEL}",
            ).joinToString(",") { csv(it) } + "\n"
        } else null

        IO.execute {
            try {
                File(dir, fileName).writeText(data)
                if (metaLine != null) {
                    val meta = File(dir, "session_metadata.csv")
                    if (!meta.exists()) meta.writeText(META_HEADER)
                    meta.appendText(metaLine)
                }
                Log.i(TAG, "saved ${File(dir, fileName).absolutePath} ($rowCount rows)")
            } catch (e: Exception) {
                Log.e(TAG, "failed to save CSV", e)
            }
        }
    }

    private fun logStats() {
        if (dts.isEmpty()) return
        val sorted = dts.sorted()
        val median = sorted[sorted.size / 2]
        val p95 = sorted[(sorted.size * 0.95).toInt().coerceAtMost(sorted.size - 1)]
        val mean = dts.average()
        Log.i(
            TAG,
            "trial=$trialType rows=$rowCount moves=${dts.size + 1} dt_ms: median=$median p95=$p95 " +
                "mean=${"%.2f".format(Locale.US, mean)} -> ~${"%.0f".format(Locale.US, 1000.0 / mean)} Hz",
        )
    }

    private fun handCode(hand: String) = when (hand) { "Левая" -> "L"; "Правая" -> "R"; else -> "A" }
    private fun safe(s: String) = s.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "unknown" }
    private fun csv(s: String) = if (s.any { it == ',' || it == '"' || it == '\n' }) "\"" + s.replace("\"", "\"\"") + "\"" else s

    companion object {
        private const val TAG = "InputEngine"
        private const val HEADER =
            "timestamp_ms,trial_id,event_type,x_coord,y_coord,pressure,tilt_angle,gaze_x,gaze_y,is_error\n"
        private const val META_HEADER =
            "subject_id,age_months,gender,dominant_hand,diagnosis_group,session_date,device_model\n"
        private val IO = Executors.newSingleThreadExecutor()

        fun sessionsDir(context: Context): File {
            val base = context.getExternalFilesDir("sessions") ?: File(context.filesDir, "sessions")
            base.mkdirs()
            return base
        }
    }
}
