# Pruebas en el celular (reemplazan a `locust/` del backend)

Corren en un celular real; el backend se simula dentro del dispositivo (`FakeBackend`) o se usa el servidor local desechable
(`docker-compose.pruebas.yml`), nunca producción. Solo hay estos tipos:

- **Humo (FH):** `app/src/androidTest/.../smoke`: la app abre y muestra el inicio de sesión.
- **Caja negra (FC):** `.../blackbox`: clases de equivalencia y valores límite de la interfaz.
- **Funcional (FF):** `.../functional`: flujos completos con la pantalla real.
- **Integración (FI-08, FI-09):** `.../data`: Room.

Ejecución con N corridas, log por prueba y capturas reales: `python scripts/pruebas_celular.py -n 5` (celular con depuración
USB, `adb devices`). No se usa `connectedAndroidTest` porque desinstala la app y borra las capturas.
