package dev.hyperdesk

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.FrameLayout

/** Video wallpaper under the stage, clipped so it never covers a window. */
class VideoRoot(ctx: Context, private val stage: StageView, private val area: android.graphics.Rect) : FrameLayout(ctx) {
    private var video: TextureView? = null
    private var player: MediaPlayer? = null
    private var ready = false
    var fullscreen = false
        set(v) { field = v; updatePlayback() }

    private fun updatePlayback() {
        val p = player ?: return
        if (!ready) return
        val covered = fullscreen || stage.wins.any { it.maximized || it.rect.contains(area) }
        if (covered && p.isPlaying) p.pause() else if (!covered && !p.isPlaying) p.start()
    }

    init {
        addView(stage)
        stage.onScene = { invalidate(); updatePlayback() }
        reload()
    }

    fun reload() {
        video?.let { removeView(it) }
        video = null
        val on = Prefs.wallpaper == -3 && Wallpaper.video.exists()
        stage.setVideo(on)
        if (!on) return
        val view = TextureView(context)
        view.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            private var surface: Surface? = null

            override fun onSurfaceTextureAvailable(t: SurfaceTexture, w: Int, h: Int) {
                val s = Surface(t)
                surface = s
                try {
                    player = MediaPlayer().apply {
                        setDataSource(Wallpaper.video.path)
                        setSurface(s)
                        isLooping = true
                        setVolume(0f, 0f)
                        setOnVideoSizeChangedListener { _, vw, vh -> crop(view, vw, vh) }
                        setOnPreparedListener { ready = true; it.start(); updatePlayback() }
                        setOnErrorListener { _, _, _ -> stage.setVideo(false); true }
                        prepareAsync()
                    }
                } catch (_: Exception) {
                    stage.setVideo(false)
                }
            }

            override fun onSurfaceTextureDestroyed(t: SurfaceTexture): Boolean {
                ready = false
                player?.release()
                player = null
                surface?.release()
                surface = null
                return true
            }

            override fun onSurfaceTextureSizeChanged(t: SurfaceTexture, w: Int, h: Int) {}
            override fun onSurfaceTextureUpdated(t: SurfaceTexture) {}
        }
        video = view
        addView(view, 0)
    }

    /** Fill the screen without stretching. */
    private fun crop(v: TextureView, vw: Int, vh: Int) {
        if (vw <= 0 || vh <= 0 || v.width <= 0 || v.height <= 0) return
        val scale = maxOf(v.width / vw.toFloat(), v.height / vh.toFloat())
        v.setTransform(Matrix().apply { setScale(vw * scale / v.width, vh * scale / v.height, v.width / 2f, v.height / 2f) })
    }

    override fun drawChild(canvas: Canvas, child: View, drawingTime: Long): Boolean {
        if (child !== video) return super.drawChild(canvas, child, drawingTime)
        canvas.save()
        canvas.clipRect(area)
        for (w in stage.wins) canvas.clipOutRect(w.rect)
        val more = super.drawChild(canvas, child, drawingTime)
        canvas.restore()
        return more
    }
}
