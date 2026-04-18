package space.linuxct.vibe.pastinag.presentation

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import org.json.JSONArray
import space.linuxct.vibe.pastinag.complication.ComplicationReceiver
import space.linuxct.vibe.pastinag.presentation.theme.PastiNagTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = getSharedPreferences(ComplicationReceiver.PREFS_NAME, Context.MODE_PRIVATE)
            val timestampsStr = prefs.getString(ComplicationReceiver.KEY_TIMESTAMPS, "[]")
            val timestamps = mutableListOf<Long>()
            try {
                val array = JSONArray(timestampsStr)
                for (i in 0 until array.length()) {
                    timestamps.add(array.optLong(i))
                }
            } catch (e: Exception) {}
            // Order from newest to oldest
            timestamps.reverse()

            WearApp(timestamps)
        }
    }
}

@Composable
fun WearApp(timestamps: List<Long>) {
    PastiNagTheme {
        AppScaffold {
            val listState = rememberTransformingLazyColumnState()
            val transformationSpec = rememberTransformationSpec()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            ScreenScaffold(
                scrollState = listState
            ) { contentPadding ->
                TransformingLazyColumn(contentPadding = contentPadding, state = listState) {
                    item {
                        ListHeader(
                            modifier = Modifier.fillMaxWidth().transformedHeight(this, transformationSpec),
                            transformation = SurfaceTransformation(transformationSpec),
                        ) {
                            Text(text = "Tap History")
                        }
                    }
                    if (timestamps.isEmpty()) {
                        item {
                            Text("No taps recorded yet.", modifier = Modifier.fillMaxWidth())
                        }
                    } else {
                        items(timestamps.size) { index ->
                            val time = timestamps[index]
                            Button(onClick = { }, modifier = Modifier.fillMaxWidth()) {
                                Text(dateFormat.format(Date(time)))
                            }
                        }
                    }
                }
            }
        }
    }
}