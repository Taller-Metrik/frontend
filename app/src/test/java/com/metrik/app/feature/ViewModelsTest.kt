package com.metrik.app.feature

import com.metrik.app.core.geometry.Point
import com.metrik.app.data.repository.PlanRepository
import com.metrik.app.domain.GpsSample
import com.metrik.app.domain.LocalSurvey
import com.metrik.app.domain.SurveyMode
import com.metrik.app.feature.auth.AuthValidator
import com.metrik.app.feature.auth.AuthViewModel
import com.metrik.app.feature.gps.GpsPhase
import com.metrik.app.feature.gps.GpsViewModel
import com.metrik.app.feature.measure.MeasurePhase
import com.metrik.app.feature.measure.MeasureViewModel
import com.metrik.app.feature.measure.resolveOdometryMode
import com.metrik.app.feature.plan.PlanViewModel
import com.metrik.app.feature.validation.ReadingValidator
import com.metrik.app.gps.LocationSource
import com.metrik.app.testing.SimulatedOdometrySource
import com.metrik.app.testing.EvidenceRule
import com.metrik.app.testing.Evidencia
import com.metrik.app.testing.FakeAuthRepository
import com.metrik.app.testing.FakeSurveyRepository
import com.metrik.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.cos

/** Pruebas unitarias de ViewModels y validadores de la app. */
class ViewModelsTest {
    @get:Rule val ev = EvidenceRule()
    @get:Rule val main = MainDispatcherRule()

