package space.linuxct.vibe.pastinag.complication

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.PhotoImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService

class TrackerComplicationService : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return createComplicationData(type, false)
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val prefs = getSharedPreferences(ComplicationReceiver.PREFS_NAME, Context.MODE_PRIVATE)
        val isTransparent = prefs.getBoolean(ComplicationReceiver.KEY_IS_TRANSPARENT, false)

        return createComplicationData(request.complicationType, isTransparent)
    }

    private fun createComplicationData(type: ComplicationType, isTransparent: Boolean): ComplicationData? {
        val tapIntent = Intent(this, ComplicationReceiver::class.java)
        val tapPendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        if (isTransparent) {
            paint.color = Color.TRANSPARENT
        } else {
            paint.color = Color.RED
        }
        canvas.drawRect(0f, 0f, 100f, 100f, paint)

        val icon = Icon.createWithBitmap(bitmap)
        val contentDescription = PlainComplicationText.Builder("Tracker").build()

        return when (type) {
            ComplicationType.PHOTO_IMAGE -> {
                PhotoImageComplicationData.Builder(
                    photoImage = icon,
                    contentDescription = contentDescription
                )
                .setTapAction(tapPendingIntent)
                .build()
            }
            ComplicationType.SMALL_IMAGE -> {
                val smallImage = SmallImage.Builder(
                    image = icon,
                    type = SmallImageType.PHOTO
                ).build()
                
                SmallImageComplicationData.Builder(
                    smallImage = smallImage,
                    contentDescription = contentDescription
                )
                .setTapAction(tapPendingIntent)
                .build()
            }
            else -> null
        }
    }
}
