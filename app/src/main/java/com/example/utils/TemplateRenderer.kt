package com.example.utils

import android.content.Context
import android.graphics.*
import androidx.core.content.ContextCompat
import com.example.R
import com.google.zxing.BarcodeFormat

// --- PARAMETERIZED ARCHITECTURE ---

data class TemplateCanvas(val width: Float = 1024f, val height: Float = 1280f)

data class TemplateBackground(
    val type: String = "artwork", // "artwork", "solid", "vector", "bitmap"
    val color: String? = null
)

data class TemplateQrArea(
    val x: Float = 192f,
    val y: Float = 360f,
    val width: Float = 640f,
    val height: Float = 640f,
    val radius: Float = 28f,
    val background: String? = "#FFFFFF",
    val quietZone: Boolean = true
)

sealed class TemplateElement {
    abstract val id: String
    abstract val x: Float
    abstract val y: Float
    abstract val width: Float
    abstract val height: Float
}

data class TemplateTextElement(
    override val id: String,
    override val x: Float,
    override val y: Float,
    override val width: Float,
    override val height: Float,
    val text: String,
    val fontSize: Float = 48f,
    val align: Paint.Align = Paint.Align.CENTER,
    val color: String = "#000000",
    val isBold: Boolean = false
) : TemplateElement()

// --- TEMPLATE DEFINITIONS & CUSTOMIZATION ---

data class TemplateItemDef(
    val id: String,
    val name: String,
    val category: String,
    val vectorResId: Int,
    val primaryColor: Int,
    val cardColor: Int,

    val defaultText: String,
    val defaultSubtext: String = "Escanea con tu cámara",
    val defaultTextColor: Int = Color.BLACK,
    val defaultSubtextColor: Int = Color.DKGRAY,
    val isDarkTheme: Boolean = false,
    val defaultHeaderAccent: String? = null,
    val defaultFooterAccent: String? = null,

    val canvas: TemplateCanvas = TemplateCanvas(),
    val background: TemplateBackground = TemplateBackground(),
    val qrArea: TemplateQrArea = TemplateQrArea(),
    val elements: List<TemplateElement> = emptyList()
)

data class TemplateCustomization(
    val templateDef: TemplateItemDef,
    val qrContent: String = "https://google.com",
    val titleText: String = "ESCANÉAME",
    val headerAccentText: String? = null,
    val textSizeSp: Float = 24f,
    val textAlign: Paint.Align = Paint.Align.CENTER,
    val textColor: Int = Color.BLACK,
    val subtext: String = "Escanea con tu cámara",
    val subtextSizeSp: Float = 14f,
    val subtextColor: Int = Color.DKGRAY,
    val footerAccentText: String? = null,
    val logoBitmap: Bitmap? = null,
    val logoSizeMultiplier: Float = 0.22f,
    val textOffsetX: Float = 0f,
    val textOffsetY: Float = 0f,
    val qrForegroundColor: Int = Color.BLACK,
    val qrBackgroundColor: Int = Color.WHITE,
    val customFrameBitmap: Bitmap? = null,
    val isBold: Boolean = true,
    val isUppercase: Boolean = false,
    val showSubtext: Boolean = true,
    val qrBodyShape: BodyShape = BodyShape.SQUARE,
    val qrScale: Float = 1.0f,
    val qrOffsetY: Float = 0f,
    val watermarkText: String? = null
)

object TemplateRenderer {

    private fun standardElements(
        title: String,
        subtitle: String,
        headerY: Float = 115f,
        titleY: Float = 228f,
        subtextY: Float = 1135f,
        footerY: Float = 1215f
    ): List<TemplateElement> = listOf(
        TemplateTextElement("header", 512f, headerY, 780f, 50f, "", 24f),
        TemplateTextElement("title", 512f, titleY, 820f, 100f, title, 56f, isBold = true),
        TemplateTextElement("subtext", 512f, subtextY, 820f, 70f, subtitle, 28f),
        TemplateTextElement("footer", 512f, footerY, 780f, 40f, "", 22f)
    )

    private fun christmasTemplate(
        id: String, name: String, accent: String, background: String, title: String,
        subtitle: String, dark: Boolean = false, ink: String = "#263041"
    ) = TemplateItemDef(
        id = id,
        name = name,
        category = "Navidad",
        vectorResId = R.drawable.template_frame_minimal,
        primaryColor = Color.parseColor(accent),
        cardColor = Color.parseColor(background),
        defaultText = title,
        defaultSubtext = subtitle,
        defaultHeaderAccent = "EDICIÓN NAVIDEÑA",
        defaultTextColor = Color.parseColor(ink),
        defaultSubtextColor = Color.parseColor(ink),
        isDarkTheme = dark,
        background = TemplateBackground(type = "artwork", color = background),
        qrArea = TemplateQrArea(x = 192f, y = 348f, width = 640f, height = 640f, radius = 20f),
        elements = standardElements(title, subtitle, headerY = 155f, titleY = 238f, subtextY = 1116f)
    )