    @Test
    @Evidencia(
        id = "FU-16", nombre = "Validación del formulario de login", requisito = "RF-16",
        objetivo = "Verificar que el ViewModel no llama al servidor si el correo o la contraseña son inválidos.",
        entrada = "Correo 'ana@' y contraseña vacía; luego datos válidos",
        esperado = "Errores en ambos campos y 0 llamadas; luego 1 llamada y success",
    )
    fun loginValidacion() {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)
        vm.onEmail("ana@"); vm.login()
        val s1 = vm.state.value
        vm.onEmail("ana@metrik.pe"); vm.onPassword("clave-segura-123"); vm.login()
        ev.obtenido = "errores=(${s1.emailError}, ${s1.passwordError}), llamadas=${repo.calls}, success=${vm.state.value.success}"
        assertNotNull(s1.emailError); assertNotNull(s1.passwordError)
        assertEquals(listOf("login:ana@metrik.pe"), repo.calls)
        assertTrue(vm.state.value.success)
    }

    @Test
    @Evidencia(
        id = "FU-17", nombre = "Error del servidor visible en el login", requisito = "RF-16",
        entrada = "El repositorio lanza 'Correo o contraseña incorrectos'", esperado = "error mostrado y success=false",
    )
    fun loginErrorServidor() {
        val vm = AuthViewModel(FakeAuthRepository(failWith = IllegalStateException("Correo o contraseña incorrectos")))
        vm.onEmail("ana@metrik.pe"); vm.onPassword("x"); vm.login()
        ev.obtenido = "error='${vm.state.value.error}', success=${vm.state.value.success}"
        assertEquals("Correo o contraseña incorrectos", vm.state.value.error)
    }

    @Test
    @Evidencia(
        id = "FU-18", nombre = "Recorrido completo en el ViewModel de medición", requisito = "RF-01 a RF-06",
        objetivo = "Verificar iniciar → esquinas → finalizar → guardar con el odómetro de demostración (aula 5×4 m).",
        entrada = "SimulatedOdometrySource (solo pruebas) acelerada, esquina en cada vértice, nombre 'Aula demo'",
        esperado = "Plano de 4 muros, área 20 m² ± 2 %, guardado con capture.odometry=steps (fuente simulada de prueba)",
    )
    fun medicionDemo() = runTest {
        val repo = FakeSurveyRepository()
        val vm = MeasureViewModel(projectId = 1, surveys = repo)
        vm.start(SimulatedOdometrySource(timeScale = 1000.0, noiseM = 0.0))
        // Esquina al llegar a cada vértice del aula 5 × 4 m (a 5, 9, 14 y 18 m recorridos)
        for (d in listOf(4.95, 8.95, 13.95, 17.9)) {
            withTimeout(20_000) { vm.state.first { it.totalM > d } }
            vm.markCorner()
        }
        vm.finish()
        val st = vm.state.value
        vm.save("Aula demo")
        withTimeout(5_000) { vm.state.first { it.savedLocalId != null } }
        val saved = repo.saved.value.values.single()
        ev.obtenido = "fase=${st.phase}, muros=${st.analysis?.wallLengthsM?.size}, área=${"%.3f".format(st.analysis?.areaM2)} m², " +
            "escala=1:${st.scaleDenominator}, guardado='${saved.name}' odómetro=${saved.capture?.odometry}"
        assertEquals(MeasurePhase.FINISHED, st.phase)
        assertEquals(4, st.analysis!!.wallLengthsM.size)
        assertEquals(20.0, st.analysis!!.areaM2, 0.4)
        assertEquals("steps", saved.capture?.odometry)
    }

    @Test
    @Evidencia(
        id = "FU-19", nombre = "Recorrido demasiado corto", requisito = "EX-05",
        entrada = "Finalizar sin haber recorrido", esperado = "Fase FINISHED con mensaje de error y sin plano",
    )
    fun recorridoCorto() {
        val vm = MeasureViewModel(1, FakeSurveyRepository())
        vm.start(SimulatedOdometrySource(polygon = listOf(Point(0.0, 0.0), Point(0.05, 0.0), Point(0.05, 0.05)), timeScale = 1000.0))
        vm.finish()
        ev.obtenido = "error='${vm.state.value.error}', polígono=${vm.state.value.polygon.size}"
        assertNotNull(vm.state.value.error)
        assertTrue(vm.state.value.polygon.isEmpty())
    }

    @Test
    @Evidencia(
        id = "FU-20", nombre = "GPS: calibración y área en el ViewModel", requisito = "RF-08, RF-09",
        objetivo = "Verificar calibrar (lecturas quietas) → recorrer → finalizar → guardar en modo exterior.",
        entrada = "15 lecturas quietas (precisión 3 m) y recorrido de 100×60 m",
        esperado = "READY sin calibrar, área 6000 m² ± 3 %, guardado EXTERIOR 1:500",
    )
    fun gpsViewModel() = runBlocking {
        val lat0 = -8.13
        val lon0 = -79.04
        fun at(x: Double, y: Double, t: Double) =
            GpsSample(lat0 + Math.toDegrees(y / 6_371_000.0), lon0 + Math.toDegrees(x / (6_371_000.0 * cos(Math.toRadians(lat0)))), 3.0, t)
        var recording = false
        val source = object : LocationSource {
            override val samples = flow {
                if (!recording) {
                    repeat(15) { emit(at(0.0, 0.0, it.toDouble())) }
                } else {
                    val poly = listOf(0.0 to 0.0, 100.0 to 0.0, 100.0 to 60.0, 0.0 to 60.0)
                    for (i in 0..3) for (k in 0 until 40) {
                        val (x1, y1) = poly[i]
                        val (x2, y2) = poly[(i + 1) % 4]
                        emit(at(x1 + (x2 - x1) * k / 40, y1 + (y2 - y1) * k / 40, 100.0 + i * 40 + k)) // la hora avanza
                    }
                }
            }
        }
        val repo = FakeSurveyRepository()
        val vm = GpsViewModel(1, source, repo, startGate = { com.metrik.app.gps.GpsStartGate.off() })
        vm.calibrate()
        val cal = vm.state.value
        recording = true
        vm.startRecording(); vm.finish(); vm.save("Cancha")
        withTimeout(5_000) { vm.state.first { it.savedLocalId != null } }
        val saved = repo.saved.value.values.single()
        ev.obtenido = "fase calibración=${cal.phase}, calibrar=${cal.calibration?.needsCalibration}, " +
            "área=${"%.1f".format(vm.state.value.analysis?.areaM2)} m², guardado=${saved.mode} 1:${saved.scaleDenominator}"
        assertEquals(GpsPhase.READY, cal.phase)
        assertEquals(6000.0, vm.state.value.analysis!!.areaM2, 180.0)
        assertEquals(SurveyMode.EXTERIOR, saved.mode)
        assertEquals(500, saved.scaleDenominator)
    }

    @Test
    @Evidencia(
        id = "FU-42", nombre = "GPS a pie en el ViewModel: quieto no avanza, caminando dibuja cada paso", requisito = "RF-08",
        objetivo = "Verificar con el ViewModel completo que sin pasos el GPS que pasea no mueve el recorrido y que cada paso con brújula agrega un punto.",
        entrada = "Calibración de 15 lecturas en el origen; A) 30 lecturas paseando ±3 m sin pasos; B) 10 pasos al norte de 0,70 m sin GPS",
        esperado = "A) 1 punto (la partida), 0 correcciones; B) 11 puntos, el último a 7,0 m al norte",
    )
    fun gpsAPieConPasos() = runBlocking {
        val lat0 = -8.13
        val lon0 = -79.04
        fun at(x: Double, y: Double, t: Double) =
            GpsSample(lat0 + Math.toDegrees(y / 6_371_000.0), lon0 + Math.toDegrees(x / (6_371_000.0 * cos(Math.toRadians(lat0)))), 4.0, t)
        var calibrated = false
        var pasos = 0
        val source = object : LocationSource {
            override val samples = flow {
                if (!calibrated) repeat(15) { emit(at(0.0, 0.0, it.toDouble())) }
                else repeat(30) { emit(at(3.0 * kotlin.math.sin(it * 0.7), 3.0 * cos(it * 0.4), 20.0 + it)) }
            }
        }
        val brujula = flow { repeat(pasos) { emit(0.0) } } // 0 rad = norte
        // A) quieto
        val vmA = GpsViewModel(1, source, FakeSurveyRepository(), startGate = { com.metrik.app.gps.GpsStartGate.off() }, compassSteps = brujula, stepLengthM = 0.70)
        vmA.calibrate(); calibrated = true; vmA.startRecording()
        val quieto = vmA.state.value
        // B) caminando 10 pasos al norte
        // La brújula es un sensor en vivo: queda encendida desde la precisión y los pasos llegan al caminar
        calibrated = false
        val brujulaEnVivo = kotlinx.coroutines.flow.MutableSharedFlow<Double>(extraBufferCapacity = 100)
        val vmB = GpsViewModel(1, object : LocationSource {
            override val samples = flow { if (!calibrated) repeat(15) { emit(at(0.0, 0.0, it.toDouble())) } }
        }, FakeSurveyRepository(), startGate = { com.metrik.app.gps.GpsStartGate.off() }, compassSteps = brujulaEnVivo, stepLengthM = 0.70)
        vmB.calibrate(); calibrated = true; vmB.startRecording()
        repeat(10) { brujulaEnVivo.emit(0.0) }
        val caminando = vmB.state.value
        val ultimo = caminando.track.last()
        ev.obtenido = "A) puntos=${quieto.track.size}, correcciones=${quieto.gpsCorrections}; " +
            "B) puntos=${caminando.track.size}, último=(${"%.2f".format(ultimo.x)}; ${"%.2f".format(ultimo.y)})"
        assertEquals(1, quieto.track.size)
        assertEquals(0, quieto.gpsCorrections)
        assertEquals(11, caminando.track.size)
        assertEquals(7.0, ultimo.y, 0.01)
        assertEquals(0.0, ultimo.x, 0.01)
    }

    @Test
    @Evidencia(
        id = "FU-123", nombre = "Distancia entre vértices sin equivocarse", requisito = "RF-07",
        objetivo = "Verificar que «Desde» y «Hasta» nunca quedan en la misma esquina (distancia 0) y que el camino por los "
            + "ejes que se dibuja va primero al este y luego al norte.",
        entrada = "Aula 5×4 m; Desde V1, Hasta V3; luego Hasta = V1 (la misma que Desde); camino de (0,0) a (5,4)",
        esperado = "Al elegir V1 en «Hasta» se intercambian: Desde V3, Hasta V1; camino (0,0) → (5,0) → (5,4)",
    )
    fun distanciaEntreVertices() = runBlocking {
        val repo = FakeSurveyRepository()
        val id = repo.saveLocal(
            LocalSurvey(
                projectId = 1, name = "Aula", mode = SurveyMode.INTERIOR,
                vertices = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0)),
                areaM2 = 20.0, perimeterM = 18.0, scaleDenominator = 50,
            ),
        )
        val noPlan = object : PlanRepository {
            override suspend fun exportDxf(remoteId: Int, scale: Int) = ByteArray(0)
            override suspend fun reportPdf(remoteId: Int) = ByteArray(0)
            override suspend fun ml(remoteId: Int) = error("no usado")
        }
        val vm = PlanViewModel(id, repo, noPlan) { _, _ -> "" }
        withTimeout(5_000) { vm.state.first { it.analysis != null } }
        vm.setFrom(0); vm.setTo(2)
        val antes = vm.state.value.pointA to vm.state.value.pointB
        vm.setTo(0)
        val despues = vm.state.value.pointA to vm.state.value.pointB
        val camino = PlanViewModel.axisPath(Point(0.0, 0.0), Point(5.0, 4.0))
        ev.obtenido = "antes=$antes, tras elegir V1 en Hasta=$despues, camino=$camino"
        assertEquals(0 to 2, antes)
        assertEquals(2 to 0, despues)
        assertEquals(listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0)), camino)
    }

    @Test
    @Evidencia(
        id = "FU-21", nombre = "Plano: medidas en papel y nombre del DXF", requisito = "RF-10, RF-12",
        entrada = "Aula 5×4 m guardada; escala 1:50 → 1:100; nombre 'Aula Ñandú 2'",
        esperado = "1:50 → [100, 80, 100, 80] mm; 1:100 → [50, 40, 50, 40] mm; archivo metrik_aula_nandu_2_1-100.dxf",
    )
    fun planEscalas() = runBlocking {
        val repo = FakeSurveyRepository()
        val id = repo.saveLocal(
            LocalSurvey(
                projectId = 1, name = "Aula Ñandú 2", mode = SurveyMode.INTERIOR,
                vertices = listOf(Point(0.0, 0.0), Point(5.0, 0.0), Point(5.0, 4.0), Point(0.0, 4.0)),
                areaM2 = 20.0, perimeterM = 18.0, scaleDenominator = 50,
            ),
        )
        val noPlan = object : PlanRepository {
            override suspend fun exportDxf(remoteId: Int, scale: Int) = ByteArray(0)
            override suspend fun reportPdf(remoteId: Int) = ByteArray(0)
            override suspend fun ml(remoteId: Int) = error("no usado")
        }
        val vm = PlanViewModel(id, repo, noPlan) { _, _ -> "" }
        withTimeout(5_000) { vm.state.first { it.analysis != null } }
        val a = vm.paperMm()
        vm.setScale(100)
        val b = vm.paperMm()
        val file = PlanViewModel.dxfFileName("Aula Ñandú 2", 100)
        ev.obtenido = "1:50=$a, 1:100=$b, archivo=$file"
        assertEquals(listOf(100L, 80L, 100L, 80L), a.map { Math.round(it) })
        assertEquals(listOf(50L, 40L, 50L, 40L), b.map { Math.round(it) })
        assertEquals("metrik_aula_nandu_2_1-100.dxf", file)
    }

    @Test
    @Evidencia(
        id = "FU-22", nombre = "Validadores de entrada (correo, contraseña, lecturas, modo)", requisito = "RF-13, RF-16",
        objetivo = "Verificar las reglas puras que usan las pantallas.",
        entrada = "Varios valores válidos e inválidos", esperado = "Cada regla acepta/rechaza según la partición",
    )
    fun validadores() {
        val r = listOf(
            AuthValidator.email("a@b.co") == null, AuthValidator.email("a@b") != null,
            AuthValidator.password("1234567") != null, AuthValidator.password("12345678") == null,
            ReadingValidator.parse("4,98") == ReadingValidator.Result.Ok(4.98), ReadingValidator.parse("0") is ReadingValidator.Result.Invalid,
            ReadingValidator.parse("") == ReadingValidator.Result.Empty, ReadingValidator.parse("200.01") is ReadingValidator.Result.Invalid,
            resolveOdometryMode("auto", false) == "steps", resolveOdometryMode("arcore", true) == "arcore",
        )
        ev.obtenido = "${r.count { it }}/${r.size} reglas correctas"
        assertTrue(r.all { it })
        assertNull(AuthValidator.name("Ana"))
    }
}
