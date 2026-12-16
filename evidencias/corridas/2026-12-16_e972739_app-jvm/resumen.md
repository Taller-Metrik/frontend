# Resumen de 3 corridas: MetriK (app Android)

- Commit: `e972739-con-cambios` (rama `docs/evidencias-pruebas`) · generado 2026-12-16T00:06:03
- Comando: `./gradlew :app:testDebugUnitTest --rerun --console=plain (grupo: todas)`
- Pruebas distintas: 186
- Corridas sin fallas: 0 de 3
- Tiempo total por corrida: 47.512 ± 10.385 s (media ± DE)

| Corrida | Total | Aprobadas | Fallidas | Omitidas | Tiempo (s) |
|---|---|---|---|---|---|
| 1 | 186 | 184 | 1 | 1 | 38.719 |
| 2 | 186 | 184 | 1 | 1 | 44.848 |
| 3 | 186 | 184 | 1 | 1 | 58.969 |

## Por tipo de prueba

| Tipo | Pruebas | Con fallas | Inestables |
|---|---|---|---|
| Humo | 3 | 0 | 0 |
| Unitaria | 140 | 0 | 0 |
| Caja blanca | 6 | 0 | 0 |
| Integración | 16 | 1 | 0 |
| Funcional | 3 | 0 | 0 |
| Carga | 2 | 0 | 0 |
| Sin clasificar | 16 | 0 | 0 |

## Pruebas con fallas (1)

- `com.metrik.app.data.ApiAreasIntegrationTest::userMessageEsRepetible`

## Pruebas inestables: distinto resultado entre corridas (0)

Ninguna.
