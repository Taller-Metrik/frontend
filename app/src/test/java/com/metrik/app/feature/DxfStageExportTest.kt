package com.metrik.app.feature

import com.metrik.app.core.geometry.Point
import com.metrik.app.data.repository.DxfStage
import com.metrik.app.data.repository.FileDxfComparisonStore
import com.metrik.app.data.repository.PlanRepository
import com.metrik.app.domain.LocalSurvey
import com.metrik.app.domain.SurveyMode
import com.metrik.app.feature.plan.PlanViewModel
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.FakeSurveyRepository
import com.metrik.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Validación experimental: exportar el trazo ANTES del suavizado (y superpuesto al plano) para medirlo en
 * AutoCAD/LibreCAD. Si solo se exporta el plano suavizado, compararlo con la app da 0 de error.
 */
class DxfStageExportTest {
    @get:Rule val ev = EvidenceRule()
    @get:Rule val main = MainDispatcherRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun recorrido(repo: FakeSurveyRepository) = runBlocking {
        repo.saveLocal(
            LocalSurvey(
                projectId = 1, name = "Sala Ñandú", mode = SurveyMode.INTERIOR,
                vertices = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0)),
                areaM2 = 20.0, perimeterM = 18.0, scaleDenominator = 50,
            ),
        )
    }

    private fun repoPlano(pedidas: MutableList<DxfStage>) = object : PlanRepository {
        override suspend fun exportDxf(remoteId: Int, scale: Int) = exportDxf(remoteId, scale, DxfStage.SMOOTHED)
        override suspend fun exportDxf(remoteId: Int, scale: Int, stage: DxfStage): ByteArray {
            pedidas += stage; return "0\nEOF".toByteArray()
        }
        override suspend fun reportPdf(remoteId: Int) = ByteArray(0)
        override suspend fun ml(remoteId: Int) = error("no usado")
    }

    @Test
    @Evidencia(
        id = "FU-140", nombre = "Exportar el DXF sin suavizar y el comparativo", requisito = "RF-12, OE3",
        objetivo = "Verificar que los botones nuevos piden al servidor el trazo crudo y el DXF comparativo, " +
            "y que cada archivo se guarda con su propio nombre para no pisar el plano suavizado.",
        entrada = "Recorrido interior 'Sala Ñandú' a escala 1:50; exportar suavizado, crudo y comparar",
        esperado = "Etapas pedidas [SMOOTHED, RAW, COMPARE]; archivos metrik_sala_nandu_1-50.dxf, _crudo.dxf y _comparar.dxf",
    )
    fun exportarPorEtapa() = runBlocking {
        val repo = FakeSurveyRepository()
        val id = recorrido(repo)
        val pedidas = mutableListOf<DxfStage>()
        val guardados = mutableListOf<String>()
        val vm = PlanViewModel(id, repo, repoPlano(pedidas), FileDxfComparisonStore(tmp.root)) { nombre, _ ->
            guardados += nombre; "Descargas/MetriK/$nombre"
        }
        withTimeout(5_000) { vm.state.first { it.analysis != null } }

        vm.exportDxf()
        withTimeout(5_000) { vm.state.first { !it.busy && guardados.size == 1 } }
        vm.exportDxfStage(DxfStage.RAW)
        withTimeout(5_000) { vm.state.first { !it.busy && guardados.size == 2 } }
        vm.exportDxfStage(DxfStage.COMPARE)
        withTimeout(5_000) { vm.state.first { !it.busy && guardados.size == 3 } }

        ev.obtenido = "etapas=$pedidas, archivos=$guardados, mensaje=${vm.state.value.message}"
        assertEquals(listOf(DxfStage.SMOOTHED, DxfStage.RAW, DxfStage.COMPARE), pedidas)
        assertEquals(
            listOf("metrik_sala_nandu_1-50.dxf", "metrik_sala_nandu_1-50_crudo.dxf", "metrik_sala_nandu_1-50_comparar.dxf"),
            guardados,
        )
    }

    @Test
    @Evidencia(
        id = "FU-141", nombre = "Nombre del archivo DXF por etapa", requisito = "RF-12",
        objetivo = "Verificar que el nombre del DXF lleva la etapa, igual que el que arma el servidor.",
        entrada = "Nombre 'Aula 201', escala 1:100 y las tres etapas",
        esperado = "metrik_aula_201_1-100.dxf, metrik_aula_201_1-100_crudo.dxf y metrik_aula_201_1-100_comparar.dxf",
    )
    fun nombrePorEtapa() {
        val nombres = DxfStage.entries.map { PlanViewModel.dxfFileName("Aula 201", 100, it) }
        ev.obtenido = nombres.joinToString()
        assertEquals(
            listOf("metrik_aula_201_1-100.dxf", "metrik_aula_201_1-100_crudo.dxf", "metrik_aula_201_1-100_comparar.dxf"),
            nombres,
        )
        assertEquals(PlanViewModel.dxfFileName("Aula 201", 100), nombres[0])
    }
}
