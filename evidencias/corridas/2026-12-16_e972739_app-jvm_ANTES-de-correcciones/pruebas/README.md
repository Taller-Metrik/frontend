# Pruebas ejecutadas

Commit `e972739-con-cambios` · 3 corridas · generado 2026-12-16T00:06:03

| Prueba | Tipo | Resultado por corrida | Tiempo medio (s) |
|---|---|---|---|
| [FB-01](FB-01.md) snapTurnAngle: ramas dentro y fuera de la tolerancia (límite exacto) | Caja blanca | ✅✅✅ | 0.001 |
| [FB-02](FB-02.md) closureTolerance: piso (base), tramo proporcional y techo de 3 m | Caja blanca | ✅✅✅ | 0.003 |
| [FB-03](FB-03.md) trimLoop: trazo corto, sin regreso al inicio y con regreso | Caja blanca | ✅✅✅ | 0.002 |
| [FB-04](FB-04.md) normalize: duplicados, punto de cierre repetido y menos de 3 vértices | Caja blanca | ✅✅✅ | 0.001 |
| [FB-05](FB-05.md) isSimple: lados cruzados, sin cruce y lados que solo se tocan | Caja blanca | ✅✅✅ | 0.001 |
| [FB-06](FB-06.md) smoothTrack: menos de 3 puntos distintos y recorrido demasiado corto | Caja blanca | ✅✅✅ | 0.001 |
| [FF-04](FF-04.md) Flujo completo: registro → proyecto → recorrido → DXF → wincha | Funcional | ✅✅✅ | 0.029 |
| [FF-05](FF-05.md) Sin conexión: el recorrido queda pendiente y se envía al volver la red | Funcional | ✅✅✅ | 0.0427 |
| [FF-06](FF-06.md) Sesión caducada a mitad del flujo y cierre de sesión | Funcional | ✅✅✅ | 0.0367 |
| [FH-01](FH-01.md) Humo: el núcleo geométrico calcula área y perímetro | Humo | ✅✅✅ | 0.001 |
| [FH-02](FH-02.md) Humo: un recorrido simple se suaviza a un plano de 4 vértices | Humo | ✅✅✅ | 0.0043 |
| [FH-03](FH-03.md) Humo: el cliente HTTP llega al servidor y lee la respuesta | Humo | ✅✅✅ | 0.1147 |
| [FI-01](FI-01.md) Login: formulario, token guardado y cabecera Authorization | Integración | ✅✅✅ | 0.0137 |
| [FI-02](FI-02.md) Mensaje de error del backend | Integración | ✅✅✅ | 0.0243 |
| [FI-03](FI-03.md) Crear y listar proyectos | Integración | ✅✅✅ | 0.0233 |
| [FI-04](FI-04.md) Sincronizar recorrido medido sin conexión | Integración | ✅✅✅ | 0.031 |
| [FI-05](FI-05.md) Descarga del DXF y análisis ML | Integración | ✅✅✅ | 0.0387 |
| [FI-06](FI-06.md) Enviar lecturas de wincha | Integración | ✅✅✅ | 0.0277 |
| [FI-07](FI-07.md) Cambio de URL del servidor en caliente | Integración | ✅✅✅ | 0.0303 |
| [FI-10](FI-10.md) Abrir una medición del servidor con sus vértices | Integración | ✅✅✅ | 0.0207 |
| [FI-21](FI-21.md) Registro: normaliza correo y nombre, y abre sesión | Integración | ✅✅✅ | 0.0417 |
| [FI-22](FI-22.md) Renombrar y eliminar proyecto | Integración | ✅✅✅ | 0.079 |
| [FI-23](FI-23.md) Listar los recorridos de un proyecto en el servidor | Integración | ✅✅✅ | 0.0283 |
| [FI-24](FI-24.md) Terreno GPS: referencia externa omite los campos nulos | Integración | ✅✅✅ | 0.0283 |
| [FI-25](FI-25.md) Reporte de validación: 409 significa «aún sin medidas» | Integración | ✅✅✅ | 0.0287 |
| [FI-26](FI-26.md) Calibración: se envía el tipo y los parámetros | Integración | ✅✅✅ | 0.0387 |
| [FI-27](FI-27.md) Mensajes de error: sin conexión, 404, 500 y 401 sin detalle | Integración | ✅✅✅ | 0.0667 |
| [FI-28](FI-28.md) userMessage() da el mismo texto cada vez que se llama | Integración | ❌❌❌ | 0.7883 |
| [FL-01](FL-01.md) Carga: 2 000 consultas de proyectos con 50 en paralelo | Carga | ✅✅✅ | 0.4057 |
| [FL-02](FL-02.md) Carga: 500 inicios de sesión simultáneos (login + /me) | Carga | ✅✅✅ | 0.7293 |
| [FU-01](FU-01.md) Área por Shoelace en la app (rectángulo y L) | Unitaria | ✅✅✅ | 0.014 |
| [FU-02](FU-02.md) Ángulos interiores y vértice cóncavo | Unitaria | ✅✅✅ | 0.0017 |
| [FU-03](FU-03.md) Distancias Euclidiana y Manhattan | Unitaria | ✅✅✅ | 0.0637 |
| [FU-04](FU-04.md) Polígono autointersectado y menos de 3 vértices | Unitaria | ✅✅✅ | 0.0053 |
| [FU-05](FU-05.md) Suavizado de un recorrido rectangular con ruido | Unitaria | ✅✅✅ | 0.0373 |
| [FU-06](FU-06.md) Suavizado de ambientes cóncavos (L y U) | Unitaria | ✅✅✅ | 0.0137 |
| [FU-07](FU-07.md) Recorrido que no se cierra | Unitaria | ✅✅✅ | 0.0063 |
| [FU-08](FU-08.md) Ajuste de giro del giroscopio a 90° | Unitaria | ✅✅✅ | 0.0023 |
| [FU-09](FU-09.md) Escalas y sugerencia para A3 | Unitaria | ✅✅✅ | 0.033 |
| [FU-10](FU-10.md) Odómetro acumula distancia y descarta temblor | Unitaria | ✅✅✅ | 0.0027 |
| [FU-100](FU-100.md) Llegar a la partida cierra aunque el GPS del final esté corrido | Unitaria | ✅✅✅ | 0.0013 |
| [FU-101](FU-101.md) Plano importado a escala: 1 cm del plano = 1 m del terreno a 1:100 | Unitaria | ✅✅✅ | 0.0043 |
| [FU-103](FU-103.md) Ida y vuelta por un puente: valores actuales del final (línea base) | Unitaria | ✅✅✅ | 0.046 |
| [FU-104](FU-104.md) Esquinas espurias al final: zigzag, doble toque y en la partida | Unitaria | ✅✅✅ | 0.022 |
| [FU-105](FU-105.md) Las esquinas reales no se descartan | Unitaria | ✅✅✅ | 0.003 |
| [FU-106](FU-106.md) El cierre se corrige donde la brújula se desvió (al final) | Unitaria | ✅✅✅ | 0.0137 |
| [FU-107](FU-107.md) Sin deriva de la brújula el resultado no cambia | Unitaria | ✅✅✅ | 0.0173 |
| [FU-108](FU-108.md) La vuelta por el mismo puente queda paralela a la ida, sin zigzag | Unitaria | ✅✅✅ | 0.007 |
| [FU-109](FU-109.md) Sin ida y vuelta por el mismo lugar, la figura no cambia | Unitaria | ✅✅✅ | 0.0077 |
| [FU-11](FU-11.md) Tiempo sin seguimiento y relocalización | Unitaria | ✅✅✅ | 0.0013 |
| [FU-110](FU-110.md) El ajuste GPS no empeora las mediciones que ya salen bien | Unitaria | ✅✅✅ | 0.0147 |
| [FU-111](FU-111.md) Al volver a la partida, «Esquina» pide Finalizar y un doble toque no suma esquinas | Unitaria | ✅✅✅ | 0.0593 |
| [FU-112](FU-112.md) El final del video «puente parque» sale limpio con la cadena completa | Unitaria | ✅✅✅ | 0.0453 |
| [FU-113](FU-113.md) Puente angosto: los lados de menos de 2 m se marcan y llegan al plano | Unitaria | ✅✅✅ | 0.0343 |
| [FU-114](FU-114.md) Deshacer la última esquina | Unitaria | ✅✅✅ | 0.0347 |
| [FU-115](FU-115.md) La limpieza final respeta las esquinas confirmadas (lados de menos de 2 m) | Unitaria | ✅✅✅ | 0.0017 |
| [FU-12](FU-12.md) Giro entre esquinas con cruce de ±180° | Unitaria | ✅✅✅ | 0.0007 |
| [FU-120](FU-120.md) Error de área y perímetro: rectángulo (antes y después de suavizar) | Unitaria | ✅✅✅ | 0.018 |
| [FU-121](FU-121.md) Error de área y perímetro: ambiente en L (cóncavo) | Unitaria | ✅✅✅ | 0.0293 |
| [FU-122](FU-122.md) Error de área y perímetro: ambiente en U (cóncavo) | Unitaria | ✅✅✅ | 0.042 |
| [FU-123](FU-123.md) Error de área y perímetro: triángulo (convexo no ortogonal) | Unitaria | ✅✅✅ | 0.017 |
| [FU-124](FU-124.md) Error de área y perímetro: trapecio (convexo) | Unitaria | ✅✅✅ | 0.0197 |
| [FU-125](FU-125.md) Error de área y perímetro: hexágono regular (convexo) | Unitaria | ✅✅✅ | 0.0537 |
| [FU-126](FU-126.md) Error de área y perímetro: estrella de 5 puntas (cóncavo) | Unitaria | ✅✅✅ | 0.0663 |
| [FU-13](FU-13.md) Detector de pasos del acelerómetro | Unitaria | ✅✅✅ | 0.002 |
| [FU-14](FU-14.md) GPS: Haversine, proyección y margen de error | Unitaria | ✅✅✅ | 0.0023 |
| [FU-15](FU-15.md) Área de un terreno con lecturas GPS | Unitaria | ✅✅✅ | 0.0017 |
| [FU-16](FU-16.md) Validación del formulario de login | Unitaria | ✅✅✅ | 0.0033 |
| [FU-17](FU-17.md) Error del servidor visible en el login | Unitaria | ✅✅✅ | 0.0067 |
| [FU-18](FU-18.md) Recorrido completo en el ViewModel de medición | Unitaria | ✅✅✅ | 0.1703 |
| [FU-19](FU-19.md) Recorrido demasiado corto | Unitaria | ✅✅✅ | 0.002 |
| [FU-20](FU-20.md) GPS: calibración y área en el ViewModel | Unitaria | ✅✅✅ | 0.0183 |
| [FU-21](FU-21.md) Plano: medidas en papel y nombre del DXF | Unitaria | ✅✅✅ | 0.0107 |
| [FU-22](FU-22.md) Validadores de entrada (correo, contraseña, lecturas, modo) | Unitaria | ✅✅✅ | 0.01 |
| [FU-23](FU-23.md) Filtro GPS según el transporte | Unitaria | ✅✅✅ | 0.0077 |
| [FU-24](FU-24.md) Calibración del largo de paso | Unitaria | ✅✅✅ | 0.0683 |
| [FU-25](FU-25.md) Cierre del recorrido con tolerancia adaptativa | Unitaria | ✅✅✅ | 0.02 |
| [FU-26](FU-26.md) Recorrido que empieza a mitad de una pared | Unitaria | ✅✅✅ | 0.0043 |
| [FU-27](FU-27.md) Saltos del seguimiento por velocidad imposible | Unitaria | ✅✅✅ | 0.0007 |
| [FU-28](FU-28.md) Deriva al recuperar el seguimiento no suma distancia | Unitaria | ✅✅✅ | 0.0023 |
| [FU-29](FU-29.md) Calibración de ARCore antes de medir | Unitaria | ✅✅✅ | 0.0013 |
| [FU-30](FU-30.md) Avisos sin parpadeo | Unitaria | ✅✅✅ | 0.0013 |
| [FU-31](FU-31.md) Quieto con balanceo no suma distancia | Unitaria | ✅✅✅ | 0.001 |
| [FU-32](FU-32.md) Altura del piso sin plano de ARCore | Unitaria | ✅✅✅ | 0.003 |
| [FU-33](FU-33.md) Mira sobre el piso | Unitaria | ✅✅✅ | 0.0013 |
| [FU-34](FU-34.md) Mira: temblor quieto no suma, barrido deliberado sí | Unitaria | ✅✅✅ | 0.0013 |
| [FU-35](FU-35.md) Cortes breves del seguimiento no traban la calibración | Unitaria | ✅✅✅ | 0.0003 |
| [FU-36](FU-36.md) Piso estimado en superficies sin textura | Unitaria | ✅✅✅ | 0.0027 |
| [FU-37](FU-37.md) Tras un salto de la mira se sigue midiendo | Unitaria | ✅✅✅ | 0.002 |
| [FU-38](FU-38.md) GPS: se recupera de un ancla falsa (rebote de señal) | Unitaria | ✅✅✅ | 0.0003 |
| [FU-39](FU-39.md) GPS: punto de partida desde la calibración | Unitaria | ✅✅✅ | 0.0007 |
| [FU-40](FU-40.md) GPS: quieto no avanza aunque la señal pasee | Unitaria | ✅✅✅ | 0.001 |
| [FU-41](FU-41.md) GPS a pie: pasos + brújula corregidos con GPS | Unitaria | ✅✅✅ | 0.002 |
| [FU-42](FU-42.md) GPS a pie en el ViewModel: quieto no avanza, caminando dibuja cada paso | Unitaria | ✅✅✅ | 0.016 |
| [FU-43](FU-43.md) Resumen de la calidad de señal GNSS | Unitaria | ✅✅✅ | 0.0057 |
| [FU-44](FU-44.md) Fijación de una esquina con descarte de saltos | Unitaria | ✅✅✅ | 0.007 |
| [FU-45](FU-45.md) Incertidumbre del área de un cuadrado | Unitaria | ✅✅✅ | 0.001 |
| [FU-46](FU-46.md) Polígono con esquinas fijadas y cierre | Unitaria | ✅✅✅ | 0.0043 |
| [FU-47](FU-47.md) Datos nuevos de la lectura GPS en el JSON del backend | Unitaria | ✅✅✅ | 0.0033 |
| [FU-48](FU-48.md) Terreno a pie con esquinas al toque y cierre en la partida | Unitaria | ✅✅✅ | 0.104 |
| [FU-49](FU-49.md) Un toque doble en la misma esquina no la duplica | Unitaria | ✅✅✅ | 0.0207 |
| [FU-50](FU-50.md) Sin esquinas marcadas se usa el recorrido continuo | Unitaria | ✅✅✅ | 0.07 |
| [FU-65](FU-65.md) Pasos solo en racha de caminata | Unitaria | ✅✅✅ | 0.001 |
| [FU-66](FU-66.md) Quieto a pie: ni pasos falsos ni paseo del GPS | Unitaria | ✅✅✅ | 0.0107 |
| [FU-67](FU-67.md) Quieto con GPS solo: el Doppler frena el paseo | Unitaria | ✅✅✅ | 0.006 |
| [FU-70](FU-70.md) La medición de precisión espera señal de exterior | Unitaria | ✅✅✅ | 0.0043 |
| [FU-71](FU-71.md) Recorrido demasiado pequeño para GPS | Unitaria | ✅✅✅ | 0.0063 |
| [FU-72](FU-72.md) Terreno GPS que se cruza consigo mismo | Unitaria | ✅✅✅ | 0.0097 |
| [FU-73](FU-73.md) La cola final no cruza el terreno | Unitaria | ✅✅✅ | 0.0047 |
| [FU-74](FU-74.md) Cierre exacto en el punto de partida | Unitaria | ✅✅✅ | 0.002 |
| [FU-75](FU-75.md) Poligonal ajustada a las esquinas y cerrada en la partida | Unitaria | ✅✅✅ | 0.004 |
| [FU-76](FU-76.md) No se fuerza el cierre si no se volvió a la partida | Unitaria | ✅✅✅ | 0.0013 |
| [FU-77](FU-77.md) Rumbo promedio del paso (media circular) | Unitaria | ✅✅✅ | 0.0017 |
| [FU-79](FU-79.md) Esquinas al toque solo con GPS (bici, moto, carro) | Unitaria | ✅✅✅ | 0.026 |
| [FU-81](FU-81.md) El trazo no salta al empezar a corregir con GPS | Unitaria | ✅✅✅ | 0.0407 |
| [FU-82](FU-82.md) Brújula recién encendida al empezar | Unitaria | ✅✅✅ | 0.037 |
| [FU-83](FU-83.md) Brújula encendida desde la medición de precisión | Unitaria | ✅✅✅ | 0.0603 |
| [FU-84](FU-84.md) Una lectura GPS vieja al empezar no entra al recorrido | Unitaria | ✅✅✅ | 0.0167 |
| [FU-85](FU-85.md) La partida queda fija mientras se recorre | Unitaria | ✅✅✅ | 0.0123 |
| [FU-86](FU-86.md) Brújula torcida al empezar: el terreno final sale bien | Unitaria | ✅✅✅ | 0.1187 |
| [FU-95](FU-95.md) La partida no se corre con el arranque del GPS | Unitaria | ✅✅✅ | 0.0117 |
| [FU-96](FU-96.md) Sin lecturas de Wi-Fi o red celular ni de calentamiento en la partida | Unitaria | ✅✅✅ | 0.004 |
| [FU-97](FU-97.md) Un rebote en la medición de precisión no mueve la partida | Unitaria | ✅✅✅ | 0.002 |
| [FU-98](FU-98.md) El dibujo sigue la caminata aunque el GPS llegue atrasado | Unitaria | ✅✅✅ | 0.0223 |
| [FU-99](FU-99.md) Un puente angosto no se cruza al cerrar | Unitaria | ✅✅✅ | 0.006 |
| [GpsCornerTapTest_decisionPura](GpsCornerTapTest_decisionPura.md) decisionPura | Unitaria | ✅✅✅ | 0.001 |
| [SensorMetricsTest_el_colector_calcula_la_distancia_con_las_coordenadas_y_no_con_accuracy](SensorMetricsTest_el_colector_calcula_la_distancia_con_las_coordenadas_y_no_con_accuracy.md) el_colector_calcula_la_distancia_con_las_coordenadas_y_no_con_accuracy | Unitaria | ✅✅✅ | 0.0053 |
| [SensorMetricsTest_el_colector_clasifica_lecturas_invalidas_repetidas_y_obsoletas](SensorMetricsTest_el_colector_clasifica_lecturas_invalidas_repetidas_y_obsoletas.md) el_colector_clasifica_lecturas_invalidas_repetidas_y_obsoletas | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_colector_sin_lecturas_validas_no_tiene_rmse](SensorMetricsTest_el_colector_sin_lecturas_validas_no_tiene_rmse.md) el_colector_sin_lecturas_validas_no_tiene_rmse | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_csv_de_pasos_y_giro_tiene_una_fila_resumen_con_referencia_observado_error_y_unidad](SensorMetricsTest_el_csv_de_pasos_y_giro_tiene_una_fila_resumen_con_referencia_observado_error_y_unidad.md) el_csv_de_pasos_y_giro_tiene_una_fila_resumen_con_referencia_observado_error_y_unidad | Unitaria | ✅✅✅ | 0.03 |
| [SensorMetricsTest_el_csv_no_redondea_los_numeros](SensorMetricsTest_el_csv_no_redondea_los_numeros.md) el_csv_no_redondea_los_numeros | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_csv_permite_recalcular_el_rmse_de_gps](SensorMetricsTest_el_csv_permite_recalcular_el_rmse_de_gps.md) el_csv_permite_recalcular_el_rmse_de_gps | Unitaria | ✅✅✅ | 0.0047 |
| [SensorMetricsTest_el_giro_se_mide_en_crudo_sin_ajustar_a_90](SensorMetricsTest_el_giro_se_mide_en_crudo_sin_ajustar_a_90.md) el_giro_se_mide_en_crudo_sin_ajustar_a_90 | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_el_sentido_cambia_el_signo_de_la_referencia](SensorMetricsTest_el_sentido_cambia_el_signo_de_la_referencia.md) el_sentido_cambia_el_signo_de_la_referencia | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_error_de_pasos_es_absoluto_y_con_cero_detectados_es_100](SensorMetricsTest_error_de_pasos_es_absoluto_y_con_cero_detectados_es_100.md) error_de_pasos_es_absoluto_y_con_cero_detectados_es_100 | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_giro_a_la_derecha_que_cruza_180_no_da_salto](SensorMetricsTest_giro_a_la_derecha_que_cruza_180_no_da_salto.md) giro_a_la_derecha_que_cruza_180_no_da_salto | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_giro_a_la_izquierda_que_cruza_180_conserva_el_sentido](SensorMetricsTest_giro_a_la_izquierda_que_cruza_180_conserva_el_sentido.md) giro_a_la_izquierda_que_cruza_180_conserva_el_sentido | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_giro_de_90_con_estimado_86_da_error_de_4_grados](SensorMetricsTest_giro_de_90_con_estimado_86_da_error_de_4_grados.md) giro_de_90_con_estimado_86_da_error_de_4_grados | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_giro_estimado_de_86_se_mide_desde_la_marca_de_inicio](SensorMetricsTest_giro_estimado_de_86_se_mide_desde_la_marca_de_inicio.md) giro_estimado_de_86_se_mide_desde_la_marca_de_inicio | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_la_referencia_acepta_signos_menos_unicode_y_espacios](SensorMetricsTest_la_referencia_acepta_signos_menos_unicode_y_espacios.md) la_referencia_acepta_signos_menos_unicode_y_espacios | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_los_ensayos_se_guardan_y_se_leen_del_archivo_local](SensorMetricsTest_los_ensayos_se_guardan_y_se_leen_del_archivo_local.md) los_ensayos_se_guardan_y_se_leen_del_archivo_local | Unitaria | ✅✅✅ | 0.0623 |
| [SensorMetricsTest_los_pasos_de_referencia_son_solo_enteros_positivos](SensorMetricsTest_los_pasos_de_referencia_son_solo_enteros_positivos.md) los_pasos_de_referencia_son_solo_enteros_positivos | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_referencia_100_con_96_detectados_da_4_por_ciento](SensorMetricsTest_referencia_100_con_96_detectados_da_4_por_ciento.md) referencia_100_con_96_detectados_da_4_por_ciento | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_referencia_de_pasos_cero_no_se_acepta](SensorMetricsTest_referencia_de_pasos_cero_no_se_acepta.md) referencia_de_pasos_cero_no_se_acepta | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_rmse_con_una_lectura_es_su_distancia](SensorMetricsTest_rmse_con_una_lectura_es_su_distancia.md) rmse_con_una_lectura_es_su_distancia | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_rmse_de_3_y_4_metros_es_3_54](SensorMetricsTest_rmse_de_3_y_4_metros_es_3_54.md) rmse_de_3_y_4_metros_es_3_54 | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_rmse_sin_distancias_es_nulo](SensorMetricsTest_rmse_sin_distancias_es_nulo.md) rmse_sin_distancias_es_nulo | Unitaria | ✅✅✅ | 0.0083 |
| [SensorMetricsTest_un_archivo_dañado_no_rompe_la_lectura](SensorMetricsTest_un_archivo_dañado_no_rompe_la_lectura.md) un_archivo_dañado_no_rompe_la_lectura | Unitaria | ✅✅✅ | 0.017 |
| [SensorMetricsTest_validacion_de_la_referencia_gps](SensorMetricsTest_validacion_de_la_referencia_gps.md) validacion_de_la_referencia_gps | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_validacion_del_angulo_de_referencia](SensorMetricsTest_validacion_del_angulo_de_referencia.md) validacion_del_angulo_de_referencia | Unitaria | ✅✅✅ | 0.0027 |
| [SensorValidationViewModelTest_exportar_genera_el_csv_y_eliminar_quita_el_ensayo](SensorValidationViewModelTest_exportar_genera_el_csv_y_eliminar_quita_el_ensayo.md) exportar_genera_el_csv_y_eliminar_quita_el_ensayo | Unitaria | ✅✅✅ | 0.0107 |
| [SensorValidationViewModelTest_finalizar_con_cero_pasos_es_un_ensayo_valido_con_error_100](SensorValidationViewModelTest_finalizar_con_cero_pasos_es_un_ensayo_valido_con_error_100.md) finalizar_con_cero_pasos_es_un_ensayo_valido_con_error_100 | Unitaria | ✅✅✅ | 0.0257 |
| [SensorValidationViewModelTest_giro_90_de_referencia_con_86_estimados_da_error_de_4](SensorValidationViewModelTest_giro_90_de_referencia_con_86_estimados_da_error_de_4.md) giro_90_de_referencia_con_86_estimados_da_error_de_4 | Unitaria | ✅✅✅ | 0.0013 |
| [SensorValidationViewModelTest_giro_a_la_izquierda_usa_referencia_negativa](SensorValidationViewModelTest_giro_a_la_izquierda_usa_referencia_negativa.md) giro_a_la_izquierda_usa_referencia_negativa | Unitaria | ✅✅✅ | 0.0027 |
| [SensorValidationViewModelTest_giro_cancelado_no_guarda_y_sin_sensor_avisa](SensorValidationViewModelTest_giro_cancelado_no_guarda_y_sin_sensor_avisa.md) giro_cancelado_no_guarda_y_sin_sensor_avisa | Unitaria | ✅✅✅ | 0.0033 |
| [SensorValidationViewModelTest_giro_que_cruza_180_se_mide_con_el_sentido_correcto](SensorValidationViewModelTest_giro_que_cruza_180_se_mide_con_el_sentido_correcto.md) giro_que_cruza_180_se_mide_con_el_sentido_correcto | Unitaria | ✅✅✅ | 0.002 |
| [SensorValidationViewModelTest_giro_rechaza_angulos_de_referencia_invalidos](SensorValidationViewModelTest_giro_rechaza_angulos_de_referencia_invalidos.md) giro_rechaza_angulos_de_referencia_invalidos | Unitaria | ✅✅✅ | 0.0007 |
| [SensorValidationViewModelTest_giro_sin_lecturas_nuevas_entre_marcas_no_inventa_un_resultado](SensorValidationViewModelTest_giro_sin_lecturas_nuevas_entre_marcas_no_inventa_un_resultado.md) giro_sin_lecturas_nuevas_entre_marcas_no_inventa_un_resultado | Unitaria | ✅✅✅ | 0.0007 |
| [SensorValidationViewModelTest_gps_cancelado_no_guarda_y_detiene_la_captura](SensorValidationViewModelTest_gps_cancelado_no_guarda_y_detiene_la_captura.md) gps_cancelado_no_guarda_y_detiene_la_captura | Unitaria | ✅✅✅ | 0.0037 |
| [SensorValidationViewModelTest_gps_con_distancias_de_3_y_4_m_da_rmse_de_3_54_y_se_guarda](SensorValidationViewModelTest_gps_con_distancias_de_3_y_4_m_da_rmse_de_3_54_y_se_guarda.md) gps_con_distancias_de_3_y_4_m_da_rmse_de_3_54_y_se_guarda | Unitaria | ✅✅✅ | 0.0023 |
| [SensorValidationViewModelTest_gps_con_referencia_invalida_no_empieza](SensorValidationViewModelTest_gps_con_referencia_invalida_no_empieza.md) gps_con_referencia_invalida_no_empieza | Unitaria | ✅✅✅ | 0.001 |
| [SensorValidationViewModelTest_gps_sin_lecturas_validas_muestra_sin_datos_y_no_guarda](SensorValidationViewModelTest_gps_sin_lecturas_validas_muestra_sin_datos_y_no_guarda.md) gps_sin_lecturas_validas_muestra_sin_datos_y_no_guarda | Unitaria | ✅✅✅ | 0.0013 |
| [SensorValidationViewModelTest_iniciar_reinicia_el_contador_del_ensayo](SensorValidationViewModelTest_iniciar_reinicia_el_contador_del_ensayo.md) iniciar_reinicia_el_contador_del_ensayo | Unitaria | ✅✅✅ | 0.001 |
| [SensorValidationViewModelTest_pasos_100_de_referencia_con_96_detectados_da_4_por_ciento](SensorValidationViewModelTest_pasos_100_de_referencia_con_96_detectados_da_4_por_ciento.md) pasos_100_de_referencia_con_96_detectados_da_4_por_ciento | Unitaria | ✅✅✅ | 0.0033 |
| [SensorValidationViewModelTest_pasos_cancelado_no_se_confunde_con_cero_pasos](SensorValidationViewModelTest_pasos_cancelado_no_se_confunde_con_cero_pasos.md) pasos_cancelado_no_se_confunde_con_cero_pasos | Unitaria | ✅✅✅ | 0.0013 |
| [SensorValidationViewModelTest_pasos_rechaza_referencias_que_no_son_enteros_positivos](SensorValidationViewModelTest_pasos_rechaza_referencias_que_no_son_enteros_positivos.md) pasos_rechaza_referencias_que_no_son_enteros_positivos | Unitaria | ✅✅✅ | 0.001 |
| [SensorValidationViewModelTest_pasos_sin_acelerometro_avisa](SensorValidationViewModelTest_pasos_sin_acelerometro_avisa.md) pasos_sin_acelerometro_avisa | Unitaria | ✅✅✅ | 0.0007 |
| [SensorValidationViewModelTest_permiso_de_ubicacion_denegado_muestra_el_aviso](SensorValidationViewModelTest_permiso_de_ubicacion_denegado_muestra_el_aviso.md) permiso_de_ubicacion_denegado_muestra_el_aviso | Unitaria | ✅✅✅ | 0.001 |
| [GpsIdaVueltaTest_finalLimpioEnIdaYVuelta](GpsIdaVueltaTest_finalLimpioEnIdaYVuelta.md) finalLimpioEnIdaYVuelta | Unitaria | ⏭⏭⏭ | 0.0003 |
| [GpsRegresionTest_laGuardiaDistingueMejoraDeEmpeoro](GpsRegresionTest_laGuardiaDistingueMejoraDeEmpeoro.md) laGuardiaDistingueMejoraDeEmpeoro | Unitaria | ✅✅✅ | 0.001 |
| [DesignScreenshotsTest_p01_login](DesignScreenshotsTest_p01_login.md) p01_login | Sin clasificar | ✅✅✅ | 0.5527 |
| [DesignScreenshotsTest_p02_registro](DesignScreenshotsTest_p02_registro.md) p02_registro | Sin clasificar | ✅✅✅ | 1.1303 |
| [DesignScreenshotsTest_p03_proyectos](DesignScreenshotsTest_p03_proyectos.md) p03_proyectos | Sin clasificar | ✅✅✅ | 0.522 |
| [DesignScreenshotsTest_p03b_proyectos_vacio](DesignScreenshotsTest_p03b_proyectos_vacio.md) p03b_proyectos_vacio | Sin clasificar | ✅✅✅ | 0.5583 |
| [DesignScreenshotsTest_p04_detalle_proyecto](DesignScreenshotsTest_p04_detalle_proyecto.md) p04_detalle_proyecto | Sin clasificar | ✅✅✅ | 0.7517 |
| [DesignScreenshotsTest_p05_midiendo](DesignScreenshotsTest_p05_midiendo.md) p05_midiendo | Sin clasificar | ✅✅✅ | 0.9013 |
| [DesignScreenshotsTest_p06_plano_suavizado](DesignScreenshotsTest_p06_plano_suavizado.md) p06_plano_suavizado | Sin clasificar | ✅✅✅ | 0.7993 |
| [DesignScreenshotsTest_p07_gps](DesignScreenshotsTest_p07_gps.md) p07_gps | Sin clasificar | ✅✅✅ | 0.669 |
| [DesignScreenshotsTest_p08_plano_y_ml](DesignScreenshotsTest_p08_plano_y_ml.md) p08_plano_y_ml | Sin clasificar | ✅✅✅ | 1.6127 |
| [DesignScreenshotsTest_p09_validacion](DesignScreenshotsTest_p09_validacion.md) p09_validacion | Sin clasificar | ✅✅✅ | 1.229 |
| [DesignScreenshotsTest_p10_ajustes](DesignScreenshotsTest_p10_ajustes.md) p10_ajustes | Sin clasificar | ✅✅✅ | 0.654 |
| [DesignScreenshotsTest_p11_dashboard](DesignScreenshotsTest_p11_dashboard.md) p11_dashboard | Sin clasificar | ✅✅✅ | 22.682 |
| [DesignScreenshotsTest_p12_calibracion](DesignScreenshotsTest_p12_calibracion.md) p12_calibracion | Sin clasificar | ✅✅✅ | 0.7513 |
| [DesignScreenshotsTest_p13_gps_transporte](DesignScreenshotsTest_p13_gps_transporte.md) p13_gps_transporte | Sin clasificar | ✅✅✅ | 1.4687 |
| [DesignScreenshotsTest_p14_referencia_gps](DesignScreenshotsTest_p14_referencia_gps.md) p14_referencia_gps | Sin clasificar | ✅✅✅ | 0.7483 |
| [DesignScreenshotsTest_p15_renombrar](DesignScreenshotsTest_p15_renombrar.md) p15_renombrar | Sin clasificar | ✅✅✅ | 1.577 |
