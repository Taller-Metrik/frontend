# Evidencias de pruebas — Frontend (Android)

Generado: 2026-12-16 13:46

**185 de 185 pruebas aprobadas.**

Unitarias e integración JVM: captura de la ejecución en consola. Caja negra, funcionales y humo: captura real de la pantalla del celular.

| ID | Prueba | Tipo | Requisito | Estado |
|----|--------|------|-----------|--------|
| FU-01 | [Área por Shoelace en la app (rectángulo y L)](unitarias/FU-01_area_por_shoelace_en_la_app_rectangulo_y_l.png) | Unitaria | RF-06 | ✅ APROBADO |
| FU-02 | [Ángulos interiores y vértice cóncavo](unitarias/FU-02_angulos_interiores_y_vertice_concavo.png) | Unitaria | RF-06 | ✅ APROBADO |
| FU-03 | [Distancias Euclidiana y Manhattan](unitarias/FU-03_distancias_euclidiana_y_manhattan.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-04 | [Polígono autointersectado y menos de 3 vértices](unitarias/FU-04_poligono_autointersectado_y_menos_de_3_vertices.png) | Unitaria | EX-05, EX-06 | ✅ APROBADO |
| FU-05 | [Suavizado de un recorrido rectangular con ruido](unitarias/FU-05_suavizado_de_un_recorrido_rectangular_con_ruido.png) | Unitaria | RF-05 | ✅ APROBADO |
| FU-06 | [Suavizado de ambientes cóncavos (L y U)](unitarias/FU-06_suavizado_de_ambientes_concavos_l_y_u.png) | Unitaria | RF-05 | ✅ APROBADO |
| FU-07 | [Recorrido que no se cierra](unitarias/FU-07_recorrido_que_no_se_cierra.png) | Unitaria | EX-01 | ✅ APROBADO |
| FU-08 | [Ajuste de giro del giroscopio a 90°](unitarias/FU-08_ajuste_de_giro_del_giroscopio_a_90.png) | Unitaria | RF-02 | ✅ APROBADO |
| FU-09 | [Escalas y sugerencia para A3](unitarias/FU-09_escalas_y_sugerencia_para_a3.png) | Unitaria | RF-10 | ✅ APROBADO |
| FU-10 | [Odómetro acumula distancia y descarta temblor](unitarias/FU-10_odometro_acumula_distancia_y_descarta_temblor.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-100 | [Llegar a la partida cierra aunque el GPS del final esté corrido](unitarias/FU-100_llegar_a_la_partida_cierra_aunque_el_gps_del_final_este_corr.png) | Unitaria | RF-19 | ✅ APROBADO |
| FU-103 | [Ida y vuelta por un puente: valores actuales del final (línea base)](unitarias/FU-103_ida_y_vuelta_por_un_puente_valores_actuales_del_final_linea_.png) | Unitaria | RF-08, RF-19, RF-21 | ✅ APROBADO |
| FU-104 | [Esquinas espurias al final: zigzag, doble toque y en la partida](unitarias/FU-104_esquinas_espurias_al_final_zigzag_doble_toque_y_en_la_partid.png) | Unitaria | RF-18, RF-19, RF-21 | ✅ APROBADO |
| FU-105 | [Las esquinas reales no se descartan](unitarias/FU-105_las_esquinas_reales_no_se_descartan.png) | Unitaria | RF-18, RF-21 | ✅ APROBADO |
| FU-106 | [El cierre se corrige donde la brújula se desvió (al final)](unitarias/FU-106_el_cierre_se_corrige_donde_la_brujula_se_desvio_al_final.png) | Unitaria | RF-08, RF-19 | ✅ APROBADO |
| FU-107 | [Sin deriva de la brújula el resultado no cambia](unitarias/FU-107_sin_deriva_de_la_brujula_el_resultado_no_cambia.png) | Unitaria | RF-08, RF-19 | ✅ APROBADO |
| FU-108 | [La vuelta por el mismo puente queda paralela a la ida, sin zigzag](unitarias/FU-108_la_vuelta_por_el_mismo_puente_queda_paralela_a_la_ida_sin_zi.png) | Unitaria | RF-19, RF-21, EX-06 | ✅ APROBADO |
| FU-109 | [Sin ida y vuelta por el mismo lugar, la figura no cambia](unitarias/FU-109_sin_ida_y_vuelta_por_el_mismo_lugar_la_figura_no_cambia.png) | Unitaria | RF-19 | ✅ APROBADO |
| FU-11 | [Tiempo sin seguimiento y relocalización](unitarias/FU-11_tiempo_sin_seguimiento_y_relocalizacion.png) | Unitaria | EX-02 | ✅ APROBADO |
| FU-110 | [El ajuste GPS no empeora las mediciones que ya salen bien](unitarias/FU-110_el_ajuste_gps_no_empeora_las_mediciones_que_ya_salen_bien.png) | Unitaria | RF-08, RF-19, RF-20 | ✅ APROBADO |
| FU-111 | [Al volver a la partida, «Esquina» pide Finalizar y un doble toque no suma esquinas](unitarias/FU-111_al_volver_a_la_partida_esquina_pide_finalizar_y_un_doble_toq.png) | Unitaria | RF-18, RF-19 | ✅ APROBADO |
| FU-112 | [El final del video «puente parque» sale limpio con la cadena completa](unitarias/FU-112_el_final_del_video_puente_parque_sale_limpio_con_la_cadena_c.png) | Unitaria | RF-08, RF-19 | ✅ APROBADO |
| FU-113 | [Puente angosto: los lados de menos de 2 m se marcan y llegan al plano](unitarias/FU-113_puente_angosto_los_lados_de_menos_de_2_m_se_marcan_y_llegan_.png) | Unitaria | RF-18, RF-19 | ✅ APROBADO |
| FU-114 | [Deshacer la última esquina](unitarias/FU-114_deshacer_la_ultima_esquina.png) | Unitaria | RF-18 | ✅ APROBADO |
| FU-115 | [La limpieza final respeta las esquinas confirmadas (lados de menos de 2 m)](unitarias/FU-115_la_limpieza_final_respeta_las_esquinas_confirmadas_lados_de_.png) | Unitaria | RF-18, RF-19 | ✅ APROBADO |
| FU-116 | [Se guarda el trazo de pantalla y cada etapa antes del suavizado](unitarias/FU-116_se_guarda_el_trazo_de_pantalla_y_cada_etapa_antes_del_suaviz.png) | Unitaria | RF-08 / RF-18 | ✅ APROBADO |
| FU-117 | [El trazo y las etapas sobreviven a la base local y se envían al servidor](unitarias/FU-117_el_trazo_y_las_etapas_sobreviven_a_la_base_local_y_se_envian.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-118 | [Todas las referencias de terreno del backend](unitarias/FU-118_todas_las_referencias_de_terreno_del_backend.png) | Unitaria | RF-13, RF-14 (CU-06) | ✅ APROBADO |
| FU-119 | [Plano importado con su propio modo](unitarias/FU-119_plano_importado_con_su_propio_modo.png) | Unitaria | RF-11 (CU-05) | ✅ APROBADO |
| FU-12 | [Giro entre esquinas con cruce de ±180°](unitarias/FU-12_giro_entre_esquinas_con_cruce_de_180.png) | Unitaria | RF-02 | ✅ APROBADO |
| FU-120 | [Qué comprar y gastos de contratista en el cerco](unitarias/FU-120_que_comprar_y_gastos_de_contratista_en_el_cerco.png) | Unitaria | RF-24, RF-27 (CU-09) | ✅ APROBADO |
| FU-121 | [Gastos de contratista en acabados solo si se contrata](unitarias/FU-121_gastos_de_contratista_en_acabados_solo_si_se_contrata.png) | Unitaria | RF-24 (CU-07) | ✅ APROBADO |
| FU-122 | [Fila de dato con valor largo](unitarias/FU-122_fila_de_dato_con_valor_largo.png) | Unitaria | RNF (usabilidad) | ✅ APROBADO |
| FU-123 | [Distancia entre vértices sin equivocarse](unitarias/FU-123_distancia_entre_vertices_sin_equivocarse.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-124 | [Resumen y escala que se entienden de un vistazo](unitarias/FU-124_resumen_y_escala_que_se_entienden_de_un_vistazo.png) | Unitaria | RF-06, RF-10 | ✅ APROBADO |
| FU-125 | [Linderos y escala del plano de referencia en datos](unitarias/FU-125_linderos_y_escala_del_plano_de_referencia_en_datos.png) | Unitaria | RF-10 | ✅ APROBADO |
| FU-126 | [Error de área y perímetro: estrella de 5 puntas (cóncavo)](unitarias/FU-126_error_de_area_y_perimetro_estrella_de_5_puntas_concavo.png) | Unitaria | RF-06 | ✅ APROBADO |
| FU-128 | [La figura se dibuja centrada en el lienzo](unitarias/FU-128_la_figura_se_dibuja_centrada_en_el_lienzo.png) | Unitaria | RF-04, RNF (usabilidad) | ✅ APROBADO |
| FU-129 | [El DXF se abre o envía como DXF y no como imagen](unitarias/FU-129_el_dxf_se_abre_o_envia_como_dxf_y_no_como_imagen.png) | Unitaria | RF-04, RF-12 | ✅ APROBADO |
| FU-13 | [Detector de pasos del acelerómetro](unitarias/FU-13_detector_de_pasos_del_acelerometro.png) | Unitaria | EX-03 | ✅ APROBADO |
| FU-130 | [El plano DXF queda anclado en el punto de partida del recorrido](unitarias/FU-130_el_plano_dxf_queda_anclado_en_el_punto_de_partida_del_recorr.png) | Unitaria | RF-11, RF-13 | ✅ APROBADO |
| FU-131 | [Error del recorrido frente a las medidas oficiales del plano](unitarias/FU-131_error_del_recorrido_frente_a_las_medidas_oficiales_del_plano.png) | Unitaria | RF-13, RF-14 | ✅ APROBADO |
| FU-132 | [Busca qué esquina del plano es el punto de partida y en qué sentido se caminó](unitarias/FU-132_busca_que_esquina_del_plano_es_el_punto_de_partida_y_en_que_.png) | Unitaria | RF-11 | ✅ APROBADO |
| FU-133 | [Plano y recorrido con distinto número de esquinas](unitarias/FU-133_plano_y_recorrido_con_distinto_numero_de_esquinas.png) | Unitaria | RF-13 | ✅ APROBADO |
| FU-134 | [Cancelar la importación del plano DXF](unitarias/FU-134_cancelar_la_importacion_del_plano_dxf.png) | Unitaria | RF-11 | ✅ APROBADO |
| FU-135 | [Guardar la comparación con el plano DXF y recuperarla al volver](unitarias/FU-135_guardar_la_comparacion_con_el_plano_dxf_y_recuperarla_al_vol.png) | Unitaria | RF-11, RF-13 | ✅ APROBADO |
| FU-136 | [Aviso al salir solo cuando hay algo sin guardar](unitarias/FU-136_aviso_al_salir_solo_cuando_hay_algo_sin_guardar.png) | Unitaria | RF-11 | ✅ APROBADO |
| FU-137 | [El plano interior se dibuja derecho y siempre igual](unitarias/FU-137_el_plano_interior_se_dibuja_derecho_y_siempre_igual.png) | Unitaria | RF-04, RNF (usabilidad) | ✅ APROBADO |
| FU-138 | [El mismo ambiente no sale de cabeza según la esquina de partida](unitarias/FU-138_el_mismo_ambiente_no_sale_de_cabeza_segun_la_esquina_de_part.png) | Unitaria | RF-04, RNF (usabilidad) | ✅ APROBADO |
| FU-139 | [«Por los ejes» va pegado a las paredes en interiores](unitarias/FU-139_por_los_ejes_va_pegado_a_las_paredes_en_interiores.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-14 | [GPS: Haversine, proyección y margen de error](unitarias/FU-14_gps_haversine_proyeccion_y_margen_de_error.png) | Unitaria | RF-08, RF-09 | ✅ APROBADO |
| FU-140 | [Exportar el DXF sin suavizar y el comparativo](unitarias/FU-140_exportar_el_dxf_sin_suavizar_y_el_comparativo.png) | Unitaria | RF-12, OE3 | ✅ APROBADO |
| FU-141 | [Nombre del archivo DXF por etapa](unitarias/FU-141_nombre_del_archivo_dxf_por_etapa.png) | Unitaria | RF-12 | ✅ APROBADO |
| FU-15 | [Área de un terreno con lecturas GPS](unitarias/FU-15_area_de_un_terreno_con_lecturas_gps.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-16 | [Validación del formulario de login](unitarias/FU-16_validacion_del_formulario_de_login.png) | Unitaria | RF-16 | ✅ APROBADO |
| FU-17 | [Error del servidor visible en el login](unitarias/FU-17_error_del_servidor_visible_en_el_login.png) | Unitaria | RF-16 | ✅ APROBADO |
| FU-18 | [Recorrido completo en el ViewModel de medición](unitarias/FU-18_recorrido_completo_en_el_viewmodel_de_medicion.png) | Unitaria | RF-01 a RF-06 | ✅ APROBADO |
| FU-19 | [Recorrido demasiado corto](unitarias/FU-19_recorrido_demasiado_corto.png) | Unitaria | EX-05 | ✅ APROBADO |
| FU-20 | [GPS: calibración y área en el ViewModel](unitarias/FU-20_gps_calibracion_y_area_en_el_viewmodel.png) | Unitaria | RF-08, RF-09 | ✅ APROBADO |
| FU-21 | [Plano: medidas en papel y nombre del DXF](unitarias/FU-21_plano_medidas_en_papel_y_nombre_del_dxf.png) | Unitaria | RF-10, RF-12 | ✅ APROBADO |
| FU-22 | [Validadores de entrada (correo, contraseña, lecturas, modo)](unitarias/FU-22_validadores_de_entrada_correo_contrasena_lecturas_modo.png) | Unitaria | RF-13, RF-16 | ✅ APROBADO |
| FU-23 | [Filtro GPS según el transporte](unitarias/FU-23_filtro_gps_segun_el_transporte.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-24 | [Calibración del largo de paso](unitarias/FU-24_calibracion_del_largo_de_paso.png) | Unitaria | Calibración | ✅ APROBADO |
| FU-25 | [Cierre del recorrido con tolerancia adaptativa](unitarias/FU-25_cierre_del_recorrido_con_tolerancia_adaptativa.png) | Unitaria | RF-05 | ✅ APROBADO |
| FU-26 | [Recorrido que empieza a mitad de una pared](unitarias/FU-26_recorrido_que_empieza_a_mitad_de_una_pared.png) | Unitaria | RF-05 | ✅ APROBADO |
| FU-27 | [Saltos del seguimiento por velocidad imposible](unitarias/FU-27_saltos_del_seguimiento_por_velocidad_imposible.png) | Unitaria | EX-02 | ✅ APROBADO |
| FU-28 | [Deriva al recuperar el seguimiento no suma distancia](unitarias/FU-28_deriva_al_recuperar_el_seguimiento_no_suma_distancia.png) | Unitaria | EX-02 | ✅ APROBADO |
| FU-29 | [Calibración de ARCore antes de medir](unitarias/FU-29_calibracion_de_arcore_antes_de_medir.png) | Unitaria | EX-02 | ✅ APROBADO |
| FU-30 | [Avisos sin parpadeo](unitarias/FU-30_avisos_sin_parpadeo.png) | Unitaria | EX-02 | ✅ APROBADO |
| FU-31 | [Quieto con balanceo no suma distancia](unitarias/FU-31_quieto_con_balanceo_no_suma_distancia.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-32 | [Altura del piso sin plano de ARCore](unitarias/FU-32_altura_del_piso_sin_plano_de_arcore.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-33 | [Mira sobre el piso](unitarias/FU-33_mira_sobre_el_piso.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-34 | [Mira: temblor quieto no suma, barrido deliberado sí](unitarias/FU-34_mira_temblor_quieto_no_suma_barrido_deliberado_si.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-35 | [Cortes breves del seguimiento no traban la calibración](unitarias/FU-35_cortes_breves_del_seguimiento_no_traban_la_calibracion.png) | Unitaria | EX-02 | ✅ APROBADO |
| FU-36 | [Piso estimado en superficies sin textura](unitarias/FU-36_piso_estimado_en_superficies_sin_textura.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-37 | [Tras un salto de la mira se sigue midiendo](unitarias/FU-37_tras_un_salto_de_la_mira_se_sigue_midiendo.png) | Unitaria | RF-01 | ✅ APROBADO |
| FU-38 | [GPS: se recupera de un ancla falsa (rebote de señal)](unitarias/FU-38_gps_se_recupera_de_un_ancla_falsa_rebote_de_senal.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-39 | [GPS: punto de partida desde la calibración](unitarias/FU-39_gps_punto_de_partida_desde_la_calibracion.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-40 | [GPS: quieto no avanza aunque la señal pasee](unitarias/FU-40_gps_quieto_no_avanza_aunque_la_senal_pasee.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-41 | [GPS a pie: pasos + brújula corregidos con GPS](unitarias/FU-41_gps_a_pie_pasos_brujula_corregidos_con_gps.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-42 | [GPS a pie en el ViewModel: quieto no avanza, caminando dibuja cada paso](unitarias/FU-42_gps_a_pie_en_el_viewmodel_quieto_no_avanza_caminando_dibuja_.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-43 | [Resumen de la calidad de señal GNSS](unitarias/FU-43_resumen_de_la_calidad_de_senal_gnss.png) | Unitaria | RF-20 | ✅ APROBADO |
| FU-44 | [Fijación de una esquina con descarte de saltos](unitarias/FU-44_fijacion_de_una_esquina_con_descarte_de_saltos.png) | Unitaria | RF-18 | ✅ APROBADO |
| FU-45 | [Incertidumbre del área de un cuadrado](unitarias/FU-45_incertidumbre_del_area_de_un_cuadrado.png) | Unitaria | RF-21 | ✅ APROBADO |
| FU-46 | [Polígono con esquinas fijadas y cierre](unitarias/FU-46_poligono_con_esquinas_fijadas_y_cierre.png) | Unitaria | RF-18 / RF-19 | ✅ APROBADO |
| FU-47 | [Datos nuevos de la lectura GPS en el JSON del backend](unitarias/FU-47_datos_nuevos_de_la_lectura_gps_en_el_json_del_backend.png) | Unitaria | RF-18 / RF-20 | ✅ APROBADO |
| FU-48 | [Terreno a pie con esquinas al toque y cierre en la partida](unitarias/FU-48_terreno_a_pie_con_esquinas_al_toque_y_cierre_en_la_partida.png) | Unitaria | RF-18 / RF-19 / RF-21 | ✅ APROBADO |
| FU-49 | [Un toque doble en la misma esquina no la duplica](unitarias/FU-49_un_toque_doble_en_la_misma_esquina_no_la_duplica.png) | Unitaria | RF-18 | ✅ APROBADO |
| FU-50 | [Sin esquinas marcadas se usa el recorrido continuo](unitarias/FU-50_sin_esquinas_marcadas_se_usa_el_recorrido_continuo.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-51 | [Descargar el informe técnico desde el plano](unitarias/FU-51_descargar_el_informe_tecnico_desde_el_plano.png) | Unitaria | RF-28 (CU-10) | ✅ APROBADO |
| FU-52 | [Tipo de archivo al guardar en Descargas](unitarias/FU-52_tipo_de_archivo_al_guardar_en_descargas.png) | Unitaria | RF-12 / RF-28 | ✅ APROBADO |
| FU-53 | [Calcular el metrado del cerco desde la app](unitarias/FU-53_calcular_el_metrado_del_cerco_desde_la_app.png) | Unitaria | RF-27 (CU-09) | ✅ APROBADO |
| FU-54 | [Presupuesto del cerco con precios ingresados](unitarias/FU-54_presupuesto_del_cerco_con_precios_ingresados.png) | Unitaria | RF-24 (CU-09) | ✅ APROBADO |
| FU-55 | [Datos inválidos del cerco](unitarias/FU-55_datos_invalidos_del_cerco.png) | Unitaria | RF-27 | ✅ APROBADO |
| FU-56 | [Calcular el metrado de acabados desde la app](unitarias/FU-56_calcular_el_metrado_de_acabados_desde_la_app.png) | Unitaria | RF-22 (CU-07) | ✅ APROBADO |
| FU-57 | [Vano inválido en acabados](unitarias/FU-57_vano_invalido_en_acabados.png) | Unitaria | RF-22 / EX-08 | ✅ APROBADO |
| FU-58 | [Precio propio de un material](unitarias/FU-58_precio_propio_de_un_material.png) | Unitaria | RF-23 | ✅ APROBADO |
| FU-59 | [Metrado del cerco desactualizado](unitarias/FU-59_metrado_del_cerco_desactualizado.png) | Unitaria | RF-27 | ✅ APROBADO |
| FU-60 | [Presupuesto de acabados desactualizado](unitarias/FU-60_presupuesto_de_acabados_desactualizado.png) | Unitaria | RF-22 / RF-23 | ✅ APROBADO |
| FU-61 | [Partidas sin precio con su nombre](unitarias/FU-61_partidas_sin_precio_con_su_nombre.png) | Unitaria | RF-24 | ✅ APROBADO |
| FU-62 | [Unir ambientes del proyecto desde la app](unitarias/FU-62_unir_ambientes_del_proyecto_desde_la_app.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-63 | [Datos inválidos del plano de vivienda](unitarias/FU-63_datos_invalidos_del_plano_de_vivienda.png) | Unitaria | RF-25 / EX-08 | ✅ APROBADO |
| FU-64 | [Descargar el DXF de la vivienda](unitarias/FU-64_descargar_el_dxf_de_la_vivienda.png) | Unitaria | RF-26 (CU-08) | ✅ APROBADO |
| FU-65 | [Pasos solo en racha de caminata](unitarias/FU-65_pasos_solo_en_racha_de_caminata.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-66 | [Quieto a pie: ni pasos falsos ni paseo del GPS](unitarias/FU-66_quieto_a_pie_ni_pasos_falsos_ni_paseo_del_gps.png) | Unitaria | RF-07 / RF-08 | ✅ APROBADO |
| FU-67 | [Quieto con GPS solo: el Doppler frena el paseo](unitarias/FU-67_quieto_con_gps_solo_el_doppler_frena_el_paseo.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-68 | [Marcar puertas al medir y empezar un ambiente en una puerta](unitarias/FU-68_marcar_puertas_al_medir_y_empezar_un_ambiente_en_una_puerta.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-69 | [Unir automáticamente por las puertas](unitarias/FU-69_unir_automaticamente_por_las_puertas.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-70 | [La medición de precisión espera señal de exterior](unitarias/FU-70_la_medicion_de_precision_espera_senal_de_exterior.png) | Unitaria | RF-09 | ✅ APROBADO |
| FU-71 | [Recorrido demasiado pequeño para GPS](unitarias/FU-71_recorrido_demasiado_pequeno_para_gps.png) | Unitaria | RF-08 / EX-04 | ✅ APROBADO |
| FU-72 | [Terreno GPS que se cruza consigo mismo](unitarias/FU-72_terreno_gps_que_se_cruza_consigo_mismo.png) | Unitaria | RF-08 / EX-06 | ✅ APROBADO |
| FU-73 | [La cola final no cruza el terreno](unitarias/FU-73_la_cola_final_no_cruza_el_terreno.png) | Unitaria | RF-08 / EX-06 | ✅ APROBADO |
| FU-74 | [Cierre exacto en el punto de partida](unitarias/FU-74_cierre_exacto_en_el_punto_de_partida.png) | Unitaria | RF-08 / RF-19 | ✅ APROBADO |
| FU-75 | [Poligonal ajustada a las esquinas y cerrada en la partida](unitarias/FU-75_poligonal_ajustada_a_las_esquinas_y_cerrada_en_la_partida.png) | Unitaria | RF-08 / RF-18 / RF-19 | ✅ APROBADO |
| FU-76 | [No se fuerza el cierre si no se volvió a la partida](unitarias/FU-76_no_se_fuerza_el_cierre_si_no_se_volvio_a_la_partida.png) | Unitaria | RF-19 | ✅ APROBADO |
| FU-77 | [Rumbo promedio del paso (media circular)](unitarias/FU-77_rumbo_promedio_del_paso_media_circular.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-79 | [Esquinas al toque solo con GPS (bici, moto, carro)](unitarias/FU-79_esquinas_al_toque_solo_con_gps_bici_moto_carro.png) | Unitaria | RF-18 / RF-19 | ✅ APROBADO |
| FU-80 | [Contorno de la casa comparado con la suma de los ambientes](unitarias/FU-80_contorno_de_la_casa_comparado_con_la_suma_de_los_ambientes.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-81 | [El trazo no salta al empezar a corregir con GPS](unitarias/FU-81_el_trazo_no_salta_al_empezar_a_corregir_con_gps.png) | Unitaria | RF-07 / RF-08 | ✅ APROBADO |
| FU-82 | [Brújula recién encendida al empezar](unitarias/FU-82_brujula_recien_encendida_al_empezar.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-83 | [Brújula encendida desde la medición de precisión](unitarias/FU-83_brujula_encendida_desde_la_medicion_de_precision.png) | Unitaria | RF-07 | ✅ APROBADO |
| FU-84 | [Una lectura GPS vieja al empezar no entra al recorrido](unitarias/FU-84_una_lectura_gps_vieja_al_empezar_no_entra_al_recorrido.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-85 | [La partida queda fija mientras se recorre](unitarias/FU-85_la_partida_queda_fija_mientras_se_recorre.png) | Unitaria | RF-08 / RF-19 | ✅ APROBADO |
| FU-86 | [Brújula torcida al empezar: el terreno final sale bien](unitarias/FU-86_brujula_torcida_al_empezar_el_terreno_final_sale_bien.png) | Unitaria | RF-08 / RF-18 / RF-19 | ✅ APROBADO |
| FU-87 | [Imán: un ambiente soltado cerca de otro se pega a su muro](unitarias/FU-87_iman_un_ambiente_soltado_cerca_de_otro_se_pega_a_su_muro.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-88 | [Ambientes iniciales sin encimarse](unitarias/FU-88_ambientes_iniciales_sin_encimarse.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-89 | [Panel interactivo: arrastrar la cocina junto a la sala y armar la planta](unitarias/FU-89_panel_interactivo_arrastrar_la_cocina_junto_a_la_sala_y_arma.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-90 | [Enderezar un ambiente medido en diagonal](unitarias/FU-90_enderezar_un_ambiente_medido_en_diagonal.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-91 | [Al separar dos ambientes se borra su unión](unitarias/FU-91_al_separar_dos_ambientes_se_borra_su_union.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-92 | [La planta armada se ve como el panel](unitarias/FU-92_la_planta_armada_se_ve_como_el_panel.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-93 | [Imán con un ambiente medido en el otro sentido](unitarias/FU-93_iman_con_un_ambiente_medido_en_el_otro_sentido.png) | Unitaria | RF-25 (CU-08) | ✅ APROBADO |
| FU-94 | [Acabados interiores sin materiales del cerco](unitarias/FU-94_acabados_interiores_sin_materiales_del_cerco.png) | Unitaria | RF-23 (CU-07) | ✅ APROBADO |
| FU-95 | [La partida no se corre con el arranque del GPS](unitarias/FU-95_la_partida_no_se_corre_con_el_arranque_del_gps.png) | Unitaria | RF-08, RF-09 | ✅ APROBADO |
| FU-96 | [Sin lecturas de Wi-Fi o red celular ni de calentamiento en la partida](unitarias/FU-96_sin_lecturas_de_wi_fi_o_red_celular_ni_de_calentamiento_en_l.png) | Unitaria | RF-08, RF-20 | ✅ APROBADO |
| FU-97 | [Un rebote en la medición de precisión no mueve la partida](unitarias/FU-97_un_rebote_en_la_medicion_de_precision_no_mueve_la_partida.png) | Unitaria | RF-08 | ✅ APROBADO |
| FU-98 | [El dibujo sigue la caminata aunque el GPS llegue atrasado](unitarias/FU-98_el_dibujo_sigue_la_caminata_aunque_el_gps_llegue_atrasado.png) | Unitaria | RF-07, RF-08 | ✅ APROBADO |
| FU-99 | [Un puente angosto no se cruza al cerrar](unitarias/FU-99_un_puente_angosto_no_se_cruza_al_cerrar.png) | Unitaria | RF-08, RF-19, EX-06 | ✅ APROBADO |
| FI-01 | [Login: formulario, token guardado y cabecera Authorization](integracion/FI-01_login_formulario_token_guardado_y_cabecera_authorization.png) | Integración | RF-16 | ✅ APROBADO |
| FI-02 | [Mensaje de error del backend](integracion/FI-02_mensaje_de_error_del_backend.png) | Integración | RF-16 | ✅ APROBADO |
| FI-03 | [Crear y listar proyectos](integracion/FI-03_crear_y_listar_proyectos.png) | Integración | RF-16 | ✅ APROBADO |
| FI-04 | [Sincronizar recorrido medido sin conexión](integracion/FI-04_sincronizar_recorrido_medido_sin_conexion.png) | Integración | RF-17 | ✅ APROBADO |
| FI-05 | [Descarga del DXF y análisis ML](integracion/FI-05_descarga_del_dxf_y_analisis_ml.png) | Integración | RF-12, RF-15 | ✅ APROBADO |
| FI-06 | [Enviar lecturas de wincha](integracion/FI-06_enviar_lecturas_de_wincha.png) | Integración | RF-13, RF-14 | ✅ APROBADO |
| FI-07 | [Cambio de URL del servidor en caliente](integracion/FI-07_cambio_de_url_del_servidor_en_caliente.png) | Integración | RNF-09 | ✅ APROBADO |
| FI-08 | [Room guarda y recupera el recorrido sin pérdida](integracion/FI-08_room_guarda_y_recupera_el_recorrido_sin_perdida.png) | Integración | RF-17, RNF-04 | ✅ APROBADO |
| FI-09 | [Sincronización de pendientes con Room y la API](integracion/FI-09_sincronizacion_de_pendientes_con_room_y_la_api.png) | Integración | RF-17, EX-07 | ✅ APROBADO |
| FI-10 | [Abrir una medición del servidor con sus vértices](integracion/FI-10_abrir_una_medicion_del_servidor_con_sus_vertices.png) | Integración | RF-17 | ✅ APROBADO |
| FI-11 | [Descarga del informe técnico en PDF](integracion/FI-11_descarga_del_informe_tecnico_en_pdf.png) | Integración | RF-28 (CU-10) | ✅ APROBADO |
| FI-12 | [Metrado del cerco perimétrico por la API](integracion/FI-12_metrado_del_cerco_perimetrico_por_la_api.png) | Integración | RF-27 (CU-09) | ✅ APROBADO |
| FI-13 | [Plano de vivienda por la API](integracion/FI-13_plano_de_vivienda_por_la_api.png) | Integración | RF-25 (CU-08) | ✅ APROBADO |
| FI-14 | [Unión por puerta en el JSON del plano de vivienda](integracion/FI-14_union_por_puerta_en_el_json_del_plano_de_vivienda.png) | Integración | RF-25 (CU-08) | ✅ APROBADO |
| FI-15 | [Abrir un plano importado del servidor](integracion/FI-15_abrir_un_plano_importado_del_servidor.png) | Integración | RF-11 (CU-05), RF-17 | ✅ APROBADO |
| FI-16 | [Descarga del DXF crudo y comparativo](integracion/FI-16_descarga_del_dxf_crudo_y_comparativo.png) | Integración | RF-12, OE3 | ✅ APROBADO |
| FI-21 | [Registro: normaliza correo y nombre, y abre sesión](integracion/FI-21_registro_normaliza_correo_y_nombre_y_abre_sesion.png) | Integración | RF-16 | ✅ APROBADO |
| FI-22 | [Renombrar y eliminar proyecto](integracion/FI-22_renombrar_y_eliminar_proyecto.png) | Integración | RF-16 | ✅ APROBADO |
| FI-23 | [Listar los recorridos de un proyecto en el servidor](integracion/FI-23_listar_los_recorridos_de_un_proyecto_en_el_servidor.png) | Integración | RF-17 | ✅ APROBADO |
| FI-24 | [Terreno GPS: referencia externa omite los campos nulos](integracion/FI-24_terreno_gps_referencia_externa_omite_los_campos_nulos.png) | Integración | RF-14 | ✅ APROBADO |
| FI-25 | [Reporte de validación: 409 significa «aún sin medidas»](integracion/FI-25_reporte_de_validacion_409_significa_aun_sin_medidas.png) | Integración | RF-13 | ✅ APROBADO |
| FI-26 | [Calibración: se envía el tipo y los parámetros](integracion/FI-26_calibracion_se_envia_el_tipo_y_los_parametros.png) | Integración | RF-05 | ✅ APROBADO |
| FI-27 | [Mensajes de error: sin conexión, 404, 500 y 401 sin detalle](integracion/FI-27_mensajes_de_error_sin_conexion_404_500_y_401_sin_detalle.png) | Integración | RNF-09 | ✅ APROBADO |
| FI-28 | [userMessage() da el mismo texto cada vez que se llama](integracion/FI-28_usermessage_da_el_mismo_texto_cada_vez_que_se_llama.png) | Integración | RNF-09 | ✅ APROBADO |
| FC-01 | [Login: particiones del correo y contraseña vacía](caja-negra/FC-01_login_particiones_del_correo_y_contrasena_vacia.png) | Caja | RF-16 | ✅ APROBADO |
| FC-02 | [Registro: valores límite de la contraseña](caja-negra/FC-02_registro_valores_limite_de_la_contrasena.png) | Caja | RF-16, RNF-07 | ✅ APROBADO |
| FC-03 | [Lecturas de wincha: entradas inválidas y límites](caja-negra/FC-03_lecturas_de_wincha_entradas_invalidas_y_limites.png) | Caja | RF-13 | ✅ APROBADO |
| FC-04 | [Ajustes: modo de medición](caja-negra/FC-04_ajustes_modo_de_medicion.png) | Caja | RNF-06 | ✅ APROBADO |
| FC-05 | [Plano: cambio de escala y distancias](caja-negra/FC-05_plano_cambio_de_escala_y_distancias.png) | Caja | RF-07, RF-10 | ✅ APROBADO |
| FF-01 | [Inicio de sesión y creación de proyecto](funcionales/FF-01_inicio_de_sesion_y_creacion_de_proyecto.png) | Funcional | CU-01 (RF-16) | ✅ APROBADO |
| FF-02 | [Medir un ambiente y exportar el plano a DXF](funcionales/FF-02_medir_un_ambiente_y_exportar_el_plano_a_dxf.png) | Funcional | CU-01, CU-04 (RF-01 a RF-12) | ✅ APROBADO |
| FF-03 | [Análisis ML y validación con wincha](funcionales/FF-03_analisis_ml_y_validacion_con_wincha.png) | Funcional | CU-06 (RF-13, RF-14, RF-15) | ✅ APROBADO |
| FF-04 | [Flujo completo: registro → proyecto → recorrido → DXF → wincha](funcionales/FF-04_flujo_completo_registro_proyecto_recorrido_dxf_wincha.png) | Funcional | CU-01 a CU-05 | ✅ APROBADO |
| FF-05 | [Sin conexión: el recorrido queda pendiente y se envía al volver la red](funcionales/FF-05_sin_conexion_el_recorrido_queda_pendiente_y_se_envia_al_volv.png) | Funcional | RF-17 | ✅ APROBADO |
| FF-06 | [Sesión caducada a mitad del flujo y cierre de sesión](funcionales/FF-06_sesion_caducada_a_mitad_del_flujo_y_cierre_de_sesion.png) | Funcional | RF-16 | ✅ APROBADO |
| FH-01 | [Humo: el núcleo geométrico calcula área y perímetro](humo/FH-01_humo_el_nucleo_geometrico_calcula_area_y_perimetro.png) | Humo | RF-06 | ✅ APROBADO |
| FH-02 | [Humo: un recorrido simple se suaviza a un plano de 4 vértices](humo/FH-02_humo_un_recorrido_simple_se_suaviza_a_un_plano_de_4_vertices.png) | Humo | RF-03 | ✅ APROBADO |
| FH-03 | [Humo: el cliente HTTP llega al servidor y lee la respuesta](humo/FH-03_humo_el_cliente_http_llega_al_servidor_y_lee_la_respuesta.png) | Humo | RNF-09 | ✅ APROBADO |
| FH-04 | [Humo: la app arranca y muestra el inicio de sesión](humo/FH-04_humo_la_app_arranca_y_muestra_el_inicio_de_sesion.png) | Humo | CU-01 | ✅ APROBADO |
| FL-01 | [Carga: 2 000 consultas de proyectos con 50 en paralelo](carga/FL-01_carga_2_000_consultas_de_proyectos_con_50_en_paralelo.png) | Carga | RNF-01 | ✅ APROBADO |
| FL-02 | [Carga: 500 inicios de sesión simultáneos (login + /me)](carga/FL-02_carga_500_inicios_de_sesion_simultaneos_login_me.png) | Carga | RNF-01 | ✅ APROBADO |
| FB-01 | [snapTurnAngle: ramas dentro y fuera de la tolerancia (límite exacto)](caja-blanca/FB-01_snapturnangle_ramas_dentro_y_fuera_de_la_tolerancia_limite_e.png) | Caja | RF-02 | ✅ APROBADO |
| FB-02 | [closureTolerance: piso (base), tramo proporcional y techo de 3 m](caja-blanca/FB-02_closuretolerance_piso_base_tramo_proporcional_y_techo_de_3_m.png) | Caja | RF-03 | ✅ APROBADO |
| FB-03 | [trimLoop: trazo corto, sin regreso al inicio y con regreso](caja-blanca/FB-03_trimloop_trazo_corto_sin_regreso_al_inicio_y_con_regreso.png) | Caja | RF-03 | ✅ APROBADO |
| FB-04 | [normalize: duplicados, punto de cierre repetido y menos de 3 vértices](caja-blanca/FB-04_normalize_duplicados_punto_de_cierre_repetido_y_menos_de_3_v.png) | Caja | RF-06 | ✅ APROBADO |
| FB-05 | [isSimple: lados cruzados, sin cruce y lados que solo se tocan](caja-blanca/FB-05_issimple_lados_cruzados_sin_cruce_y_lados_que_solo_se_tocan.png) | Caja | RF-06 | ✅ APROBADO |
| FB-06 | [smoothTrack: menos de 3 puntos distintos y recorrido demasiado corto](caja-blanca/FB-06_smoothtrack_menos_de_3_puntos_distintos_y_recorrido_demasiad.png) | Caja | RF-03 | ✅ APROBADO |
| FE-01 | [E2E: de la app al backend real (login, plano, DXF, ML y validación)](e2e/FE-01_e2e_de_la_app_al_backend_real_login_plano_dxf_ml_y_validacio.png) | E2E | CU-01, CU-02, CU-04, CU-06 | ✅ APROBADO |