    private fun drawChristmasBackground(canvas: Canvas, id: String, sx: Float, sy: Float) {
        val saved = canvas.save()
        canvas.scale(sx, sy)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        fun fill(hex: String) { paint.color = Color.parseColor(hex); paint.style = Paint.Style.FILL }
        fun line(x: Float, y: Float, endX: Float, endY: Float, hex: String, width: Float = 4f) {
            fill(hex); paint.strokeWidth = width; paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(x, y, endX, endY, paint)
        }
        fun dot(x: Float, y: Float, r: Float, hex: String) { fill(hex); canvas.drawCircle(x, y, r, paint) }
        fun rect(x: Float, y: Float, right: Float, bottom: Float, hex: String) {
            fill(hex); canvas.drawRect(x, y, right, bottom, paint)
        }
        fun border(hex: String, inset: Float, width: Float, radius: Float) {
            fill(hex); paint.style = Paint.Style.STROKE; paint.strokeWidth = width
            canvas.drawRoundRect(inset, inset, 1024f - inset, 1280f - inset, radius, radius, paint)
            paint.style = Paint.Style.FILL
        }
        fun star(x: Float, y: Float, r: Float, hex: String) {
            fill(hex)
            val p = Path().apply {
                moveTo(x, y - r); lineTo(x + r * 0.27f, y - r * 0.27f)
                lineTo(x + r, y); lineTo(x + r * 0.27f, y + r * 0.27f)
                lineTo(x, y + r); lineTo(x - r * 0.27f, y + r * 0.27f)
                lineTo(x - r, y); lineTo(x - r * 0.27f, y - r * 0.27f); close()
            }
            canvas.drawPath(p, paint)
        }
        fun tree(x: Float, y: Float, scale: Float, hex: String) {
            fill(hex)
            val p = Path().apply {
                moveTo(x, y); lineTo(x + 24f * scale, y + 37f * scale)
                lineTo(x + 14f * scale, y + 37f * scale); lineTo(x + 33f * scale, y + 63f * scale)
                lineTo(x + 6f * scale, y + 63f * scale); lineTo(x + 6f * scale, y + 73f * scale)
                lineTo(x - 6f * scale, y + 73f * scale); lineTo(x - 6f * scale, y + 63f * scale)
                lineTo(x - 33f * scale, y + 63f * scale); lineTo(x - 14f * scale, y + 37f * scale)
                lineTo(x - 24f * scale, y + 37f * scale); close()
            }
            canvas.drawPath(p, paint)
        }
        fun snow(x: Float, y: Float, r: Float, hex: String) {
            canvas.save()
            canvas.translate(x, y)
            repeat(6) {
                line(0f, 0f, 0f, -r, hex, 3f)
                line(0f, -r * 0.58f, -r * 0.22f, -r * 0.8f, hex, 3f)
                line(0f, -r * 0.58f, r * 0.22f, -r * 0.8f, hex, 3f)
                canvas.rotate(60f)
            }
            canvas.restore()
        }
        try {
            when (id) {
                "navidad_noche" -> {
                    canvas.drawColor(Color.parseColor("#0C1B36"))
                    border("#DBB968", 34f, 3f, 36f)
                    border("#755D3E", 47f, 1f, 28f)
                    star(512f, 86f, 28f, "#F8D992")
                    repeat(12) { i ->
                        val y = 320f + 63f * i
                        star(92f + (i % 2) * 31f, y, if (i % 3 == 0) 17f else 7f, "#E7BE71")
                        star(932f - (i % 2) * 31f, y + 23f, if (i % 3 == 1) 17f else 7f, "#E7BE71")
                    }
                    star(512f, 1200f, 17f, "#F8D992")
                    line(390f, 1200f, 474f, 1200f, "#B58C54", 2f)
                    line(550f, 1200f, 634f, 1200f, "#B58C54", 2f)
                }
                "navidad_regalo" -> {
                    canvas.drawColor(Color.parseColor("#811F36"))
                    rect(57f, 0f, 119f, 1280f, "#AF364D")
                    rect(905f, 0f, 967f, 1280f, "#AF364D")
                    border("#F5D795", 33f, 3f, 22f)
                    fill("#F5D795")
                    canvas.drawOval(425f, 48f, 511f, 106f, paint)
                    canvas.drawOval(513f, 48f, 599f, 106f, paint)
                    rect(504f, 70f, 520f, 111f, "#FFF3D2")
                    line(510f, 94f, 473f, 126f, "#F5D795", 9f)
                    line(514f, 94f, 551f, 126f, "#F5D795", 9f)
                    repeat(5) { i ->
                        dot(89f, 347f + 146f * i, 9f, "#F5D795")
                        dot(935f, 347f + 146f * i, 9f, "#F5D795")
                    }
                }
                "navidad_pino" -> {
                    canvas.drawColor(Color.parseColor("#0D342A"))
                    border("#91BCA4", 31f, 2f, 40f)
                    tree(512f, 42f, 1f, "#C2E0BF")
                    repeat(8) { i ->
                        val color = if (i % 2 == 0) "#39775B" else "#679B7C"
                        tree(88f, 314f + 86f * i, if (i % 2 == 0) 1.33f else 0.86f, color)
                        tree(936f, 344f + 86f * i, if (i % 2 == 0) 0.86f else 1.33f, color)
                        dot(110f, 380f + 86f * i, 4f, "#F5D795")
                        dot(914f, 410f + 86f * i, 4f, "#F5D795")
                    }
                    tree(463f, 1160f, 1.03f, "#39775B")
                    tree(553f, 1148f, 1.18f, "#679B7C")
                }
                "navidad_copos" -> {
                    canvas.drawColor(Color.parseColor("#E6F5FA"))
                    border("#9EC5D6", 30f, 3f, 38f)
                    snow(512f, 85f, 35f, "#497D99")
                    repeat(8) { i ->
                        snow(100f, 307f + 98f * i, if (i % 2 == 0) 28f else 18f, "#79ADC2")
                        snow(924f, 358f + 98f * i, if (i % 2 == 0) 18f else 28f, "#79ADC2")
                    }
                    snow(512f, 1204f, 24f, "#497D99")
                    dot(449f, 1204f, 5f, "#79ADC2"); dot(575f, 1204f, 5f, "#79ADC2")
                }
                else -> {
                    canvas.drawColor(Color.parseColor("#FFF2D9"))
                    border("#B63A4F", 34f, 5f, 40f)
                    border("#4F784E", 53f, 2f, 29f)
                    repeat(13) { i ->
                        val y = 296f + 60f * i
                        line(69f, y + 20f, 131f, y - 15f, if (i % 2 == 0) "#CB5964" else "#548159", 12f)
                        line(893f, y - 15f, 955f, y + 20f, if (i % 2 == 0) "#548159" else "#CB5964", 12f)
                    }
                    star(512f, 93f, 23f, "#B63A4F")
                    dot(480f, 1201f, 8f, "#CB5964"); dot(512f, 1201f, 8f, "#548159"); dot(544f, 1201f, 8f, "#CB5964")
                }
            }
        } finally {
            canvas.restoreToCount(saved)
        }
    }

