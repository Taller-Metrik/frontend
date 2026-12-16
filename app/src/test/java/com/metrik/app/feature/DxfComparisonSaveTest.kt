package com.metrik.app.feature

import com.metrik.app.core.geometry.Point
import com.metrik.app.data.remote.ImportedPlanDto
import com.metrik.app.data.repository.FileDxfComparisonStore
import com.metrik.app.data.repository.PlanRepository
import com.metrik.app.domain.LocalSurvey
import com.metrik.app.domain.SurveyMode
import com.metrik.app.feature.plan.PlanViewModel
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.FakeSurveyRepository
import com.metrik.app.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Plano oficial DXF: cancelar la importación, guardar la comparación y avisar antes de salir sin guardar. */
class DxfComparisonSaveTest {
    @get:Rule val ev = EvidenceRule()
    @get:Rule val main = MainDispatcherRule()
    @get:Rule val tmp = TemporaryFolder()

    private val plano = ImportedPlanDto(
        vertices = listOf(listOf(0.0, 0.0), listOf(10.0, 0.0), listOf(10.0, 5.0), listOf(0.0, 5.0)),
        areaM2 = 50.0, perimeterM = 30.0, wallLengthsM = listOf(10.0, 5.0, 10.0, 5.0),
        origin = listOf(0.0, 0.0), units = "m", unitsAssumed = false, layer = "0",
    )

    private fun recorrido(repo: FakeSurveyRepository) = runBlocking {
        repo.saveLocal(
            LocalSurvey(
                projectId = 1, name = "Lote", mode = SurveyMode.EXTERIOR,
                vertices = listOf(Point(0.0, 0.0), Point(10.1, 0.0), Point(10.1, 4.9), Point(0.0, 4.9)),
                areaM2 = 49.5, perimeterM = 30.0, scaleDenominator = 100,
            ),
        )
    }

    private fun repoDxf(answer: suspend () -> ImportedPlanDto, calls: MutableList<String> = mutableListOf()) = object : PlanRepository {
        override suspend fun exportDxf(remoteId: Int, scale: Int) = ByteArray(0)
        override suspend fun reportPdf(remoteId: Int) = ByteArray(0)
        override suspend fun ml(remoteId: Int) = error("no usado")
        override suspend fun importDxf(bytes: ByteArray, fileName: String, units: String?): ImportedPlanDto {
            calls += fileName; return answer()
        }
    }

    @Test
    @Evidencia(
        id = "FU-134", nombre = "Cancelar la importación del plano DXF", requisito = "RF-11",
        objetivo = "Verificar que mientras el servidor lee el plano se puede cancelar, que no queda ningún plano a medias " +
            "y que la respuesta que llega tarde se ignora.",
        entrada = "Importar 'lote.dxf' con el servidor demorado; tocar «Cancelar importación»; luego el servidor responde",
        esperado = "Durante la lectura: importando y aviso al salir; tras cancelar: sin plano, sin aviso, mensaje «Importación cancelada»",
    )
    fun cancelarImportacion() = runBlocking {
        val repo = FakeSurveyRepository()
        val id = recorrido(repo)
        val respuesta = CompletableDeferred<ImportedPlanDto>()
        val vm = PlanViewModel(id, repo, repoDxf({ respuesta.await() }), FileDxfComparisonStore(tmp.root)) { _, _ -> "" }
        withTimeout(5_000) { vm.state.first { it.analysis != null } }

        vm.importDxf("lote.dxf", "0\nEOF".toByteArray())
        val durante = vm.state.value.dxf
        vm.cancelDxfImport()
        respuesta.complete(plano) // llega tarde: ya no debe aparecer
        val despues = vm.state.value

        ev.obtenido = "durante: importando=${durante.importing}, aviso=${durante.hasUnsavedWork}; después: " +
            "plano=${despues.dxf.plan}, importando=${despues.dxf.importing}, aviso=${despues.dxf.hasUnsavedWork}, mensaje=${despues.message}"
        assertTrue(durante.importing); assertTrue(durante.hasUnsavedWork)
        assertNull(despues.dxf.plan); assertFalse(despues.dxf.importing); assertFalse(despues.dxf.hasUnsavedWork)
        assertEquals("Importación cancelada", despues.message)
    }

