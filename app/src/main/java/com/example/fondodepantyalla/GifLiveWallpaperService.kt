package com.example.fondodepantyalla

import android.content.Context
import android.graphics.Canvas
import android.graphics.Movie
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

class GifLiveWallpaperService : WallpaperService() {

    companion object {
        private const val PREFS_NAME = "wallpaper_prefs"
        private const val KEY_GIF_URI = "selected_gif_uri"

        fun setGifUri(context: Context, uri: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_GIF_URI, uri)
                .apply()
        }
    }

    override fun onCreateEngine(): Engine {
        return GifWallpaperEngine()
    }

    inner class GifWallpaperEngine : Engine() {
        private var movie: Movie? = null
        private var movieDuration: Int = 0
        private var startTime: Long = 0
        private val handler = Handler(Looper.getMainLooper())
        private val drawRunnable = Runnable { draw() }
        private var visible = false

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            loadGif()
        }

        private fun loadGif() {
            try {
                val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val uriString = prefs.getString(KEY_GIF_URI, null)
                
                if (uriString != null) {
                    val uri = Uri.parse(uriString)
                    val inputStream = contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        movie = Movie.decodeStream(inputStream)
                        movieDuration = movie?.duration() ?: 0
                        if (movieDuration == 0) movieDuration = 1000
                        inputStream.close()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                // Refresh the GIF in case it changed
                loadGif()
                startTime = System.currentTimeMillis()
                draw()
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            this.visible = false
            handler.removeCallbacks(drawRunnable)
        }

        override fun onDestroy() {
            super.onDestroy()
            handler.removeCallbacks(drawRunnable)
        }

        private fun draw() {
            if (movie == null) return
            
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val now = System.currentTimeMillis()
                    if (startTime == 0L) startTime = now
                    
                    val relTime = ((now - startTime) % movieDuration).toInt()
                    movie?.setTime(relTime)
                    
                    // Scale to fit screen
                    val scaleX = canvas.width.toFloat() / movie!!.width().toFloat()
                    val scaleY = canvas.height.toFloat() / movie!!.height().toFloat()
                    val scale = maxOf(scaleX, scaleY)
                    
                    canvas.save()
                    canvas.scale(scale, scale)
                    
                    // Center the GIF
                    val tx = (canvas.width / scale - movie!!.width()) / 2f
                    val ty = (canvas.height / scale - movie!!.height()) / 2f
                    
                    movie?.draw(canvas, tx, ty)
                    canvas.restore()
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
            
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                handler.postDelayed(drawRunnable, 30) // ~33 FPS for GIFs
            }
        }
    }
}
