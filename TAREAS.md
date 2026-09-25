# AtalayaFin — trabajo pendiente

Objetivo final: que la app funcione en **móviles reales**, con el backend
expuesto mediante **Cloudflare Tunnel** (gratuito, con HTTPS).

Las fases 1 a 4 son secuenciales. La 5 y la 6 pueden intercalarse.

---

## Fase 1 — Backend en local con Docker

- [ ] Crear `docker-compose.yml`: PHP + Apache, y MySQL en el puerto **3308**.
- [ ] Renombrar la base de datos `datamarkets` → `atalayafin`.
      Hay que cambiar **a la vez** los ficheros de `database/` y
      `backend/config/database.php` (línea 16, `const DB_NAME`).
      También aparece en el correo del usuario demo: `demo@datamarkets.app`.
- [ ] Externalizar las credenciales a un `config.php` ignorado por Git,
      con plantilla `config.example.php`.
- [ ] Importar el esquema y verificar con `backend/public/test-connection.php`.

## Fase 2 — Sacar la URL del código

- [ ] Definir `BASE_URL` con `buildConfigField` en `app/build.gradle.kts`,
      distinta para `debug` (emulador) y `release` (túnel/servidor).
- [ ] Sustituir la constante de `ApiClient.java` (línea 17) por
      `BuildConfig.BASE_URL`.
- [ ] Revisar la configuración de seguridad de red: permitir HTTP en claro
      solo en `debug`. Android bloquea el tráfico sin cifrar desde la API 28.

## Fase 3 — Verificar en el emulador

- [ ] Crear un dispositivo virtual (no hay ninguno). Imagen **x86_64**,
      sin Google Play salvo necesidad (~1,5 GB y 2-4 GB de RAM).
- [ ] Probar el flujo completo: registro, login, mercados, noticias, seguimiento.

## Fase 4 — Cloudflare Tunnel y móvil real

- [ ] Instalar `cloudflared`.
- [ ] Levantar un túnel rápido (TryCloudflare) apuntando al backend.
      No requiere dominio ni cuenta; da una URL con HTTPS.
- [ ] Poner esa URL en la `BASE_URL` de `release`.
- [ ] Generar un APK firmado e instalarlo en el móvil.
- [ ] Alternativa por USB sin exponer nada: `adb reverse tcp:PUERTO tcp:PUERTO`.

## Fase 5 — Seguridad

- [ ] **URGENTE: regenerar la `GNEWS_KEY`.** Estuvo en el código hasta el commit
      `400ec41` y sigue en el historial de Git.
- [ ] Comprobar si el repositorio `AtalayaFin` es público o privado.
- [ ] Mover las llamadas a GNews, Alpha Vantage y CoinGecko **al backend PHP**.
      Un APK se descompila en minutos: las claves que viajan dentro quedan
      expuestas. Además permitiría cachear respuestas y no agotar los límites
      de los planes gratuitos.

## Fase 6 — Documentación

- [ ] `README.md`: nombre nuevo, cómo levantar el backend, cómo compilar.
- [ ] `backend/API.md`: quitar referencias a XAMPP y a `DataMarkets`,
      actualizar las rutas de ejemplo.

---

## Notas de la sesión anterior

- El refactor de `com.datamarkets.app` → `com.atalayafin.app` está completo
  (paquete, namespace, applicationId, temas de Material3, preferencias,
  nombre visible y `rootProject.name`).
- El repositorio en GitHub ya se llama `AtalayaFin`, igual que la carpeta local.
- El proyecto original `DataMarkets` **no se toca**: es un repositorio aparte
  en el que han colaborado otras personas.
