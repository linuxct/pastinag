package space.linuxct.vibe.pastinag.complication

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import org.json.JSONArray
import space.linuxct.vibe.pastinag.presentation.MainActivity

class ComplicationReceiver : BroadcastReceiver() {
    companion object {
        const val PREFS_NAME = "TrackerPrefs"
        const val KEY_LAST_CLICK_TIME = "last_click_time"
        const val KEY_IS_TRANSPARENT = "is_transparent"
        const val KEY_TIMESTAMPS = "timestamps"
        const val DOUBLE_TAP_TIMEOUT_MS = 500L
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentTime = System.currentTimeMillis()
        val lastClickTime = prefs.getLong(KEY_LAST_CLICK_TIME, 0L)

        if (currentTime - lastClickTime < DOUBLE_TAP_TIMEOUT_MS) {
            // Double tap
            Log.d("ComplicationReceiver", "Double tap detected")
            
            // To ensure we don't treat the third tap as a double tap immediately, reset time
            prefs.edit().putLong(KEY_LAST_CLICK_TIME, 0L).apply()
            
            val activityIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            context.startActivity(activityIntent)
        } else {
            // Single tap (also gets triggered on first tap of a double tap)
            Log.d("ComplicationReceiver", "Single tap detected")
            
            // Log timestamp
            val timestampsStr = prefs.getString(KEY_TIMESTAMPS, "[]")
            val jsonArray = try {
                JSONArray(timestampsStr)
            } catch (e: Exception) {
                JSONArray()
            }
            
            var shouldAdd = true
            if (jsonArray.length() > 0) {
                val lastEntryTime = jsonArray.optLong(jsonArray.length() - 1, 0L)
                val lastCal = java.util.Calendar.getInstance().apply { timeInMillis = lastEntryTime }
                val currentCal = java.util.Calendar.getInstance().apply { timeInMillis = currentTime }
                
                if (lastCal.get(java.util.Calendar.YEAR) == currentCal.get(java.util.Calendar.YEAR) &&
                    lastCal.get(java.util.Calendar.DAY_OF_YEAR) == currentCal.get(java.util.Calendar.DAY_OF_YEAR)) {
                    shouldAdd = false
                }
            }
            
            if (shouldAdd) {
                jsonArray.put(currentTime)
            }
            
            // Ensure max 15 items. If more, keep newest 15. The newest are at the end.
            val finalArray = JSONArray()
            val startIdx = if (jsonArray.length() > 15) jsonArray.length() - 15 else 0
            for (i in startIdx until jsonArray.length()) {
                finalArray.put(jsonArray.optLong(i))
            }
            
            prefs.edit()
                .putLong(KEY_LAST_CLICK_TIME, currentTime)
                .putBoolean(KEY_IS_TRANSPARENT, true)
                .putString(KEY_TIMESTAMPS, finalArray.toString())
                .apply()
                
            // Request complication update
            val componentName = ComponentName(context, TrackerComplicationService::class.java)
            val updateRequester = ComplicationDataSourceUpdateRequester.create(context, componentName)
            updateRequester.requestUpdateAll()
        }
    }
}
