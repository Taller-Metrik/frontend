package com.metrik.app.testing

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.provider.MediaStore
import androidx.test.platform.app.InstrumentationRegistry

/**
 * Tras guardar un DXF la app abre el selector del sistema «Abrir o enviar» (ver `PlanViewModel.saveToDownloads`).
 * Ese selector tapa la app, así que la prueba comprueba el archivo guardado en Descargas/MetriK (MediaStore) y cierra el selector.
 */
object DxfGuardado {
    private fun existe(ctx: Context, prefijo: String): Boolean =
        ctx.contentResolver.query(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI, arrayOf(MediaStore.Downloads.DISPLAY_NAME),
            "${MediaStore.Downloads.DISPLAY_NAME} LIKE ?", arrayOf("$prefijo%"), null,
        )?.use { it.count > 0 } ?: false

    /** Borra los DXF que dejaron corridas anteriores, para que la prueba compruebe un archivo guardado en ESTA ejecución. */
    fun limpiar(prefijo: String) {
        InstrumentationRegistry.getInstrumentation().targetContext.contentResolver.delete(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI, "${MediaStore.Downloads.DISPLAY_NAME} LIKE ?", arrayOf("$prefijo%"),
        )
    }

    /** Espera a que exista `prefijo*.dxf` en Descargas y cierra el selector del sistema. Devuelve true si el archivo se guardó. */
    fun esperarYCerrarSelector(prefijo: String, timeoutMs: Long = 25_000): Boolean {
        val inst = InstrumentationRegistry.getInstrumentation()
        val ctx = inst.targetContext
        val fin = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < fin) {
            if (existe(ctx, prefijo)) {
                Thread.sleep(1_500)
                repeat(5) {
                    val paquete = inst.uiAutomation.rootInActiveWindow?.packageName?.toString()
                    if (paquete != null && paquete != ctx.packageName) {
                        inst.uiAutomation.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                        Thread.sleep(1_000)
                    }
                }
                return true
            }
            Thread.sleep(500)
        }
        return false
    }
}