    // Original frames for static QR codes; the editor keeps the matrix black on white by default.
    private fun galleryTemplate(
        id: String, name: String, category: String, accent: String,
        surface: String, ink: String, title: String, subtitle: String
    ) = TemplateItemDef(
        id = "gallery_$id",
        name = name,
        category = category,
        vectorResId = R.drawable.template_frame_minimal,
        primaryColor = Color.parseColor(accent),
        cardColor = Color.parseColor(surface),
        defaultText = title,
        defaultSubtext = subtitle,
        defaultTextColor = Color.parseColor(ink),
        defaultSubtextColor = Color.parseColor(ink),
        qrArea = TemplateQrArea(x = 152f, y = 270f, width = 720f, height = 720f, radius = 26f),
        elements = standardElements(title, subtitle, headerY = 110f, titleY = 205f, subtextY = 1118f)
    )

    val FEATURED_TEMPLATES = listOf(
        galleryTemplate("instagram", "Instagram", "Redes sociales", "#D04496", "#702B82", "#FFFFFF",
            "SÍGUEME", "Encuéntrame en Instagram"),
        galleryTemplate("wifi", "Wi-Fi", "Wi-Fi", "#43D8CB", "#102530", "#FFFFFF",
            "ZONA WI-FI", "Escanea para conectarte"),
        galleryTemplate("scan", "Escanéame", "Minimalistas", "#161616", "#F7F5EE", "#161616",
            "ESCANÉAME", "Abre la cámara de tu teléfono"),
        galleryTemplate("facebook", "Facebook", "Redes sociales", "#76ADFF", "#1C44A2", "#FFFFFF",
            "SÍGUENOS", "Encuéntranos en Facebook"),
        galleryTemplate("coupon", "Cupón", "Negocios", "#D6324B", "#FFF2E3", "#7E2331",
            "CUPÓN", "Escanea para ver la oferta"),
        galleryTemplate("reviews", "Reseñas", "Negocios", "#F2BB35", "#162758", "#FFFFFF",
            "DANOS TU OPINIÓN", "Escanea para dejar una reseña")
    )

