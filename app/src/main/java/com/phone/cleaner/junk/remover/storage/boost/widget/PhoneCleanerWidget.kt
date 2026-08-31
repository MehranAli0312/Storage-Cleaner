package com.phone.cleaner.junk.remover.storage.boost.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentHeight
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

class PhoneCleanerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: androidx.glance.GlanceId) {
        val junkSizeBytes = PhoneCleanerWidgetStorage.getJunkSizeBytes(context)
        provideContent {
            PhoneCleanerWidgetContent(junkSizeBytes = junkSizeBytes)
        }
    }
}

@Composable
private fun PhoneCleanerWidgetContent(junkSizeBytes: Long) {
    val context = LocalContext.current
    val openJunkCleaner = actionStartActivity(WidgetNavigation.createJunkCleanerIntent(context))
    val cleanSizeText = junkSizeBytes.formatStorageSize()

    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .wrapContentHeight()
            .cornerRadius(16.dp)
            .background(ColorProvider(Color.White, Color.White))
            .clickable(openJunkCleaner)
            .padding(12.dp),
    ) {
        Column(modifier = GlanceModifier.fillMaxWidth()) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.phone_cleaner),
                    contentDescription = null,
                    modifier = GlanceModifier.size(48.dp),
                )

                Spacer(GlanceModifier.width(12.dp))

                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = context.getString(R.string.widget_phone_cleaner),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = context.getString(R.string.widget_phone_cleaner_desc),
                        style = TextStyle(
                            fontSize = 12.sp,
                        ),
                    )
                }
            }

            Spacer(GlanceModifier.height(12.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(12.dp)
                    .background(
                        ColorProvider(
                            AppMainColor,
                            AppMainColor,
                        ),
                    )
                    .clickable(openJunkCleaner)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = context.getString(R.string.widget_clean_size, cleanSizeText),
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = ColorProvider(Color.White, Color.White),
                    ),
                )
            }
        }
    }
}

class PhoneCleanerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PhoneCleanerWidget()
}
