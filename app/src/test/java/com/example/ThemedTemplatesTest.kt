package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.templateWifiContent
import com.example.utils.TemplateCustomization
import com.example.utils.TemplateRenderer
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.client.result.ResultParser
import com.google.zxing.client.result.WifiParsedResult
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemedTemplatesTest {
    @Test
    fun wifiTemplateExportsEscapedNetworkCredentials() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val template = TemplateRenderer.FEATURED_TEMPLATES.single { it.id == "gallery_wifi" }
        val ssid = "Red; de prueba"
        val password = "secreta:123"
        val payload = templateWifiContent(ssid, password)
        assertEquals("", templateWifiContent("  ", password))
        assertTrue(templateWifiContent(ssid, "").contains(";T:nopass;"))
        val bitmap = TemplateRenderer.renderTemplateBitmap(
            context,
            TemplateCustomization(templateDef = template, qrContent = payload),
            768,
            960
        )
        try {
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            val luminance = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
            val decoded = QRCodeReader().decode(BinaryBitmap(HybridBinarizer(luminance)))
            val wifi = ResultParser.parseResult(decoded) as WifiParsedResult
            assertEquals(ssid, wifi.ssid)
            assertEquals(password, wifi.password)
            assertEquals("WPA", wifi.networkEncryption)
        } finally {
            bitmap.recycle()
        }
    }

    @Test
    fun everyTemplateContainsAReadableQr() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val content = "https://example.com/template-check"
        val templates = TemplateRenderer.AVAILABLE_TEMPLATES
        assertEquals(23, templates.size)
        assertEquals(6, TemplateRenderer.FEATURED_TEMPLATES.size)
        assertEquals(5, templates.count { it.category == "Navidad" })
        assertTrue(templates.map { it.category }.distinct().size >= 5)
        assertEquals(templates.size, templates.map { it.id }.distinct().size)
        for (template in templates) {
            val bitmap = TemplateRenderer.renderTemplateBitmap(
                context,
                TemplateCustomization(
                    templateDef = template,
                    qrContent = content,
                    titleText = template.defaultText,
                    subtext = template.defaultSubtext,
                    textColor = template.defaultTextColor,
                    subtextColor = template.defaultSubtextColor
                ),
                512,
                640
            )
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            val luminance = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
            val decoded = QRCodeReader().decode(BinaryBitmap(HybridBinarizer(luminance)))
            assertEquals(template.name, content, decoded.text)
            bitmap.recycle()
        }
    }
}
