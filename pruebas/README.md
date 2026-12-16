# Pruebas contra el sistema real (Postman/Newman y celular)

Solo hay 7 tipos de prueba: humo, unitaria, caja blanca, caja negra, integración, funcional y carga (ver `tests/README.md`). Aquí: integración (PI), caja negra (PC) y funcional (PE) de Postman, y las del celular.

Las pruebas de código están en `tests/` (ver `tests/README.md`). Esta carpeta tiene las que se corren **contra la
API levantada** o en el celular; el servidor es local y desechable (`docker-compose.pruebas.yml`: la imagen del
backend + PostgreSQL 16), nunca Cloud Run ni la base de producción.

```
pruebas/
├── postman/
│   ├── MetriK.postman_collection.json   ← importar en Postman (Import → archivo)
│   ├── local.postman_environment.json   ← entorno: base_url = http://localhost:8000/api/v1
│   ├── generar_coleccion.py             ← genera los dos JSON de arriba (fuente de verdad; copia de la del backend)
│   └── package.json                     ← Newman y newman-reporter-htmlextra con versión fija
├── celular/
│   └── README.md                        ← pruebas en el celular (humo, caja negra, funcionales), en lugar de locust/
└── resultados/                          ← resultados.json + visor.html de las corridas que se entregan
```

| Carpeta Postman | Tipo | Casos |
| --- | --- | --- |
| 00 Preparación | datos (usuario, sesión, proyecto, recorridos) | 5 pedidos |
| 01 Integración | cada endpoint que usa la app, contra API + PostgreSQL | PI-01 a PI-21 |
| 02 Caja negra | clases de equivalencia y valores límite | PC-01 a PC-39 |
| 03 Funcional | flujo completo de un usuario nuevo | PE-01 a PE-12 |

La colección es la misma del backend (es la API que consume la app); si cambia allá, copiarla de nuevo.

## Ejecución por script (evidencias)

Desde `frontend/`, en Git Bash o Linux (el repo `backend` debe estar al lado):

```bash
scripts/correr_pruebas.sh -n 5 -g todas     # pruebas JVM de la app, N corridas → resultados.json, resumen.md/csv, visor.html
scripts/correr_postman.sh -n 5              # Newman contra el servidor local (Docker abierto y Node instalado)
python scripts/generar_evidencias_android.py  # pruebas en el celular, con capturas (ver pruebas/celular/README.md)
```

Los reportes ORIGINALES (JUnit XML, `corrida.json`, consola completa, fallas incluidas) quedan fuera del repo en
`../evidencias/`. Abrir `visor.html` (doble clic) para ver las pruebas ejecutadas; `resultados.json` es lo que se
adjunta al informe. Todo número sale de esos archivos, no se copia a mano.
