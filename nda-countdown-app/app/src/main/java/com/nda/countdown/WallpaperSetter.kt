package com.nda.countdown

import android.app.WallpaperManager
import android.content.Context

object WallpaperSetter {
    fun apply(ctx: Context) {
        val prefs = ctx.getSharedPreferences("nda", Context.MODE_PRIVATE)
        var flags = 0
        if (prefs.getBoolean("home", true)) flags = flags or WallpaperManager.FLAG_SYSTEM
        if (prefs.getBoolean("lock", true)) flags = flags or WallpaperManager.FLAG_LOCK
        if (flags == 0) return
        val dm = ctx.resources.displayMetrics
        val bmp = Countdown.render(ctx, dm.widthPixels, dm.heightPixels)
        WallpaperManager.getInstance(ctx).setBitmap(bmp, null, true, flags)
        bmp.recycle()
    }
}
