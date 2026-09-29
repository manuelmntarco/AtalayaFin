# AtalayaFin — trabajo pendiente

Objetivo final: que la app funcione en **móviles reales**, con el backend
expuesto mediante **Cloudflare Tunnel** (gratuito, con HTTPS).

Las fases 1 a 4 son secuenciales. La 5 y la 6 pueden intercalarse.

---

## Fase 1 — Backend en local con Docker

- [x] Crear `docker-compose.yml`: PHP + Apache (8080), y MySQL en el puerto **3308**.
- [x] Renombrar la base de datos `datamarkets` → `atalayafin` (también el
      usuario demo, ahora `demo@atalayafin.app`).
- [x] Externalizar las credenciales: viven solo en `.env` (plantilla `.env.example`);
      Compose las pasa a PHP como variables de entorno. Se descartó `config.php`
      para no duplicar la contraseña.
- [x] Importar el esquema y verificar con `backend/public/test-connection.php`.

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

- [ ] Crear un dispositivo virtual (no hay ninguno). Imagen **x86_64**,
      sin Google Play salvo necesidad (~1,5 GB y 2-4 GB de RAM).
- [ ] Probar el flujo completo: registro, login, mercados, noticias, seguimiento.

## Fase 4 — Cloudflare Tunnel y móvil real

- [ ] Instalar `cloudflared`.
- [ ] Levantar un túnel rápido (TryCloudflare) apuntando al backend.
      No requiere dominio ni cuenta; da una URL con HTTPS.
- [ ] Poner esa URL en `BACKEND_URL_RELEASE` (`gradle.properties`).
- [ ] Generar un APK firmado e instalarlo en el móvil.
- [ ] Alternativa por USB sin exponer nada: `adb reverse tcp:PUERTO tcp:PUERTO`.

## Fase 5 — Seguridad

- [x] Sustituir la `GNEWS_KEY` expuesta (commit `e582600`, en el historial de Git)
      por una nueva de una cuenta propia.
- [ ] Pedir al compañero dueño de la cuenta de GNews antigua que **anule
      esa clave**: sigue siendo válida y solo él puede revocarla.
- [x] Comprobar si el repositorio `AtalayaFin` es público o privado: **privado**.
- [ ] Mover las llamadas a GNews y CoinGecko **al backend PHP**.
      Un APK se descompila en minutos: las claves que viajan dentro quedan
      expuestas. Además permitiría cachear respuestas y no agotar los límites
      de los planes gratuitos.
- [ ] Alargar `MYSQL_PASSWORD` (8 caracteres) antes de exponer nada en la Fase 4.
      Requiere recrear el volumen de MySQL: `docker compose down -v`.

## Fase 6 — Documentación

- [ ] `README.md`: nombre nuevo, cómo levantar el backend, cómo compilar.
      El título ya está cambiado. Añadir capturas y el origen del proyecto
      (proyecto de grupo de DAM, evolucionado después en solitario).
- [ ] `backend/API.md`: quitar referencias a XAMPP y a `DataMarkets`,
      actualizar las rutas de ejemplo.
- [ ] Publicar el repositorio como portfolio. Requisitos previos:
      - Clave antigua de GNews anulada (es el único secreto del historial).
      - Permiso de los demás autores del proyecto DAM.
      - README completo y, a ser posible, la Fase 3 hecha.
      Sin fichero `LICENSE`: una licencia abierta requeriría el acuerdo de todos.

---

## Notas de la sesión anterior

- El refactor de `com.datamarkets.app` → `com.atalayafin.app` está completo
  (paquete, namespace, applicationId, temas de Material3, preferencias,
  nombre visible y `rootProject.name`).
- El repositorio en GitHub ya se llama `AtalayaFin`, igual que la carpeta local.
- El proyecto original `DataMarkets` **no se toca**: es un repositorio aparte
  en el que han colaborado otras personas.
