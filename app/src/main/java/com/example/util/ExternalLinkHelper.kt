package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.text.AnnotatedString

object ExternalLinkHelper {
    fun openWebUrl(
        context: Context,
        url: String,
        clipboard: ClipboardManager,
        onFeedback: (String) -> Unit
    ) {
        val cleanUrl = url.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            clipboard.setText(AnnotatedString(cleanUrl))
            onFeedback("برنامه‌ای برای باز کردن پیوند یافت نشد؛ نشانی در حافظه کپی شد.")
        }
    }

    fun openEmail(
        context: Context,
        email: String,
        subject: String,
        clipboard: ClipboardManager,
        onFeedback: (String) -> Unit
    ) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            clipboard.setText(AnnotatedString(email))
            onFeedback("برنامه ایمیل یافت نشد؛ نشانی ایمیل در حافظه کپی شد.")
        }
    }
}
