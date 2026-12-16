# Pruebas ejecutadas

Commit `cd98ef8-con-cambios` · 3 corridas · generado 2026-12-16T12:50:23

| Prueba | Tipo | Resultado por corrida | Tiempo medio (s) |
|---|---|---|---|
| [FB-01](FB-01.md) snapTurnAngle: ramas dentro y fuera de la tolerancia (límite exacto) | Caja blanca | ✅✅✅ | 0.0003 |
| [FB-02](FB-02.md) closureTolerance: piso (base), tramo proporcional y techo de 3 m | Caja blanca | ✅✅✅ | 0.0007 |
| [FB-03](FB-03.md) trimLoop: trazo corto, sin regreso al inicio y con regreso | Caja blanca | ✅✅✅ | 0.0017 |
| [FB-04](FB-04.md) normalize: duplicados, punto de cierre repetido y menos de 3 vértices | Caja blanca | ✅✅✅ | 0.0003 |
| [FB-05](FB-05.md) isSimple: lados cruzados, sin cruce y lados que solo se tocan | Caja blanca | ✅✅✅ | 0.0003 |
| [FB-06](FB-06.md) smoothTrack: menos de 3 puntos distintos y recorrido demasiado corto | Caja blanca | ✅✅✅ | 0.0013 |
| [FF-04](FF-04.md) Flujo completo: registro → proyecto → recorrido → DXF → wincha | Funcional | ✅✅✅ | 0.0407 |
| [FF-05](FF-05.md) Sin conexión: el recorrido queda pendiente y se envía al volver la red | Funcional | ✅✅✅ | 0.057 |
| [FF-06](FF-06.md) Sesión caducada a mitad del flujo y cierre de sesión | Funcional | ✅✅✅ | 0.093 |
| [FH-01](FH-01.md) Humo: el núcleo geométrico calcula área y perímetro | Humo | ✅✅✅ | 0.0003 |
| [FH-02](FH-02.md) Humo: un recorrido simple se suaviza a un plano de 4 vértices | Humo | ✅✅✅ | 0.0053 |
| [FH-03](FH-03.md) Humo: el cliente HTTP llega al servidor y lee la respuesta | Humo | ✅✅✅ | 0.043 |
| [FI-01](FI-01.md) Login: formulario, token guardado y cabecera Authorization | Integración | ✅✅✅ | 0.0147 |
| [FI-02](FI-02.md) Mensaje de error del backend | Integración | ✅✅✅ | 0.023 |
| [FI-03](FI-03.md) Crear y listar proyectos | Integración | ✅✅✅ | 0.0257 |
| [FI-04](FI-04.md) Sincronizar recorrido medido sin conexión | Integración | ✅✅✅ | 0.0353 |
| [FI-05](FI-05.md) Descarga del DXF y análisis ML | Integración | ✅✅✅ | 0.0457 |
| [FI-06](FI-06.md) Enviar lecturas de wincha | Integración | ✅✅✅ | 0.029 |
| [FI-07](FI-07.md) Cambio de URL del servidor en caliente | Integración | ✅✅✅ | 0.0317 |
| [FI-10](FI-10.md) Abrir una medición del servidor con sus vértices | Integración | ✅✅✅ | 0.0203 |
| [FI-11](FI-11.md) Descarga del informe técnico en PDF | Integración | ✅✅✅ | 0.0173 |
| [FI-12](FI-12.md) Metrado del cerco perimétrico por la API | Integración | ✅✅✅ | 0.0327 |
| [FI-13](FI-13.md) Plano de vivienda por la API | Integración | ✅✅✅ | 0.0367 |
| [FI-14](FI-14.md) Unión por puerta en el JSON del plano de vivienda | Integración | ✅✅✅ | 0.019 |
| [FI-15](FI-15.md) Abrir un plano importado del servidor | Integración | ✅✅✅ | 0.026 |
| [FI-16](FI-16.md) Descarga del DXF crudo y comparativo | Integración | ✅✅✅ | 0.0227 |
| [FI-21](FI-21.md) Registro: normaliza correo y nombre, y abre sesión | Integración | ✅✅✅ | 0.0397 |
| [FI-22](FI-22.md) Renombrar y eliminar proyecto | Integración | ✅✅✅ | 0.0773 |
| [FI-23](FI-23.md) Listar los recorridos de un proyecto en el servidor | Integración | ✅✅✅ | 0.0237 |
| [FI-24](FI-24.md) Terreno GPS: referencia externa omite los campos nulos | Integración | ✅✅✅ | 0.0273 |
| [FI-25](FI-25.md) Reporte de validación: 409 significa «aún sin medidas» | Integración | ✅✅✅ | 0.03 |
| [FI-26](FI-26.md) Calibración: se envía el tipo y los parámetros | Integración | ✅✅✅ | 0.0357 |
| [FI-27](FI-27.md) Mensajes de error: sin conexión, 404, 500 y 401 sin detalle | Integración | ✅✅✅ | 0.0567 |
| [FI-28](FI-28.md) userMessage() da el mismo texto cada vez que se llama | Integración | ✅✅✅ | 0.6717 |
| [FL-01](FL-01.md) Carga: 2 000 consultas de proyectos con 50 en paralelo | Carga | ✅✅✅ | 0.5807 |
| [FL-02](FL-02.md) Carga: 500 inicios de sesión simultáneos (login + /me) | Carga | ✅✅✅ | 0.969 |
| [FU-01](FU-01.md) Área por Shoelace en la app (rectángulo y L) | Unitaria | ✅✅✅ | 0.0117 |
| [FU-02](FU-02.md) Ángulos interiores y vértice cóncavo | Unitaria | ✅✅✅ | 0.002 |
| [FU-03](FU-03.md) Distancias Euclidiana y Manhattan | Unitaria | ✅✅✅ | 0.0557 |
| [FU-04](FU-04.md) Polígono autointersectado y menos de 3 vértices | Unitaria | ✅✅✅ | 0.005 |
| [FU-05](FU-05.md) Suavizado de un recorrido rectangular con ruido | Unitaria | ✅✅✅ | 0.0363 |
| [FU-06](FU-06.md) Suavizado de ambientes cóncavos (L y U) | Unitaria | ✅✅✅ | 0.015 |
| [FU-07](FU-07.md) Recorrido que no se cierra | Unitaria | ✅✅✅ | 0.006 |
| [FU-08](FU-08.md) Ajuste de giro del giroscopio a 90° | Unitaria | ✅✅✅ | 0.002 |
| [FU-09](FU-09.md) Escalas y sugerencia para A3 | Unitaria | ✅✅✅ | 0.029 |
| [FU-10](FU-10.md) Odómetro acumula distancia y descarta temblor | Unitaria | ✅✅✅ | 0.0027 |
| [FU-100](FU-100.md) Llegar a la partida cierra aunque el GPS del final esté corrido | Unitaria | ✅✅✅ | 0.001 |
| [FU-103](FU-103.md) Ida y vuelta por un puente: valores actuales del final (línea base) | Unitaria | ✅✅✅ | 0.0393 |
| [FU-104](FU-104.md) Esquinas espurias al final: zigzag, doble toque y en la partida | Unitaria | ✅✅✅ | 0.0193 |
| [FU-105](FU-105.md) Las esquinas reales no se descartan | Unitaria | ✅✅✅ | 0.003 |
| [FU-106](FU-106.md) El cierre se corrige donde la brújula se desvió (al final) | Unitaria | ✅✅✅ | 0.013 |
| [FU-107](FU-107.md) Sin deriva de la brújula el resultado no cambia | Unitaria | ✅✅✅ | 0.0143 |
| [FU-108](FU-108.md) La vuelta por el mismo puente queda paralela a la ida, sin zigzag | Unitaria | ✅✅✅ | 0.004 |
| [FU-109](FU-109.md) Sin ida y vuelta por el mismo lugar, la figura no cambia | Unitaria | ✅✅✅ | 0.007 |
| [FU-11](FU-11.md) Tiempo sin seguimiento y relocalización | Unitaria | ✅✅✅ | 0.0017 |
| [FU-110](FU-110.md) El ajuste GPS no empeora las mediciones que ya salen bien | Unitaria | ✅✅✅ | 0.008 |
| [FU-111](FU-111.md) Al volver a la partida, «Esquina» pide Finalizar y un doble toque no suma esquinas | Unitaria | ✅✅✅ | 0.0533 |
| [FU-112](FU-112.md) El final del video «puente parque» sale limpio con la cadena completa | Unitaria | ✅✅✅ | 0.0427 |
| [FU-113](FU-113.md) Puente angosto: los lados de menos de 2 m se marcan y llegan al plano | Unitaria | ✅✅✅ | 0.0413 |
| [FU-114](FU-114.md) Deshacer la última esquina | Unitaria | ✅✅✅ | 0.0253 |
| [FU-115](FU-115.md) La limpieza final respeta las esquinas confirmadas (lados de menos de 2 m) | Unitaria | ✅✅✅ | 0.0013 |
| [FU-116](FU-116.md) Se guarda el trazo de pantalla y cada etapa antes del suavizado | Unitaria | ✅✅✅ | 0.0797 |
| [FU-117](FU-117.md) El trazo y las etapas sobreviven a la base local y se envían al servidor | Unitaria | ✅✅✅ | 0.008 |
| [FU-118](FU-118.md) Todas las referencias de terreno del backend | Unitaria | ✅✅✅ | 0.0023 |
| [FU-119](FU-119.md) Plano importado con su propio modo | Unitaria | ✅✅✅ | 0.0257 |
| [FU-12](FU-12.md) Giro entre esquinas con cruce de ±180° | Unitaria | ✅✅✅ | 0.0007 |
| [FU-120](FU-120.md) Error de área y perímetro: rectángulo (antes y después de suavizar) | Unitaria | ✅✅✅ | 0.0187 |
| [FU-120](FU-120.md) Qué comprar y gastos de contratista en el cerco | Unitaria | ✅✅✅ | 0.019 |
| [FU-121](FU-121.md) Error de área y perímetro: ambiente en L (cóncavo) | Unitaria | ✅✅✅ | 0.033 |
| [FU-121](FU-121.md) Gastos de contratista en acabados solo si se contrata | Unitaria | ✅✅✅ | 0.0093 |
| [FU-122](FU-122.md) Error de área y perímetro: ambiente en U (cóncavo) | Unitaria | ✅✅✅ | 0.048 |
| [FU-122](FU-122.md) Fila de dato con valor largo | Unitaria | ✅✅✅ | 0.0037 |
| [FU-123](FU-123.md) Error de área y perímetro: triángulo (convexo no ortogonal) | Unitaria | ✅✅✅ | 0.0167 |
| [FU-123](FU-123.md) Distancia entre vértices sin equivocarse | Unitaria | ✅✅✅ | 0.0063 |
| [FU-124](FU-124.md) Error de área y perímetro: trapecio (convexo) | Unitaria | ✅✅✅ | 0.018 |
| [FU-124](FU-124.md) Resumen y escala que se entienden de un vistazo | Unitaria | ✅✅✅ | 0.0057 |
| [FU-125](FU-125.md) Error de área y perímetro: hexágono regular (convexo) | Unitaria | ✅✅✅ | 0.023 |
| [FU-125](FU-125.md) Linderos y escala del plano de referencia en datos | Unitaria | ✅✅✅ | 0.0033 |
| [FU-126](FU-126.md) Error de área y perímetro: estrella de 5 puntas (cóncavo) | Unitaria | ✅✅✅ | 0.0667 |
| [FU-128](FU-128.md) La figura se dibuja centrada en el lienzo | Unitaria | ✅✅✅ | 0.0047 |
| [FU-129](FU-129.md) El DXF se abre o envía como DXF y no como imagen | Unitaria | ✅✅✅ | 9.0367 |
| [FU-13](FU-13.md) Detector de pasos del acelerómetro | Unitaria | ✅✅✅ | 0.002 |
| [FU-130](FU-130.md) El plano DXF queda anclado en el punto de partida del recorrido | Unitaria | ✅✅✅ | 0.002 |
| [FU-131](FU-131.md) Error del recorrido frente a las medidas oficiales del plano | Unitaria | ✅✅✅ | 0.0043 |
| [FU-132](FU-132.md) Busca qué esquina del plano es el punto de partida y en qué sentido se caminó | Unitaria | ✅✅✅ | 0.007 |
| [FU-133](FU-133.md) Plano y recorrido con distinto número de esquinas | Unitaria | ✅✅✅ | 0.0027 |
| [FU-134](FU-134.md) Cancelar la importación del plano DXF | Unitaria | ✅✅✅ | 0.0187 |
| [FU-135](FU-135.md) Guardar la comparación con el plano DXF y recuperarla al volver | Unitaria | ✅✅✅ | 0.0323 |
| [FU-136](FU-136.md) Aviso al salir solo cuando hay algo sin guardar | Unitaria | ✅✅✅ | 0.044 |
| [FU-137](FU-137.md) El plano interior se dibuja derecho y siempre igual | Unitaria | ✅✅✅ | 0.0007 |
| [FU-138](FU-138.md) El mismo ambiente no sale de cabeza según la esquina de partida | Unitaria | ✅✅✅ | 0.0023 |
| [FU-139](FU-139.md) «Por los ejes» va pegado a las paredes en interiores | Unitaria | ✅✅✅ | 0.01 |
| [FU-14](FU-14.md) GPS: Haversine, proyección y margen de error | Unitaria | ✅✅✅ | 0.002 |
| [FU-140](FU-140.md) Exportar el DXF sin suavizar y el comparativo | Unitaria | ✅✅✅ | 0.0223 |
| [FU-141](FU-141.md) Nombre del archivo DXF por etapa | Unitaria | ✅✅✅ | 0.0033 |
| [FU-15](FU-15.md) Área de un terreno con lecturas GPS | Unitaria | ✅✅✅ | 0.0017 |
| [FU-16](FU-16.md) Validación del formulario de login | Unitaria | ✅✅✅ | 0.0023 |
| [FU-17](FU-17.md) Error del servidor visible en el login | Unitaria | ✅✅✅ | 0.005 |
| [FU-18](FU-18.md) Recorrido completo en el ViewModel de medición | Unitaria | ✅✅✅ | 0.047 |
| [FU-19](FU-19.md) Recorrido demasiado corto | Unitaria | ✅✅✅ | 0.0017 |
| [FU-20](FU-20.md) GPS: calibración y área en el ViewModel | Unitaria | ✅✅✅ | 0.0113 |
| [FU-21](FU-21.md) Plano: medidas en papel y nombre del DXF | Unitaria | ✅✅✅ | 0.0053 |
| [FU-22](FU-22.md) Validadores de entrada (correo, contraseña, lecturas, modo) | Unitaria | ✅✅✅ | 0.0113 |
| [FU-23](FU-23.md) Filtro GPS según el transporte | Unitaria | ✅✅✅ | 0.006 |
| [FU-24](FU-24.md) Calibración del largo de paso | Unitaria | ✅✅✅ | 0.0737 |
| [FU-25](FU-25.md) Cierre del recorrido con tolerancia adaptativa | Unitaria | ✅✅✅ | 0.0203 |
| [FU-26](FU-26.md) Recorrido que empieza a mitad de una pared | Unitaria | ✅✅✅ | 0.0037 |
| [FU-27](FU-27.md) Saltos del seguimiento por velocidad imposible | Unitaria | ✅✅✅ | 0.0007 |
| [FU-28](FU-28.md) Deriva al recuperar el seguimiento no suma distancia | Unitaria | ✅✅✅ | 0.002 |
| [FU-29](FU-29.md) Calibración de ARCore antes de medir | Unitaria | ✅✅✅ | 0.0007 |
| [FU-30](FU-30.md) Avisos sin parpadeo | Unitaria | ✅✅✅ | 0.001 |
| [FU-31](FU-31.md) Quieto con balanceo no suma distancia | Unitaria | ✅✅✅ | 0.001 |
| [FU-32](FU-32.md) Altura del piso sin plano de ARCore | Unitaria | ✅✅✅ | 0.0033 |
| [FU-33](FU-33.md) Mira sobre el piso | Unitaria | ✅✅✅ | 0.0017 |
| [FU-34](FU-34.md) Mira: temblor quieto no suma, barrido deliberado sí | Unitaria | ✅✅✅ | 0.0013 |
| [FU-35](FU-35.md) Cortes breves del seguimiento no traban la calibración | Unitaria | ✅✅✅ | 0.0007 |
| [FU-36](FU-36.md) Piso estimado en superficies sin textura | Unitaria | ✅✅✅ | 0.0023 |
| [FU-37](FU-37.md) Tras un salto de la mira se sigue midiendo | Unitaria | ✅✅✅ | 0.0013 |
| [FU-38](FU-38.md) GPS: se recupera de un ancla falsa (rebote de señal) | Unitaria | ✅✅✅ | 0.0007 |
| [FU-39](FU-39.md) GPS: punto de partida desde la calibración | Unitaria | ✅✅✅ | 0.0007 |
| [FU-40](FU-40.md) GPS: quieto no avanza aunque la señal pasee | Unitaria | ✅✅✅ | 0.0003 |
| [FU-41](FU-41.md) GPS a pie: pasos + brújula corregidos con GPS | Unitaria | ✅✅✅ | 0.005 |
| [FU-42](FU-42.md) GPS a pie en el ViewModel: quieto no avanza, caminando dibuja cada paso | Unitaria | ✅✅✅ | 0.0103 |
| [FU-43](FU-43.md) Resumen de la calidad de señal GNSS | Unitaria | ✅✅✅ | 0.0033 |
| [FU-44](FU-44.md) Fijación de una esquina con descarte de saltos | Unitaria | ✅✅✅ | 0.0033 |
| [FU-45](FU-45.md) Incertidumbre del área de un cuadrado | Unitaria | ✅✅✅ | 0.0007 |
| [FU-46](FU-46.md) Polígono con esquinas fijadas y cierre | Unitaria | ✅✅✅ | 0.0043 |
| [FU-47](FU-47.md) Datos nuevos de la lectura GPS en el JSON del backend | Unitaria | ✅✅✅ | 0.0007 |
| [FU-48](FU-48.md) Terreno a pie con esquinas al toque y cierre en la partida | Unitaria | ✅✅✅ | 0.0947 |
| [FU-49](FU-49.md) Un toque doble en la misma esquina no la duplica | Unitaria | ✅✅✅ | 0.0197 |
| [FU-50](FU-50.md) Sin esquinas marcadas se usa el recorrido continuo | Unitaria | ✅✅✅ | 0.0737 |
| [FU-51](FU-51.md) Descargar el informe técnico desde el plano | Unitaria | ✅✅✅ | 0.0087 |
| [FU-52](FU-52.md) Tipo de archivo al guardar en Descargas | Unitaria | ✅✅✅ | 0.0017 |
| [FU-53](FU-53.md) Calcular el metrado del cerco desde la app | Unitaria | ✅✅✅ | 0.0117 |
| [FU-54](FU-54.md) Presupuesto del cerco con precios ingresados | Unitaria | ✅✅✅ | 0.0077 |
| [FU-55](FU-55.md) Datos inválidos del cerco | Unitaria | ✅✅✅ | 0.0047 |
| [FU-56](FU-56.md) Calcular el metrado de acabados desde la app | Unitaria | ✅✅✅ | 0.015 |
| [FU-57](FU-57.md) Vano inválido en acabados | Unitaria | ✅✅✅ | 0.005 |
| [FU-58](FU-58.md) Precio propio de un material | Unitaria | ✅✅✅ | 0.0097 |
| [FU-59](FU-59.md) Metrado del cerco desactualizado | Unitaria | ✅✅✅ | 0.01 |
| [FU-60](FU-60.md) Presupuesto de acabados desactualizado | Unitaria | ✅✅✅ | 0.03 |
| [FU-61](FU-61.md) Partidas sin precio con su nombre | Unitaria | ✅✅✅ | 0.0013 |
| [FU-62](FU-62.md) Unir ambientes del proyecto desde la app | Unitaria | ✅✅✅ | 0.009 |
| [FU-63](FU-63.md) Datos inválidos del plano de vivienda | Unitaria | ✅✅✅ | 0.007 |
| [FU-64](FU-64.md) Descargar el DXF de la vivienda | Unitaria | ✅✅✅ | 0.0093 |
| [FU-65](FU-65.md) Pasos solo en racha de caminata | Unitaria | ✅✅✅ | 0.0 |
| [FU-66](FU-66.md) Quieto a pie: ni pasos falsos ni paseo del GPS | Unitaria | ✅✅✅ | 0.008 |
| [FU-67](FU-67.md) Quieto con GPS solo: el Doppler frena el paseo | Unitaria | ✅✅✅ | 0.0043 |
| [FU-68](FU-68.md) Marcar puertas al medir y empezar un ambiente en una puerta | Unitaria | ✅✅✅ | 0.214 |
| [FU-69](FU-69.md) Unir automáticamente por las puertas | Unitaria | ✅✅✅ | 0.0243 |
| [FU-70](FU-70.md) La medición de precisión espera señal de exterior | Unitaria | ✅✅✅ | 0.0037 |
| [FU-71](FU-71.md) Recorrido demasiado pequeño para GPS | Unitaria | ✅✅✅ | 0.0047 |
| [FU-72](FU-72.md) Terreno GPS que se cruza consigo mismo | Unitaria | ✅✅✅ | 0.0073 |
| [FU-73](FU-73.md) La cola final no cruza el terreno | Unitaria | ✅✅✅ | 0.003 |
| [FU-74](FU-74.md) Cierre exacto en el punto de partida | Unitaria | ✅✅✅ | 0.0017 |
| [FU-75](FU-75.md) Poligonal ajustada a las esquinas y cerrada en la partida | Unitaria | ✅✅✅ | 0.003 |
| [FU-76](FU-76.md) No se fuerza el cierre si no se volvió a la partida | Unitaria | ✅✅✅ | 0.001 |
| [FU-77](FU-77.md) Rumbo promedio del paso (media circular) | Unitaria | ✅✅✅ | 0.0013 |
| [FU-79](FU-79.md) Esquinas al toque solo con GPS (bici, moto, carro) | Unitaria | ✅✅✅ | 0.0243 |
| [FU-80](FU-80.md) Contorno de la casa comparado con la suma de los ambientes | Unitaria | ✅✅✅ | 0.0067 |
| [FU-81](FU-81.md) El trazo no salta al empezar a corregir con GPS | Unitaria | ✅✅✅ | 0.0377 |
| [FU-82](FU-82.md) Brújula recién encendida al empezar | Unitaria | ✅✅✅ | 0.0357 |
| [FU-83](FU-83.md) Brújula encendida desde la medición de precisión | Unitaria | ✅✅✅ | 0.044 |
| [FU-84](FU-84.md) Una lectura GPS vieja al empezar no entra al recorrido | Unitaria | ✅✅✅ | 0.012 |
| [FU-85](FU-85.md) La partida queda fija mientras se recorre | Unitaria | ✅✅✅ | 0.0077 |
| [FU-86](FU-86.md) Brújula torcida al empezar: el terreno final sale bien | Unitaria | ✅✅✅ | 0.1243 |
| [FU-87](FU-87.md) Imán: un ambiente soltado cerca de otro se pega a su muro | Unitaria | ✅✅✅ | 0.003 |
| [FU-88](FU-88.md) Ambientes iniciales sin encimarse | Unitaria | ✅✅✅ | 0.004 |
| [FU-89](FU-89.md) Panel interactivo: arrastrar la cocina junto a la sala y armar la planta | Unitaria | ✅✅✅ | 0.012 |
| [FU-90](FU-90.md) Enderezar un ambiente medido en diagonal | Unitaria | ✅✅✅ | 0.001 |
| [FU-91](FU-91.md) Al separar dos ambientes se borra su unión | Unitaria | ✅✅✅ | 0.0057 |
| [FU-92](FU-92.md) La planta armada se ve como el panel | Unitaria | ✅✅✅ | 0.016 |
| [FU-93](FU-93.md) Imán con un ambiente medido en el otro sentido | Unitaria | ✅✅✅ | 0.0023 |
| [FU-94](FU-94.md) Acabados interiores sin materiales del cerco | Unitaria | ✅✅✅ | 0.005 |
| [FU-95](FU-95.md) La partida no se corre con el arranque del GPS | Unitaria | ✅✅✅ | 0.0113 |
| [FU-96](FU-96.md) Sin lecturas de Wi-Fi o red celular ni de calentamiento en la partida | Unitaria | ✅✅✅ | 0.0023 |
| [FU-97](FU-97.md) Un rebote en la medición de precisión no mueve la partida | Unitaria | ✅✅✅ | 0.001 |
| [FU-98](FU-98.md) El dibujo sigue la caminata aunque el GPS llegue atrasado | Unitaria | ✅✅✅ | 0.0207 |
| [FU-99](FU-99.md) Un puente angosto no se cruza al cerrar | Unitaria | ✅✅✅ | 0.0047 |
| [GpsCornerTapTest_decisionPura](GpsCornerTapTest_decisionPura.md) decisionPura | Unitaria | ✅✅✅ | 0.0003 |
| [SensorMetricsTest_el_colector_calcula_la_distancia_con_las_coordenadas_y_no_con_accuracy](SensorMetricsTest_el_colector_calcula_la_distancia_con_las_coordenadas_y_no_con_accuracy.md) el_colector_calcula_la_distancia_con_las_coordenadas_y_no_con_accuracy | Unitaria | ✅✅✅ | 0.0053 |
| [SensorMetricsTest_el_colector_clasifica_lecturas_invalidas_repetidas_y_obsoletas](SensorMetricsTest_el_colector_clasifica_lecturas_invalidas_repetidas_y_obsoletas.md) el_colector_clasifica_lecturas_invalidas_repetidas_y_obsoletas | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_colector_sin_lecturas_validas_no_tiene_rmse](SensorMetricsTest_el_colector_sin_lecturas_validas_no_tiene_rmse.md) el_colector_sin_lecturas_validas_no_tiene_rmse | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_csv_de_pasos_y_giro_tiene_una_fila_resumen_con_referencia_observado_error_y_unidad](SensorMetricsTest_el_csv_de_pasos_y_giro_tiene_una_fila_resumen_con_referencia_observado_error_y_unidad.md) el_csv_de_pasos_y_giro_tiene_una_fila_resumen_con_referencia_observado_error_y_unidad | Unitaria | ✅✅✅ | 0.0163 |
| [SensorMetricsTest_el_csv_no_redondea_los_numeros](SensorMetricsTest_el_csv_no_redondea_los_numeros.md) el_csv_no_redondea_los_numeros | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_csv_permite_recalcular_el_rmse_de_gps](SensorMetricsTest_el_csv_permite_recalcular_el_rmse_de_gps.md) el_csv_permite_recalcular_el_rmse_de_gps | Unitaria | ✅✅✅ | 0.004 |
| [SensorMetricsTest_el_giro_se_mide_en_crudo_sin_ajustar_a_90](SensorMetricsTest_el_giro_se_mide_en_crudo_sin_ajustar_a_90.md) el_giro_se_mide_en_crudo_sin_ajustar_a_90 | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_el_sentido_cambia_el_signo_de_la_referencia](SensorMetricsTest_el_sentido_cambia_el_signo_de_la_referencia.md) el_sentido_cambia_el_signo_de_la_referencia | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_error_de_pasos_es_absoluto_y_con_cero_detectados_es_100](SensorMetricsTest_error_de_pasos_es_absoluto_y_con_cero_detectados_es_100.md) error_de_pasos_es_absoluto_y_con_cero_detectados_es_100 | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_giro_a_la_derecha_que_cruza_180_no_da_salto](SensorMetricsTest_giro_a_la_derecha_que_cruza_180_no_da_salto.md) giro_a_la_derecha_que_cruza_180_no_da_salto | Unitaria | ✅✅✅ | 0.0027 |
| [SensorMetricsTest_giro_a_la_izquierda_que_cruza_180_conserva_el_sentido](SensorMetricsTest_giro_a_la_izquierda_que_cruza_180_conserva_el_sentido.md) giro_a_la_izquierda_que_cruza_180_conserva_el_sentido | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_giro_de_90_con_estimado_86_da_error_de_4_grados](SensorMetricsTest_giro_de_90_con_estimado_86_da_error_de_4_grados.md) giro_de_90_con_estimado_86_da_error_de_4_grados | Unitaria | ✅✅✅ | 0.0017 |
| [SensorMetricsTest_giro_estimado_de_86_se_mide_desde_la_marca_de_inicio](SensorMetricsTest_giro_estimado_de_86_se_mide_desde_la_marca_de_inicio.md) giro_estimado_de_86_se_mide_desde_la_marca_de_inicio | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_la_referencia_acepta_signos_menos_unicode_y_espacios](SensorMetricsTest_la_referencia_acepta_signos_menos_unicode_y_espacios.md) la_referencia_acepta_signos_menos_unicode_y_espacios | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_los_ensayos_se_guardan_y_se_leen_del_archivo_local](SensorMetricsTest_los_ensayos_se_guardan_y_se_leen_del_archivo_local.md) los_ensayos_se_guardan_y_se_leen_del_archivo_local | Unitaria | ✅✅✅ | 0.05 |
| [SensorMetricsTest_los_pasos_de_referencia_son_solo_enteros_positivos](SensorMetricsTest_los_pasos_de_referencia_son_solo_enteros_positivos.md) los_pasos_de_referencia_son_solo_enteros_positivos | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_referencia_100_con_96_detectados_da_4_por_ciento](SensorMetricsTest_referencia_100_con_96_detectados_da_4_por_ciento.md) referencia_100_con_96_detectados_da_4_por_ciento | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_referencia_de_pasos_cero_no_se_acepta](SensorMetricsTest_referencia_de_pasos_cero_no_se_acepta.md) referencia_de_pasos_cero_no_se_acepta | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_rmse_con_una_lectura_es_su_distancia](SensorMetricsTest_rmse_con_una_lectura_es_su_distancia.md) rmse_con_una_lectura_es_su_distancia | Unitaria | ✅✅✅ | 0.0023 |
| [SensorMetricsTest_rmse_de_3_y_4_metros_es_3_54](SensorMetricsTest_rmse_de_3_y_4_metros_es_3_54.md) rmse_de_3_y_4_metros_es_3_54 | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_rmse_sin_distancias_es_nulo](SensorMetricsTest_rmse_sin_distancias_es_nulo.md) rmse_sin_distancias_es_nulo | Unitaria | ✅✅✅ | 0.004 |
| [SensorMetricsTest_un_archivo_dañado_no_rompe_la_lectura](SensorMetricsTest_un_archivo_dañado_no_rompe_la_lectura.md) un_archivo_dañado_no_rompe_la_lectura | Unitaria | ✅✅✅ | 0.0173 |
| [SensorMetricsTest_validacion_de_la_referencia_gps](SensorMetricsTest_validacion_de_la_referencia_gps.md) validacion_de_la_referencia_gps | Unitaria | ✅✅✅ | 0.002 |
| [SensorMetricsTest_validacion_del_angulo_de_referencia](SensorMetricsTest_validacion_del_angulo_de_referencia.md) validacion_del_angulo_de_referencia | Unitaria | ✅✅✅ | 0.0023 |
| [SensorValidationViewModelTest_exportar_genera_el_csv_y_eliminar_quita_el_ensayo](SensorValidationViewModelTest_exportar_genera_el_csv_y_eliminar_quita_el_ensayo.md) exportar_genera_el_csv_y_eliminar_quita_el_ensayo | Unitaria | ✅✅✅ | 0.0073 |
| [SensorValidationViewModelTest_finalizar_con_cero_pasos_es_un_ensayo_valido_con_error_100](SensorValidationViewModelTest_finalizar_con_cero_pasos_es_un_ensayo_valido_con_error_100.md) finalizar_con_cero_pasos_es_un_ensayo_valido_con_error_100 | Unitaria | ✅✅✅ | 0.011 |
| [SensorValidationViewModelTest_giro_90_de_referencia_con_86_estimados_da_error_de_4](SensorValidationViewModelTest_giro_90_de_referencia_con_86_estimados_da_error_de_4.md) giro_90_de_referencia_con_86_estimados_da_error_de_4 | Unitaria | ✅✅✅ | 0.001 |
| [SensorValidationViewModelTest_giro_a_la_izquierda_usa_referencia_negativa](SensorValidationViewModelTest_giro_a_la_izquierda_usa_referencia_negativa.md) giro_a_la_izquierda_usa_referencia_negativa | Unitaria | ✅✅✅ | 0.0013 |
| [SensorValidationViewModelTest_giro_cancelado_no_guarda_y_sin_sensor_avisa](SensorValidationViewModelTest_giro_cancelado_no_guarda_y_sin_sensor_avisa.md) giro_cancelado_no_guarda_y_sin_sensor_avisa | Unitaria | ✅✅✅ | 0.0027 |
| [SensorValidationViewModelTest_giro_que_cruza_180_se_mide_con_el_sentido_correcto](SensorValidationViewModelTest_giro_que_cruza_180_se_mide_con_el_sentido_correcto.md) giro_que_cruza_180_se_mide_con_el_sentido_correcto | Unitaria | ✅✅✅ | 0.001 |
| [SensorValidationViewModelTest_giro_rechaza_angulos_de_referencia_invalidos](SensorValidationViewModelTest_giro_rechaza_angulos_de_referencia_invalidos.md) giro_rechaza_angulos_de_referencia_invalidos | Unitaria | ✅✅✅ | 0.0007 |
| [SensorValidationViewModelTest_giro_sin_lecturas_nuevas_entre_marcas_no_inventa_un_resultado](SensorValidationViewModelTest_giro_sin_lecturas_nuevas_entre_marcas_no_inventa_un_resultado.md) giro_sin_lecturas_nuevas_entre_marcas_no_inventa_un_resultado | Unitaria | ✅✅✅ | 0.0003 |
| [SensorValidationViewModelTest_gps_cancelado_no_guarda_y_detiene_la_captura](SensorValidationViewModelTest_gps_cancelado_no_guarda_y_detiene_la_captura.md) gps_cancelado_no_guarda_y_detiene_la_captura | Unitaria | ✅✅✅ | 0.0027 |
| [SensorValidationViewModelTest_gps_con_distancias_de_3_y_4_m_da_rmse_de_3_54_y_se_guarda](SensorValidationViewModelTest_gps_con_distancias_de_3_y_4_m_da_rmse_de_3_54_y_se_guarda.md) gps_con_distancias_de_3_y_4_m_da_rmse_de_3_54_y_se_guarda | Unitaria | ✅✅✅ | 0.0013 |
| [SensorValidationViewModelTest_gps_con_referencia_invalida_no_empieza](SensorValidationViewModelTest_gps_con_referencia_invalida_no_empieza.md) gps_con_referencia_invalida_no_empieza | Unitaria | ✅✅✅ | 0.0003 |
| [SensorValidationViewModelTest_gps_sin_lecturas_validas_muestra_sin_datos_y_no_guarda](SensorValidationViewModelTest_gps_sin_lecturas_validas_muestra_sin_datos_y_no_guarda.md) gps_sin_lecturas_validas_muestra_sin_datos_y_no_guarda | Unitaria | ✅✅✅ | 0.0007 |
| [SensorValidationViewModelTest_iniciar_reinicia_el_contador_del_ensayo](SensorValidationViewModelTest_iniciar_reinicia_el_contador_del_ensayo.md) iniciar_reinicia_el_contador_del_ensayo | Unitaria | ✅✅✅ | 0.001 |
| [SensorValidationViewModelTest_pasos_100_de_referencia_con_96_detectados_da_4_por_ciento](SensorValidationViewModelTest_pasos_100_de_referencia_con_96_detectados_da_4_por_ciento.md) pasos_100_de_referencia_con_96_detectados_da_4_por_ciento | Unitaria | ✅✅✅ | 0.0023 |
| [SensorValidationViewModelTest_pasos_cancelado_no_se_confunde_con_cero_pasos](SensorValidationViewModelTest_pasos_cancelado_no_se_confunde_con_cero_pasos.md) pasos_cancelado_no_se_confunde_con_cero_pasos | Unitaria | ✅✅✅ | 0.0003 |
| [SensorValidationViewModelTest_pasos_rechaza_referencias_que_no_son_enteros_positivos](SensorValidationViewModelTest_pasos_rechaza_referencias_que_no_son_enteros_positivos.md) pasos_rechaza_referencias_que_no_son_enteros_positivos | Unitaria | ✅✅✅ | 0.0003 |
| [SensorValidationViewModelTest_pasos_sin_acelerometro_avisa](SensorValidationViewModelTest_pasos_sin_acelerometro_avisa.md) pasos_sin_acelerometro_avisa | Unitaria | ✅✅✅ | 0.0007 |
| [SensorValidationViewModelTest_permiso_de_ubicacion_denegado_muestra_el_aviso](SensorValidationViewModelTest_permiso_de_ubicacion_denegado_muestra_el_aviso.md) permiso_de_ubicacion_denegado_muestra_el_aviso | Unitaria | ✅✅✅ | 0.0007 |
| [GpsIdaVueltaTest_finalLimpioEnIdaYVuelta](GpsIdaVueltaTest_finalLimpioEnIdaYVuelta.md) finalLimpioEnIdaYVuelta | Unitaria | ⏭⏭⏭ | 0.0 |
| [GpsRegresionTest_laGuardiaDistingueMejoraDeEmpeoro](GpsRegresionTest_laGuardiaDistingueMejoraDeEmpeoro.md) laGuardiaDistingueMejoraDeEmpeoro | Unitaria | ✅✅✅ | 0.0003 |
| [DesignScreenshotsTest_p01_login](DesignScreenshotsTest_p01_login.md) p01_login | Sin clasificar | ✅✅✅ | 0.6543 |
| [DesignScreenshotsTest_p02_registro](DesignScreenshotsTest_p02_registro.md) p02_registro | Sin clasificar | ✅✅✅ | 0.5787 |
| [DesignScreenshotsTest_p03_proyectos](DesignScreenshotsTest_p03_proyectos.md) p03_proyectos | Sin clasificar | ✅✅✅ | 0.6373 |
| [DesignScreenshotsTest_p03b_proyectos_vacio](DesignScreenshotsTest_p03b_proyectos_vacio.md) p03b_proyectos_vacio | Sin clasificar | ✅✅✅ | 0.7473 |
| [DesignScreenshotsTest_p04_detalle_proyecto](DesignScreenshotsTest_p04_detalle_proyecto.md) p04_detalle_proyecto | Sin clasificar | ✅✅✅ | 0.7287 |
| [DesignScreenshotsTest_p05_midiendo](DesignScreenshotsTest_p05_midiendo.md) p05_midiendo | Sin clasificar | ✅✅✅ | 0.5177 |
| [DesignScreenshotsTest_p06_plano_suavizado](DesignScreenshotsTest_p06_plano_suavizado.md) p06_plano_suavizado | Sin clasificar | ✅✅✅ | 0.854 |
| [DesignScreenshotsTest_p07_gps](DesignScreenshotsTest_p07_gps.md) p07_gps | Sin clasificar | ✅✅✅ | 0.681 |
| [DesignScreenshotsTest_p08_plano_y_ml](DesignScreenshotsTest_p08_plano_y_ml.md) p08_plano_y_ml | Sin clasificar | ✅✅✅ | 1.3283 |
| [DesignScreenshotsTest_p09_validacion](DesignScreenshotsTest_p09_validacion.md) p09_validacion | Sin clasificar | ✅✅✅ | 1.1867 |
| [DesignScreenshotsTest_p10_ajustes](DesignScreenshotsTest_p10_ajustes.md) p10_ajustes | Sin clasificar | ✅✅✅ | 0.805 |
| [DesignScreenshotsTest_p11_dashboard](DesignScreenshotsTest_p11_dashboard.md) p11_dashboard | Sin clasificar | ✅✅✅ | 1.27 |
| [DesignScreenshotsTest_p12_calibracion](DesignScreenshotsTest_p12_calibracion.md) p12_calibracion | Sin clasificar | ✅✅✅ | 0.983 |
| [DesignScreenshotsTest_p13_gps_transporte](DesignScreenshotsTest_p13_gps_transporte.md) p13_gps_transporte | Sin clasificar | ✅✅✅ | 0.792 |
| [DesignScreenshotsTest_p14_referencia_gps](DesignScreenshotsTest_p14_referencia_gps.md) p14_referencia_gps | Sin clasificar | ✅✅✅ | 0.9397 |
| [DesignScreenshotsTest_p15_renombrar](DesignScreenshotsTest_p15_renombrar.md) p15_renombrar | Sin clasificar | ✅✅✅ | 1.0247 |
| [DesignScreenshotsTest_p16_plano_referencia](DesignScreenshotsTest_p16_plano_referencia.md) p16_plano_referencia | Sin clasificar | ✅✅✅ | 12.3537 |
