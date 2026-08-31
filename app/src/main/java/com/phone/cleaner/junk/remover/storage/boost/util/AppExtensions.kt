package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.example.common.showToast

fun Context.getAppLink() = "https://play.google.com/store/apps/details?id=${this.packageName}"
fun Context.shareApp() = "${resources.getString(R.string.app_name)}: ${getAppLink()}"
val SmartCleaningButtonHalfHeight = 24.dp


const val PRIVACY_POLICY = "https://sites.google.com/view/smart-phone-cleaner-booster/home"
const val TERMS_OF_USE = "https://appserstechapps.blogspot.com/p/privacy-policy-1.html"

fun Context.contact() {
    try {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:") // Only email apps should handle this
            putExtra(
                Intent.EXTRA_EMAIL, arrayOf("slife0667@gmail.com")
            )
            putExtra(Intent.EXTRA_SUBJECT, resources.getString(R.string.app_name))
        }
        startActivity(emailIntent)
    } catch (e: ActivityNotFoundException) {
        showToast(getString(R.string.error_not_found))
    }
}