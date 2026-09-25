# AtalayaFin — contexto para Claude Code

App Android (Java) de consulta de datos financieros, con backend PHP + MySQL.
Renombrada desde "DataMarkets" en septiembre de 2026.

## Cómo trabajar conmigo

- Explicaciones paso a paso, en español claro, **explicando el porqué**.
- Un paso cada vez: das los comandos, los ejecuto y te pego la salida.
- Comandos **de uno en uno**. Los heredoc y los bucles `for` sí van enteros; avísame.
- Nunca me pidas mostrar claves ni contraseñas. Para verificarlas, usa longitud
  o últimos caracteres.
- Usa `git --no-pager` cuando la salida pueda ser larga.

## Entorno

- Ubuntu 26.04 en Lenovo Legion Slim 5 · **16 GB RAM** (ojo con Android Studio
  y Docker a la vez).
- **JDK: usar siempre el 17** → `sdk use java 17.0.20-tem`.
  Gradle 8.2 no admite JDK superior al 19. El JDK por defecto del sistema es el 21.
- En Android Studio, apuntar el SDK a la ruta concreta
  `/home/manuel/.sdkman/candidates/java/17.0.20-tem`, **nunca a `current`**.
- Docker: MySQL nativo ocupa el 3306; la web de la boda usa el 3307.
  **Este proyecto debe usar el 3308 o superior.**
- Publicar siempre los puertos como `"127.0.0.1:PUERTO:PUERTO"` en el compose.
  El ajuste global de `/etc/docker/daemon.json` no está surtiendo efecto.
- Conectar a MySQL en contenedor con `127.0.0.1`, **nunca `localhost`**.
- Para ver acentos en el cliente de MySQL: `--default-character-set=utf8mb4`.

## Estructura

- `app/` — aplicación Android, paquete `com.atalayafin.app`
- `backend/` — API REST en PHP
- `database/` — esquema SQL

## Convenciones

- Ramas `feature/...` y pull requests en GitHub. Merge con `--no-ff`.
- Las credenciales van en ficheros ignorados por Git, con plantilla `.example`
  versionada (patrón ya aplicado en el proyecto web-boda-definitiva).
- `gradle.properties` y `local.properties` están en `.gitignore` y contienen
  claves de API. No versionarlos nunca.

## Estado actual

Compila correctamente con `./gradlew assembleDebug`.
Funciona solo en emulador: `ApiClient.java` apunta a `http://10.0.2.2/...`.

Las tareas pendientes están en `TAREAS.md`.