    @Test
    @Evidencia(
        id = "FU-135", nombre = "Guardar la comparación con el plano DXF y recuperarla al volver", requisito = "RF-11, RF-13",
        objetivo = "Verificar que la comparación guardada (plano, esquina de partida y sentido) sigue ahí al salir y volver " +
            "a abrir el plano, y que «Quitar plano» la borra.",
        entrada = "Importar plano 10×5 m, elegir esquina 3 en sentido inverso, «Guardar comparación»; abrir de nuevo; quitar",
        esperado = "Antes de guardar: aviso al salir; al reabrir: mismo plano, esquina 3 inversa, «Guardada» y sin aviso; tras quitar: nada guardado",
    )
    fun guardarYRecuperar() = runBlocking {
        val repo = FakeSurveyRepository()
        val id = recorrido(repo)
        val store = FileDxfComparisonStore(tmp.root)
        val vm = PlanViewModel(id, repo, repoDxf({ plano }), store) { _, _ -> "" }
        withTimeout(5_000) { vm.state.first { it.analysis != null } }

        vm.importDxf("lote.dxf", "0\nEOF".toByteArray())
        vm.setDxfStart(2, true)
        val sinGuardar = vm.state.value.dxf
        vm.saveDxfComparison()
        withTimeout(5_000) { vm.state.first { it.dxf.saved } }

        val reabierto = PlanViewModel(id, repo, repoDxf({ error("no se vuelve a pedir") }), store) { _, _ -> "" }
        val r = withTimeout(5_000) { reabierto.state.first { it.dxf.plan != null } }.dxf

        reabierto.removeDxf()
        withTimeout(5_000) { while (store.load(id) != null) kotlinx.coroutines.delay(10) }
        val tercero = PlanViewModel(id, repo, repoDxf({ plano }), store) { _, _ -> "" }
        withTimeout(5_000) { tercero.state.first { it.analysis != null } }

        ev.obtenido = "sin guardar: aviso=${sinGuardar.hasUnsavedWork}; reabierto: archivo=${r.fileName}, esquina=${r.manualStart}, " +
            "inverso=${r.reversed}, guardada=${r.saved}, aviso=${r.hasUnsavedWork}; tras quitar: plano=${tercero.state.value.dxf.plan}"
        assertTrue(sinGuardar.hasUnsavedWork)
        assertEquals(plano, r.plan); assertEquals("lote.dxf", r.fileName)
        assertEquals(2, r.manualStart); assertTrue(r.reversed)
        assertTrue(r.saved); assertFalse(r.hasUnsavedWork)
        assertNull(store.load(id)); assertNull(tercero.state.value.dxf.plan)
    }

    @Test
    @Evidencia(
        id = "FU-136", nombre = "Aviso al salir solo cuando hay algo sin guardar", requisito = "RF-11",
        objetivo = "Verificar cuándo la pantalla pregunta «¿En verdad quieres salir?» y que un archivo que no es DXF no se envía.",
        entrada = "Plano guardado; luego cambiar la esquina de partida; luego elegir 'foto.png'",
        esperado = "Guardado: sin aviso; tras cambiar la esquina: aviso; foto.png: error y 0 llamadas nuevas al servidor",
    )
    fun avisoAlSalir() = runBlocking {
        val repo = FakeSurveyRepository()
        val id = recorrido(repo)
        val calls = mutableListOf<String>()
        val vm = PlanViewModel(id, repo, repoDxf({ plano }, calls), FileDxfComparisonStore(tmp.root)) { _, _ -> "" }
        withTimeout(5_000) { vm.state.first { it.analysis != null } }
        val inicio = vm.state.value.dxf.hasUnsavedWork

        vm.importDxf("lote.dxf", "0\nEOF".toByteArray())
        vm.saveDxfComparison()
        val guardado = withTimeout(5_000) { vm.state.first { it.dxf.saved } }.dxf.hasUnsavedWork
        vm.setDxfStart(1, false)
        val cambiado = vm.state.value.dxf.hasUnsavedWork
        vm.importDxf("foto.png", ByteArray(3))
        val png = vm.state.value.dxf

        ev.obtenido = "inicio=$inicio, guardado=$guardado, tras cambiar esquina=$cambiado, png: error=${png.error}, llamadas=$calls"
        assertFalse(inicio); assertFalse(guardado); assertTrue(cambiado)
        assertNotNull(png.error); assertEquals(listOf("lote.dxf"), calls)
        assertEquals(plano, png.plan) // el plano anterior no se pierde
    }
}
