# AtalayaFin — plan de trabajo

Objetivo, ya conseguido: que la app funcione en **móviles reales**, con el backend
expuesto mediante **Cloudflare Tunnel** (gratuito, con HTTPS).

---

## Fase 1 — Backend en local con Docker

- [x] Crear `docker-compose.yml`: PHP + Apache (8080), y MySQL en el puerto **3308**.
- [x] Renombrar la base de datos `datamarkets` → `atalayafin` (también el
      usuario demo, ahora `demo@atalayafin.app`).
- [x] Externalizar las credenciales: viven solo en `.env` (plantilla `.env.example`);
      Compose las pasa a PHP como variables de entorno. Se descartó `config.php`
      para no duplicar la contraseña.
- [x] Importar el esquema y verificar la conexión con `test-connection.php`.

## Fase 2 — Sacar la URL del código

- [x] Definir `BASE_URL` con `buildConfigField` en `app/build.gradle.kts`,
      distinta para `debug` (`http://10.0.2.2:8080/`) y `release`. Ambas se
      pueden fijar en `gradle.properties` (`BACKEND_URL_DEBUG` / `BACKEND_URL_RELEASE`).
- [x] Sustituir la constante de `ApiClient.java` por `BuildConfig.BASE_URL`.
- [x] Permitir HTTP en claro solo en `debug` (placeholder del manifest).
- [x] Log de red completo (`BODY`) solo en `debug`: en `release` no se
      registran contraseñas ni tokens.
- [x] Completar `gradle.properties.example` (faltaban los ajustes de Android).

## Fase 3 — Verificar en el emulador

- [x] Crear un dispositivo virtual: `Pixel_6_GPlay`, API 34, imagen
      **Google APIs** x86_64, 2 GB de RAM.
      La imagen básica (AOSP) no sirve: el emulador se cierra (segfault en
      `RenderThread`) al abrir el navegador. Arrancarlo desde el Device Manager.
- [x] Probar el flujo completo contra el backend de Docker: registro, login,
      cierre de sesión, mercados, noticias y seguimiento (ver, añadir, quitar).
- Observación: la app no tiene pantalla de configuración; el endpoint
  `api/configuracion.php` existe en el backend pero no se usa.

## Fase 4 — Cloudflare Tunnel y móvil real

- [x] Instalar `cloudflared` (repositorio oficial de Cloudflare).
- [x] Levantar un túnel rápido: `cloudflared tunnel --url http://127.0.0.1:8080`.
      La URL cambia en cada arranque.
- [x] Poner esa URL en `BACKEND_URL_RELEASE` (`gradle.properties`).
- [x] Firmar el release: keystore fuera del repo, ruta en `RELEASE_STORE_FILE` y
      contraseña solo en la variable de entorno `ATALAYAFIN_KEYSTORE_PASSWORD`.
- [x] Instalar el APK firmado en un móvil real (OnePlus, Android 16) y probarlo
      con datos móviles a través del túnel.
- [x] Alternativa por USB: `adb reverse tcp:8080 tcp:8080` y compilar debug con
      `-PBACKEND_URL_DEBUG=http://127.0.0.1:8080/`.

## Fase 5 — Seguridad

- [x] Sacar la clave de GNews del código y sustituirla por una nueva.
- [ ] *(Aplazada)* Mover las llamadas a GNews y CoinGecko **al backend PHP**.
      Un APK se descompila en minutos: las claves que viajan dentro quedan
      expuestas. Además permitiría cachear respuestas y no agotar los límites
      de los planes gratuitos.
- [x] Alargar `MYSQL_PASSWORD` a 48 caracteres (con `ALTER USER`, conservando datos).
- [x] Sacar `test-connection.php` de la web: ahora es un script de terminal en
      `backend/scripts/`.

## Fase 6 — Documentación

- [x] `README.md` con capturas, puesta en marcha y origen del proyecto.
- [x] `backend/API.md` actualizado al entorno de Docker.
- [ ] Publicar el repositorio. Sin fichero `LICENSE`: una licencia abierta
      requeriría el acuerdo de todos los autores.

## Fase 7 — Rediseño y datos reales

- [x] Material 3 en todas las pantallas, con modo oscuro.
- [x] Cotizaciones e historial reales de criptomonedas y divisas.
- [x] Volver al login cuando la sesión caduca.
- [ ] *(Idea)* Fuente de precios real para acciones y ETF.