    private fun drawGalleryBackground(canvas: Canvas, def: TemplateItemDef, sx: Float, sy: Float) {
        val saved = canvas.save()
        canvas.scale(sx, sy)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        try {
            canvas.drawColor(def.cardColor)
            if (def.id == "gallery_instagram") {
                paint.shader = LinearGradient(
                    0f, 1280f, 1024f, 0f,
                    intArrayOf(Color.parseColor("#983B1C"), Color.parseColor("#A42170"), def.cardColor),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, 1024f, 1280f, paint)
                paint.shader = null
            }
            paint.color = def.primaryColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 8f
            canvas.drawRoundRect(42f, 42f, 982f, 1238f, 50f, 50f, paint)
            paint.style = Paint.Style.FILL
            when (def.id) {
                "gallery_coupon" -> {
                    for (x in 104..920 step 34) {
                        canvas.drawCircle(x.toFloat(), 1036f, 4f, paint)
                    }
                    canvas.drawCircle(42f, 1036f, 20f, paint)
                    canvas.drawCircle(982f, 1036f, 20f, paint)
                }
                "gallery_reviews" -> {
                    for (x in 400..624 step 56) {
                        val star = Path()
                        for (i in 0 until 10) {
                            val angle = (-Math.PI / 2) + i * Math.PI / 5
                            val r = if (i % 2 == 0) 23f else 10f
                            val px = x + r * kotlin.math.cos(angle).toFloat()
                            val py = 1180f + r * kotlin.math.sin(angle).toFloat()
                            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                        }
                        star.close()
                        canvas.drawPath(star, paint)
                    }
                }
                "gallery_wifi" -> {
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 10f
                    paint.strokeCap = Paint.Cap.ROUND
                    canvas.drawArc(474f, 67f, 550f, 143f, 225f, 90f, false, paint)
                    canvas.drawArc(487f, 80f, 537f, 130f, 225f, 90f, false, paint)
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(512f, 105f, 6f, paint)
                }
            }
        } finally {
            canvas.restoreToCount(saved)
        }
    }

