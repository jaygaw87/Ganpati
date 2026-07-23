package com.example.ui.utils

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

object LocalizationHelper {
    fun getLocalizedText(context: Context, key: String, default: String): String {
        val resId = context.resources.getIdentifier(key, "string", context.packageName)
        return if (resId != 0) {
            context.getString(resId)
        } else {
            default
        }
    }
}

@Composable
fun localizedString(key: String, default: String): String {
    val context = LocalContext.current
    return LocalizationHelper.getLocalizedText(context, key, default)
}
