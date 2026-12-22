package com.met.mainsystem.ui.livelecture

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import com.met.mainsystem.R
import java.nio.ByteBuffer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class ScreenShareState(
    val active: Boolean = false,
    val frame: Bitmap? = null,
    val failed: Boolean = false,
)

class MeetingScreenShareService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var projection: MediaProjection? = null
    private var reader: ImageReader? = null
    private var display: VirtualDisplay? = null
    private var lastFrameAt = 0L
    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            releaseCapture()
            stopSelf()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val consent = intent?.let { IntentCompat.getParcelableExtra(it, CONSENT, Intent::class.java) }
        if (consent == null || projection != null) {
            if (projection == null) stopSelf(startId)
            return START_NOT_STICKY
        }

        val title = getString(R.string.meeting_share_active)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL, title, NotificationManager.IMPORTANCE_LOW),
            )
        }
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle(title)
            .setContentText(getString(R.string.meeting_share_local))
            .setOngoing(true)
            .build()
        try {
            startForeground(NOTIFICATION_ID, notification)
            val manager = checkNotNull(getSystemService(MediaProjectionManager::class.java))
            val session = checkNotNull(manager.getMediaProjection(Activity.RESULT_OK, consent))
            projection = session
            session.registerCallback(projectionCallback, handler)

            val configuration = resources.configuration
            val longestSide = maxOf(configuration.screenWidthDp, configuration.screenHeightDp, 1)
            val width = (configuration.screenWidthDp * 480 / longestSide).coerceAtLeast(2)
            val height = (configuration.screenHeightDp * 480 / longestSide).coerceAtLeast(2)
            val imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
            reader = imageReader
            imageReader.setOnImageAvailableListener({ source ->
                source.acquireLatestImage()?.use { image ->
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastFrameAt >= 250L) {
                        lastFrameAt = now
                        val plane = image.planes[0]
                        val paddedWidth = plane.rowStride / plane.pixelStride
                        val bitmap = Bitmap.createBitmap(paddedWidth, image.height, Bitmap.Config.ARGB_8888)
                        val sourceBuffer = plane.buffer
                        val pixels = if (sourceBuffer.remaining() < bitmap.byteCount) {
                            ByteBuffer.allocate(bitmap.byteCount).apply {
                                put(sourceBuffer)
                                rewind()
                            }
                        } else {
                            sourceBuffer
                        }
                        bitmap.copyPixelsFromBuffer(pixels)
                        val frame = Bitmap.createBitmap(bitmap, 0, 0, image.width, image.height)
                        if (frame !== bitmap) bitmap.recycle()
                        shareState.value = ScreenShareState(active = true, frame = frame)
                    }
                }
            }, handler)
            display = checkNotNull(session.createVirtualDisplay(
                "UniMate local meeting", width, height, configuration.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, imageReader.surface, null, handler,
            ))
            shareState.value = ScreenShareState(active = true)
        } catch (_: IllegalStateException) {
            releaseCapture(failed = true)
            stopSelf()
        } catch (_: SecurityException) {
            releaseCapture(failed = true)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        releaseCapture(failed = shareState.value.failed)
        super.onDestroy()
    }

    private fun releaseCapture(failed: Boolean = false) {
        display?.release()
        display = null
        reader?.setOnImageAvailableListener(null, null)
        reader?.close()
        reader = null
        projection?.unregisterCallback(projectionCallback)
        projection?.stop()
        projection = null
        shareState.value = ScreenShareState(failed = failed)
    }

    companion object {
        private const val CHANNEL = "local_meeting_screen_share"
        private const val NOTIFICATION_ID = 310
        private const val CONSENT = "screen_capture_consent"
        private val shareState = MutableStateFlow(ScreenShareState())
        internal val state = shareState.asStateFlow()

        internal fun start(context: Context, consent: Intent) {
            shareState.value = ScreenShareState(active = true)
            try {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, MeetingScreenShareService::class.java).putExtra(CONSENT, consent),
                )
            } catch (_: IllegalStateException) {
                shareState.value = ScreenShareState(failed = true)
            } catch (_: SecurityException) {
                shareState.value = ScreenShareState(failed = true)
            }
        }

        internal fun stop(context: Context) {
            context.stopService(Intent(context, MeetingScreenShareService::class.java))
            shareState.value = ScreenShareState()
        }
    }
}
