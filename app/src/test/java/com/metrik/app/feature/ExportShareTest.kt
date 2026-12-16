package com.metrik.app.feature

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.metrik.app.feature.plan.mimeTypeFor
import com.metrik.app.feature.plan.shareExport
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** Abrir o enviar el plano exportado a otra app (CAD, Drive, correo). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExportShareTest {
    @get:Rule val ev = EvidenceRule()

    @Test
    @Evidencia(
        id = "FU-129", nombre = "El DXF se abre o envía como DXF y no como imagen", requisito = "RF-04, RF-12",
        objetivo = "Verificar que al exportar se abre el selector «Abrir o enviar» con el archivo declarado como DXF "
            + "(application/dxf): Android trata la extensión .dxf como imagen y desde Descargas la abría con la galería.",
        entrada = "Plano «metrik_sala_1-50.dxf» con su contenido DXF",
        esperado = "Selector de apps con el archivo tal cual (mismos bytes), tipo application/dxf, permiso de lectura "
            + "para la app elegida y la opción de abrirlo directamente",
    )
    fun dxfComoDxf() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val nombre = "metrik_sala_1-50.dxf"
        val dxf = "0\nSECTION\n2\nHEADER\n0\nENDSEC\n0\nEOF\n".toByteArray()

        // En el celular la URI la da FileProvider; aquí se arma igual (FileProvider no reconoce rutas de Windows)
        val alUri = { f: File -> Uri.parse("content://${app.packageName}.fileprovider/exports/${f.name}") }
        runBlocking { shareExport(app, nombre, dxf, mimeTypeFor(nombre), alUri) }

        val selector = shadowOf(app).nextStartedActivity
        @Suppress("DEPRECATION") val enviar = selector.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        @Suppress("DEPRECATION") val uri = enviar.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)!!
        @Suppress("DEPRECATION") val abrir = selector.getParcelableArrayExtra(Intent.EXTRA_INITIAL_INTENTS)!![0] as Intent
        val guardado = File(File(app.cacheDir, "exports"), nombre)
        ev.obtenido = "selector=${selector.action}, tipo=${enviar.type}, abrir=${abrir.action} ${abrir.type}, " +
            "uri=$uri, bytes iguales=${guardado.readBytes().contentEquals(dxf)}"

        assertEquals(Intent.ACTION_CHOOSER, selector.action)
        assertEquals("application/dxf", enviar.type)
        assertEquals(Intent.ACTION_VIEW, abrir.action)
        assertEquals("application/dxf", abrir.type)
        assertEquals("${app.packageName}.fileprovider", uri.authority)
        assertTrue(uri.toString().endsWith(nombre))
        assertTrue(enviar.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertArrayEquals(dxf, guardado.readBytes())
    }
}
