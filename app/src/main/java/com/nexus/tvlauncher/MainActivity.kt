package com.nexus.tvlauncher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexusTheme { NexusApp() } }
    }
}

private data class TvApp(
    val label: String,
    val packageName: String,
    val intent: Intent
)

@Composable
fun NexusApp() {
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        val launcherQuery = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        pm.queryIntentActivities(launcherQuery, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .mapNotNull { resolved ->
                val packageName = resolved.activityInfo.packageName
                val launchIntent = pm.getLeanbackLaunchIntentForPackage(packageName)
                    ?: Intent(Intent.ACTION_MAIN).apply {
                        setClassName(packageName, resolved.activityInfo.name)
                    }
                runCatching {
                    TvApp(resolved.loadLabel(pm).toString(), packageName, launchIntent)
                }.getOrNull()
            }
            .sortedBy { it.label.lowercase() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(NexusThemeColors.top, NexusThemeColors.middle, NexusThemeColors.bottom)
                )
            )
            .padding(horizontal = 64.dp, vertical = 44.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Header()
            Text("YOUR APPS", color = NexusThemeColors.secondaryText, style = MaterialTheme.typography.labelLarge)
            if (apps.isEmpty()) {
                EmptyAppsMessage()
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(count = apps.size, key = { apps[it].packageName }) { index ->
                        AppTile(apps[index])
                    }
                }
            }
            PrivacyStatus()
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Nexus", style = MaterialTheme.typography.displaySmall)
            Text("Your TV, your way", color = NexusThemeColors.secondaryText)
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NexusThemeColors.nokiaGreen.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, NexusThemeColors.nokiaGreen.copy(alpha = 0.42f))
        ) {
            Text(
                "LOCAL",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = NexusThemeColors.nokiaGreen,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun AppTile(app: TvApp) {
    val context = LocalContext.current
    var focused by remember { mutableStateOf(false) }
    val elevation by animateDpAsState(if (focused) 10.dp else 1.dp, tween(180), label = "elevation")
    val glowAlpha by animateFloatAsState(if (focused) 1f else 0f, tween(220), label = "spotlight")
    val icon = remember(app.packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(app.packageName).toImageBitmap()
        }.getOrNull()
    }

    Box(
        modifier = Modifier
            .width(208.dp)
            .onFocusChanged { focused = it.hasFocus }
            .drawBehind {
                if (glowAlpha > 0.01f) {
                    val radius = size.maxDimension * 0.72f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NexusThemeColors.nokiaGreen.copy(alpha = 0.22f * glowAlpha),
                                NexusThemeColors.nokiaGreen.copy(alpha = 0.07f * glowAlpha),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = {
                runCatching { context.startActivity(app.intent) }
            },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).width(180.dp),
            shape = RoundedCornerShape(18.dp),
            color = if (focused) NexusThemeColors.focusCard.copy(alpha = 0.96f)
            else NexusThemeColors.card.copy(alpha = 0.90f),
            tonalElevation = elevation,
            border = if (focused) BorderStroke(2.dp, NexusThemeColors.nokiaGreen)
            else BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexusThemeColors.nokiaGreen.copy(alpha = 0.16f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (icon != null) {
                            Image(
                                bitmap = icon,
                                contentDescription = null,
                                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Text(app.label.take(1).uppercase(), color = NexusThemeColors.nokiaGreen)
                        }
                    }
                }
                Text(app.label, maxLines = 2, color = Color.White)
            }
        }
    }
}

@Composable
private fun EmptyAppsMessage() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NexusThemeColors.card.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Text(
            "No TV apps found. Apps designed for TV will appear here.",
            modifier = Modifier.padding(20.dp),
            color = Color.White
        )
    }
}

@Composable
private fun PrivacyStatus() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NexusThemeColors.card.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Privacy-first launcher", style = MaterialTheme.typography.titleMedium)
                Text("No launcher ads or analytics", color = NexusThemeColors.secondaryText)
            }
            Text("LOCAL", color = NexusThemeColors.nokiaGreen)
        }
    }
}

private fun Drawable.toImageBitmap() = run {
    val width = intrinsicWidth.takeIf { it > 0 } ?: 96
    val height = intrinsicHeight.takeIf { it > 0 } ?: 96
    val bitmap = Bitmap.createBitmap(width.coerceAtMost(256), height.coerceAtMost(256), Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    bitmap.asImageBitmap()
}

object NexusThemeColors {
    val top = Color(0xFF176B78)
    val middle = Color(0xFF10566A)
    val bottom = Color(0xFF0A3B52)
    val card = Color(0xFF1B5A68)
    val focusCard = Color(0xFF267487)
    val nokiaGreen = Color(0xFF8DEBD8)
    val secondaryText = Color(0xFFD0E7E8)
}
