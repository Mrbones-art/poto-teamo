package com.example.fondodepantyalla

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

class MyLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return MyWallpaperEngine()
    }

    inner class MyWallpaperEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val drawRunnable = Runnable { draw() }
        private var visible = false
        private var offset = 0f

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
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
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    canvas.drawColor(Color.parseColor("#121212")) // Dark background
                    
                    val paint = Paint().apply {
                        color = Color.parseColor("#BB86FC") // Material Purple
                        style = Paint.Style.STROKE
                        strokeWidth = 10f
                        isAntiAlias = true
                    }
                    
                    val centerX = canvas.width / 2f
                    val centerY = canvas.height / 2f
                    val radius = 200f + (kotlin.math.sin(offset) * 50f)
                    
                    canvas.drawCircle(centerX, centerY, radius, paint)
                    
                    offset += 0.05f
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas)
                }
            }
            
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                handler.postDelayed(drawRunnable, 16) // ~60 FPS
            }
        }
    }
}
