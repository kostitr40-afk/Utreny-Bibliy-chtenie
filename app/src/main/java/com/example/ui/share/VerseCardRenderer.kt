package com.example.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

enum class VerseCardStyle {
    DAWN, NIGHT
}

/**
 * Generates clean, high-contrast PNG verse postcards completely offline via Canvas + StaticLayout
 * (API 24+). Shares through FileProvider with zero storage permissions.
 */
object VerseCardRenderer {

    private const val WIDTH = 1080
    private const val HEIGHT = 1080

    fun renderPostcard(
        title: String,
        verseText: String,
        reference: String,
        footer: String = "Твоё утро с Библией",
        style: VerseCardStyle = VerseCardStyle.DAWN
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgTop: Int
        val bgBottom: Int
        val accent: Int
        val textColor: Int
        val subColor: Int
        val frameColor: Int

        if (style == VerseCardStyle.DAWN) {
            bgTop = Color.parseColor("#FFF8EB")
            bgBottom = Color.parseColor("#F1DFC0")
            accent = Color.parseColor("#9C6B16")
            textColor = Color.parseColor("#2A2115")
            subColor = Color.parseColor("#6E5634")
            frameColor = Color.argb(95, 156, 107, 22)
        } else {
            bgTop = Color.parseColor("#111728")
            bgBottom = Color.parseColor("#1D2640")
            accent = Color.parseColor("#E3B857")
            textColor = Color.parseColor("#F7F3EA")
            subColor = Color.parseColor("#C7BA9B")
            frameColor = Color.argb(110, 227, 184, 87)
        }

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                bgTop, bgBottom, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        // Subtle sacred radial glow behind cross
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(
                WIDTH / 2f, 175f, 320f,
                Color.argb(if (style == VerseCardStyle.DAWN) 55 else 42, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(WIDTH / 2f, 175f, 320f, glowPaint)

        // Elegant inset border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = frameColor
            this.style = Paint.Style.STROKE
            this.strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(56f, 56f, WIDTH - 56f, HEIGHT - 56f), 42f, 42f, borderPaint)

        // Small minimalist cross emblem at top
        val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
        }
        val cx = WIDTH / 2f
        canvas.drawLine(cx, 128f, cx, 198f, crossPaint)
        canvas.drawLine(cx - 24f, 152f, cx + 24f, 152f, crossPaint)

        // Header label (e.g., "Золотой стих дня")
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subColor
            textSize = 30f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(title.uppercase(), cx, 256f, headerPaint)

        // Decorative thin divider
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frameColor
            strokeWidth = 2f
        }
        canvas.drawLine(cx - 72f, 286f, cx + 72f, 286f, dividerPaint)

        // Verse quote (dynamically sized to stay crisp inside the frame)
        val cleanText = "«${verseText.trim().removeSurrounding("«", "»")}»"
        val maxQuoteWidth = WIDTH - 208
        val textSize = when {
            cleanText.length > 260 -> 36f
            cleanText.length > 180 -> 42f
            cleanText.length > 110 -> 48f
            else -> 54f
        }
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            this.textSize = textSize
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(
            cleanText, 0, cleanText.length, quotePaint, maxQuoteWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1.18f)
            .setIncludePad(false)
            .build()

        val availableCenterY = 582f
        val topY = (availableCenterY - layout.height / 2f).coerceIn(318f, 480f)
        canvas.save()
        canvas.translate((WIDTH - maxQuoteWidth) / 2f, topY)
        layout.draw(canvas)
        canvas.restore()

        // Reference line
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            this.textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
        val refY = (topY + layout.height + 76f).coerceAtMost(HEIGHT - 178f)
        canvas.drawText(reference, cx, refY, refPaint)

        // App footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subColor
            this.textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(footer, cx, HEIGHT - 102f, footerPaint)

        return bitmap
    }

    fun writeCardToCache(context: Context, bitmap: Bitmap): File {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "morning_bible_card.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return file
    }

    fun shareVerseCard(
        context: Context,
        title: String,
        verseText: String,
        reference: String,
        style: VerseCardStyle
    ): Boolean {
        return runCatching {
            val bitmap = renderPostcard(title = title, verseText = verseText, reference = reference, style = style)
            val file = writeCardToCache(context, bitmap)
            bitmap.recycle()
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$title — $reference\n\n«$verseText»")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(shareIntent, "Поделиться открыткой").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