    val AVAILABLE_TEMPLATES = FEATURED_TEMPLATES + listOf(
        christmasTemplate("navidad_noche", "Noche estrellada", "#E7BE71", "#0C1B36", "NOCHE DE NAVIDAD", "Escanea y abre tu saludo", true, "#FFF2D6"),
        christmasTemplate("navidad_regalo", "Regalo carmesí", "#F5D795", "#811F36", "UN REGALO PARA TI", "Escanea para descubrirlo", true, "#FFF3D2"),
        christmasTemplate("navidad_pino", "Bosque de pinos", "#91BCA4", "#0D342A", "FELIZ NAVIDAD", "Escanea para ver mi mensaje", true, "#E6F3E2"),
        christmasTemplate("navidad_copos", "Copos de cristal", "#497D99", "#E6F5FA", "FIESTA DE INVIERNO", "Escanea para abrir la invitación", ink = "#1D4057"),
        christmasTemplate("navidad_dulce", "Dulce Navidad", "#B63A4F", "#FFF2D9", "DULCE NAVIDAD", "Escanea para ver la sorpresa", ink = "#572832"),
        TemplateItemDef(
            id = "bento_studio",
            name = "Estudio Bento",
            category = "Negocios",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#0D9488"),
            cardColor = Color.parseColor("#F6F4EF"),
            defaultText = "CONECTA CONMIGO",
            defaultSubtext = "Guarda mi tarjeta digital",
            defaultHeaderAccent = "TARJETA DIGITAL",
            defaultTextColor = Color.parseColor("#18181B"),
            defaultSubtextColor = Color.parseColor("#52525B"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#F6F4EF"),
            qrArea = TemplateQrArea(x = 192f, y = 360f, width = 640f, height = 640f, radius = 24f),
            elements = standardElements("CONECTA CONMIGO", "Guarda mi tarjeta digital", headerY = 135f, titleY = 235f)
        ),
        TemplateItemDef(
            id = "executive_obsidian",
            name = "Obsidiana",
            category = "Negocios",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#EAB308"),
            cardColor = Color.parseColor("#090D16"),
            defaultText = "CONTACTO VIP",
            defaultSubtext = "Escanea para agendar reunión",
            defaultHeaderAccent = "EJECUTIVO",
            defaultTextColor = Color.parseColor("#F8FAFC"),
            defaultSubtextColor = Color.parseColor("#CBD5E1"),
            isDarkTheme = true,
            background = TemplateBackground(type = "artwork", color = "#090D16"),
            qrArea = TemplateQrArea(x = 196f, y = 355f, width = 632f, height = 632f, radius = 24f),
            elements = standardElements("CONTACTO VIP", "Escanea para agendar reunión", headerY = 128f, titleY = 232f, subtextY = 1118f, footerY = 1190f)
        ),
        TemplateItemDef(
            id = "express_checkout",
            name = "Caja Express",
            category = "Comercio",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#2563EB"),
            cardColor = Color.parseColor("#F8FAFC"),
            defaultText = "PAGA CON QR",
            defaultSubtext = "Rápido, seguro y sin contacto",
            defaultHeaderAccent = "CAJA RÁPIDA",
            defaultFooterAccent = "ACEPTAMOS PAGOS QR",
            defaultTextColor = Color.WHITE,
            defaultSubtextColor = Color.parseColor("#1E293B"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#F8FAFC"),
            qrArea = TemplateQrArea(x = 192f, y = 380f, width = 640f, height = 640f, radius = 28f),
            elements = standardElements("PAGA CON QR", "Rápido, seguro y sin contacto", headerY = 105f, titleY = 225f, subtextY = 1142f, footerY = 1222f)
        ),
        TemplateItemDef(
            id = "boutique_tag",
            name = "Etiqueta Boutique",
            category = "Comercio",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#C2410C"),
            cardColor = Color.parseColor("#F1EAE0"),
            defaultText = "CATÁLOGO",
            defaultSubtext = "Descubre la nueva colección",
            defaultFooterAccent = "EDICIÓN LIMITADA",
            defaultTextColor = Color.parseColor("#292524"),
            defaultSubtextColor = Color.parseColor("#78716C"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#F1EAE0"),
            qrArea = TemplateQrArea(x = 202f, y = 350f, width = 620f, height = 620f, radius = 20f),
            elements = standardElements("CATÁLOGO", "Descubre la nueva colección", headerY = 205f, titleY = 288f, subtextY = 1072f, footerY = 1148f)
        ),
        TemplateItemDef(
            id = "bistro_chalkboard",
            name = "Pizarra Bistró",
            category = "Gastronomía",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#D97706"),
            cardColor = Color.parseColor("#1B2420"),
            defaultText = "MENÚ DEL DÍA",
            defaultSubtext = "Escanea para ver nuestra carta",
            defaultHeaderAccent = "CAFÉ & BISTRÓ",
            defaultTextColor = Color.parseColor("#F5F2EB"),
            defaultSubtextColor = Color.parseColor("#D6D3CD"),
            isDarkTheme = true,
            background = TemplateBackground(type = "artwork", color = "#1B2420"),
            qrArea = TemplateQrArea(x = 202f, y = 365f, width = 620f, height = 620f, radius = 24f),
            elements = standardElements("MENÚ DEL DÍA", "Escanea para ver nuestra carta", headerY = 128f, titleY = 228f, subtextY = 1118f, footerY = 1188f)
        ),
        TemplateItemDef(
            id = "botanical_wifi",
            name = "Mesa Botánica",
            category = "Gastronomía",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#065F46"),
            cardColor = Color.parseColor("#ECFDF5"),
            defaultText = "WI-FI GRATIS",
            defaultSubtext = "Apunta tu cámara para conectarte",
            defaultHeaderAccent = "BIENVENIDO",
            defaultTextColor = Color.parseColor("#064E3B"),
            defaultSubtextColor = Color.parseColor("#047857"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#ECFDF5"),
            qrArea = TemplateQrArea(x = 192f, y = 360f, width = 640f, height = 640f, radius = 32f),
            elements = standardElements("WI-FI GRATIS", "Apunta tu cámara para conectarte", headerY = 118f, titleY = 228f, subtextY = 1130f, footerY = 1210f)
        ),
        TemplateItemDef(
            id = "vip_ticket",
            name = "Boleto VIP",
            category = "Eventos",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#7C3AED"),
            cardColor = Color.parseColor("#120924"),
            defaultText = "PASE DE ACCESO",
            defaultSubtext = "Presenta este código en entrada",
            defaultHeaderAccent = "EVENTO ESPECIAL",
            defaultFooterAccent = "FILA PREFERENTE",
            defaultTextColor = Color.WHITE,
            defaultSubtextColor = Color.parseColor("#1E1B4B"),
            isDarkTheme = true,
            background = TemplateBackground(type = "artwork", color = "#120924"),
            qrArea = TemplateQrArea(x = 202f, y = 335f, width = 620f, height = 620f, radius = 24f),
            elements = standardElements("PASE DE ACCESO", "Presenta este código en entrada", headerY = 128f, titleY = 228f, subtextY = 1102f, footerY = 1178f)
        ),
        TemplateItemDef(
            id = "gala_arch",
            name = "Arco Gala",
            category = "Eventos",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#881337"),
            cardColor = Color.parseColor("#FDFBF7"),
            defaultText = "ESTÁS INVITADO",
            defaultSubtext = "Confirma tu asistencia aquí",
            defaultHeaderAccent = "CELEBRACIÓN",
            defaultTextColor = Color.parseColor("#881337"),
            defaultSubtextColor = Color.parseColor("#78350F"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#FDFBF7"),
            qrArea = TemplateQrArea(x = 212f, y = 385f, width = 600f, height = 600f, radius = 28f),
            elements = standardElements("ESTÁS INVITADO", "Confirma tu asistencia aquí", headerY = 165f, titleY = 262f, subtextY = 1098f, footerY = 1164f)
        ),
        TemplateItemDef(
            id = "neon_cyber",
            name = "Cyber Neón",
            category = "Redes sociales",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#06B6D4"),
            cardColor = Color.parseColor("#070A12"),
            defaultText = "SÍGUENOS",
            defaultSubtext = "Conecta en nuestras redes",
            defaultHeaderAccent = "ONLINE",
            defaultTextColor = Color.parseColor("#22D3EE"),
            defaultSubtextColor = Color.parseColor("#E2E8F0"),
            isDarkTheme = true,
            background = TemplateBackground(type = "artwork", color = "#070A12"),
            qrArea = TemplateQrArea(x = 197f, y = 365f, width = 630f, height = 630f, radius = 16f),
            elements = standardElements("SÍGUENOS", "Conecta en nuestras redes", headerY = 118f, titleY = 222f, subtextY = 1140f, footerY = 1218f)
        ),
        TemplateItemDef(
            id = "creator_pop",
            name = "Creador Pop",
            category = "Redes sociales",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#DD2476"),
            cardColor = Color.parseColor("#6D28D9"),
            defaultText = "MI PERFIL",
            defaultSubtext = "Escanea para seguirme",
            defaultHeaderAccent = "CREADOR",
            defaultTextColor = Color.WHITE,
            defaultSubtextColor = Color.parseColor("#FDF2F8"),
            isDarkTheme = true,
            background = TemplateBackground(type = "artwork", color = "#DD2476"),
            qrArea = TemplateQrArea(x = 192f, y = 360f, width = 640f, height = 640f, radius = 36f),
            elements = standardElements("MI PERFIL", "Escanea para seguirme", headerY = 118f, titleY = 228f, subtextY = 1135f, footerY = 1215f)
        ),
        TemplateItemDef(
            id = "polaroid_snap",
            name = "Instantánea",
            category = "Personal",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#0284C7"),
            cardColor = Color.parseColor("#E6E1D8"),
            defaultText = "MI ENLACE",
            defaultSubtext = "Escanea este recuerdo",
            defaultTextColor = Color.parseColor("#1C1917"),
            defaultSubtextColor = Color.parseColor("#57534E"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#E6E1D8"),
            qrArea = TemplateQrArea(x = 187f, y = 171f, width = 650f, height = 650f, radius = 8f),
            elements = standardElements("MI ENLACE", "Escanea este recuerdo", headerY = 126f, titleY = 982f, subtextY = 1072f, footerY = 1152f)
        ),
        TemplateItemDef(
            id = "swiss_poster",
            name = "Póster Suizo",
            category = "Personal",
            vectorResId = R.drawable.template_frame_minimal,
            primaryColor = Color.parseColor("#DC2626"),
            cardColor = Color.parseColor("#F4EFE6"),
            defaultText = "ESCANEA AQUÍ",
            defaultSubtext = "Información directa",
            defaultHeaderAccent = "N.º 01",
            defaultTextColor = Color.parseColor("#111827"),
            defaultSubtextColor = Color.parseColor("#374151"),
            isDarkTheme = false,
            background = TemplateBackground(type = "artwork", color = "#F4EFE6"),
            qrArea = TemplateQrArea(x = 197f, y = 360f, width = 630f, height = 630f, radius = 0f),
            elements = standardElements("ESCANEA AQUÍ", "Información directa", headerY = 118f, titleY = 228f, subtextY = 1142f, footerY = 1215f)
        )
    )

    fun renderTemplateBitmap(
        context: Context,
        custom: TemplateCustomization,
        targetWidth: Int = 1024,
        targetHeight: Int = 1280
    ): Bitmap {
        val result = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val scaleX = targetWidth / custom.templateDef.canvas.width
        val scaleY = targetHeight / custom.templateDef.canvas.height

        // 1. Draw Background
        if (custom.customFrameBitmap != null && !custom.customFrameBitmap.isRecycled) {
            canvas.drawColor(Color.WHITE)
            val srcBmp = custom.customFrameBitmap
            val srcW = srcBmp.width.toFloat()
            val srcH = srcBmp.height.toFloat()
            val scale = kotlin.math.min(targetWidth.toFloat() / srcW, targetHeight.toFloat() / srcH)
            val drawnW = srcW * scale
            val drawnH = srcH * scale
            val dx = (targetWidth - drawnW) / 2f
            val dy = (targetHeight - drawnH) / 2f
            val destRect = RectF(dx, dy, dx + drawnW, dy + drawnH)
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(srcBmp, null, destRect, bmpPaint)
        } else if (custom.templateDef.id.startsWith("gallery_")) {
            drawGalleryBackground(canvas, custom.templateDef, scaleX, scaleY)
        } else if (custom.templateDef.category == "Navidad" && custom.templateDef.background.type == "artwork") {
            drawChristmasBackground(canvas, custom.templateDef.id, scaleX, scaleY)
        } else if (custom.templateDef.background.type == "artwork") {
            TemplateArtwork.drawTemplateBackground(
                canvas = canvas,
                templateId = custom.templateDef.id,
                targetWidth = targetWidth,
                targetHeight = targetHeight,
                fallbackColor = custom.templateDef.cardColor
            )
        } else if (custom.templateDef.background.type == "vector") {
            val vectorDrawable = ContextCompat.getDrawable(context, custom.templateDef.vectorResId)
            if (vectorDrawable != null) {
                vectorDrawable.setBounds(0, 0, targetWidth, targetHeight)
                vectorDrawable.draw(canvas)
            } else {
                canvas.drawColor(custom.templateDef.primaryColor)
            }
        } else {
            val bgColor = custom.templateDef.background.color?.let { Color.parseColor(it) } ?: custom.templateDef.primaryColor
            canvas.drawColor(bgColor)
        }

        // 2. Generate and Draw QR Code (with optional scale and vertical offset)
        val qrArea = custom.templateDef.qrArea
        val clampedScale = custom.qrScale.coerceIn(0.65f, 1.15f)
        val baseQrW = qrArea.width * scaleX
        val baseQrH = qrArea.height * scaleY
        val qrWidth = (baseQrW * clampedScale).toInt().coerceAtLeast(64)
        val qrHeight = (baseQrH * clampedScale).toInt().coerceAtLeast(64)

        val qrCenterX = (qrArea.x + qrArea.width / 2f) * scaleX
        val qrCenterY = (qrArea.y + qrArea.height / 2f) * scaleY + (custom.qrOffsetY * scaleY * 2f)
        val qrLeft = qrCenterX - qrWidth / 2f
        val qrTop = qrCenterY - qrHeight / 2f

        if (qrArea.background != null) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(qrArea.background) }
            val pad = 12f * scaleX
            val rectF = RectF(
                qrLeft - pad,
                qrTop - pad,
                qrLeft + qrWidth + pad,
                qrTop + qrHeight + pad
            )
            canvas.drawRoundRect(rectF, qrArea.radius * scaleX, qrArea.radius * scaleY, bgPaint)
        }

        val qrBitmap = try {
            CodeGenerator.generateBitmap(
                content = custom.qrContent,
                format = BarcodeFormat.QR_CODE,
                width = qrWidth,
                height = qrHeight,
                foregroundColor = custom.qrForegroundColor,
                backgroundColor = custom.qrBackgroundColor,
                bodyShape = custom.qrBodyShape,
                logoBitmap = custom.logoBitmap,
                logoSizeRatio = custom.logoSizeMultiplier,
                qrQuietZoneModules = if (custom.templateDef.id.startsWith("gallery_")) 4 else 2
            )
        } catch (e: Exception) {
            null
        }

        if (qrBitmap != null && !qrBitmap.isRecycled) {
            val bitmapToDraw = if (!custom.watermarkText.isNullOrBlank()) {
                val marked = CodeGenerator.applyWatermarkOverlay(qrBitmap, custom.watermarkText)
                if (marked !== qrBitmap && !qrBitmap.isRecycled) qrBitmap.recycle()
                marked
            } else {
                qrBitmap
            }
            if (!bitmapToDraw.isRecycled) {
                canvas.drawBitmap(bitmapToDraw, qrLeft, qrTop, null)
                bitmapToDraw.recycle()
            }
        }

        // 3. Render Parameterized Text Elements
        val overriddenElements = custom.templateDef.elements.map { el ->
            if (el is TemplateTextElement) {
                var newText = el.text
                var newColor = el.color
                var newAlign = el.align
                var newSize = el.fontSize
                var newBold = el.isBold

                when (el.id) {
                    "header" -> {
                        newText = custom.headerAccentText ?: custom.templateDef.defaultHeaderAccent ?: ""
                        newColor = String.format("#%06X", 0xFFFFFF and custom.textColor)
                        newSize = custom.textSizeSp * 2.1f
                        newBold = true
                    }
                    "title" -> {
                        val baseTitle = if (custom.isUppercase) custom.titleText.uppercase() else custom.titleText
                        newText = baseTitle
                        newColor = String.format("#%06X", 0xFFFFFF and custom.textColor)
                        newAlign = custom.textAlign
                        newSize = custom.textSizeSp * 4.5f
                        newBold = custom.isBold
                    }
                    "subtext" -> {
                        newText = if (custom.showSubtext) custom.subtext else ""
                        newColor = String.format("#%06X", 0xFFFFFF and custom.subtextColor)
                        newSize = custom.subtextSizeSp * 4.2f
                        newBold = false
                    }
                    "footer" -> {
                        newText = custom.footerAccentText ?: custom.templateDef.defaultFooterAccent ?: ""
                        newColor = String.format("#%06X", 0xFFFFFF and custom.subtextColor)
                        newSize = custom.subtextSizeSp * 3.4f
                        newBold = true
                    }
                }

                el.copy(text = newText, color = newColor, align = newAlign, fontSize = newSize, isBold = newBold)
            } else {
                el
            }
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        for (el in overriddenElements) {
            if (el is TemplateTextElement && el.text.isNotBlank()) {
                textPaint.color = Color.parseColor(el.color)
                textPaint.textSize = el.fontSize * scaleX
                textPaint.textAlign = el.align
                textPaint.typeface = if (el.isBold) {
                    Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                } else {
                    Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                }
                textPaint.alpha = if (el.id == "header" || el.id == "footer") 215 else 255

                var baseAnchorX = el.x
                if (el.id == "title" || el.align != Paint.Align.CENTER) {
                    when (el.align) {
                        Paint.Align.LEFT -> baseAnchorX = el.x - (el.width / 2f) + (1024f * 0.12f)
                        Paint.Align.RIGHT -> baseAnchorX = el.x + (el.width / 2f) - (1024f * 0.12f)
                        Paint.Align.CENTER -> baseAnchorX = el.x
                    }
                }

                var adjustedX = baseAnchorX * scaleX
                var adjustedY = el.y * scaleY

                if (el.id == "title" || el.id == "header") {
                    adjustedX += custom.textOffsetX * scaleX * 2f
                    adjustedY += custom.textOffsetY * scaleY * 2f
                } else if (el.id == "subtext" || el.id == "footer") {
                    adjustedY += (custom.textOffsetY * 0.5f) * scaleY * 2f
                }

                val maxTextWidth = targetWidth * 0.80f
                fitTextSize(textPaint, el.text, maxTextWidth)
                drawFormattedText(canvas, el.text, adjustedX, adjustedY, textPaint)
            }
        }

        return result
    }

    private fun fitTextSize(paint: Paint, text: String, maxWidth: Float) {
        val lines = text.split("\n")
        var maxLineWidth = 0f
        for (line in lines) {
            val w = paint.measureText(line)
            if (w > maxLineWidth) maxLineWidth = w
        }
        if (maxLineWidth > maxWidth && maxLineWidth > 0f) {
            val factor = maxWidth / maxLineWidth
            paint.textSize = paint.textSize * factor
        }
    }

    private fun drawFormattedText(canvas: Canvas, text: String, x: Float, y: Float, paint: Paint) {
        val lines = text.split("\n")
        val fontSpacing = paint.fontSpacing
        var currentY = y
        for (line in lines) {
            canvas.drawText(line, x, currentY, paint)
            currentY += fontSpacing
        }
    }
}
