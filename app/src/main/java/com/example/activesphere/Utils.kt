package com.example.activesphere

import android.os.Handler
import android.os.Looper

object Utils {
    fun delay(secs: Int, delayCallback: DelayCallback) {
        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed(
            { delayCallback.afterDelay() },
            (secs * 1000).toLong()
        ) // afterDelay will be executed after (secs*1000) milliseconds.
    }

    // Delay mechanism
    interface DelayCallback {
        fun afterDelay()
    }
}