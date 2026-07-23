package com.example

import android.app.Application

class DevotionalApplication : Application() {
    override fun getAttributionTag(): String? {
        return "devotional_attribution"
    }
}
