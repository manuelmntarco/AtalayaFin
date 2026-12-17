# AtalayaFin

Aplicación Android para consultar mercados financieros, leer noticias económicas y seguir
tus activos favoritos. Tiene un backend propio en PHP y MySQL que se levanta con Docker.

| Inicio de sesión | Mercados | Detalle |
|:---:|:---:|:---:|
| <img src="docs/capturas/login_claro.png" width="230" alt="Inicio de sesión"> | <img src="docs/capturas/mercados_claro.png" width="230" alt="Lista de mercados"> | <img src="docs/capturas/detalle_claro.png" width="230" alt="Detalle de Bitcoin con su gráfico semanal"> |
| **Mercados (oscuro)** | **Detalle (oscuro)** | **Seguimiento (oscuro)** |
| <img src="docs/capturas/mercados_oscuro.png" width="230" alt="Mercados en modo oscuro"> | <img src="docs/capturas/detalle_oscuro.png" width="230" alt="Detalle en modo oscuro"> | <img src="docs/capturas/seguimiento_oscuro.png" width="230" alt="Activos favoritos en modo oscuro"> |

## Qué hace

- **Mercados:** las 50 criptomonedas con mayor capitalización, con filtros de ganadoras y perdedoras.
- **Detalle:** precio, máximo y mínimo del día y evolución de la última semana.
- **Noticias:** titulares de bolsa, criptomonedas, materias primas y economía.
- **Seguimiento:** lista de favoritos de cada usuario, guardada en el backend.
- **Cuentas:** registro, inicio y cierre de sesión.
- **Modo claro y oscuro**, según el ajuste del móvil.

## Tecnologías

| Parte | Tecnología |
|---|---|
| App | Java, Material 3, ViewModel y LiveData, Navigation, Retrofit, Glide, MPAndroidChart |
| Backend | PHP 8.3 con Apache, PDO, MySQL 8.4 |
| Infraestructura | Docker Compose, Cloudflare Tunnel |
| Datos externos | [CoinGecko](https://www.coingecko.com/es/api) (criptomonedas), [Frankfurter](https://frankfurter.dev) (divisas del Banco Central Europeo), [GNews](https://gnews.io) (noticias) |

## Cómo está organizado

```
 App Android ──▶ Backend PHP ──▶ MySQL      cuentas, sesiones y favoritos
      │
      └────────▶ CoinGecko · Frankfurter · GNews      precios y noticias
```

- `app/`: aplicación Android, con el patrón MVVM (pantalla → ViewModel → repositorio → red).
- `backend/`: API REST. Los endpoints están descritos en [`backend/API.md`](backend/API.md).
- `database/`: esquema de MySQL con datos de ejemplo.

## Puesta en marcha

Necesitas Docker, JDK 17 y Android Studio con el SDK 34.

**1. Backend**

```bash
cp .env.example .env          # y cambia las dos contraseñas
docker compose up -d --build
docker compose exec web php scripts/test-connection.php
```

El último comando debe responder `Conexión PDO: OK`. El esquema se importa solo en el primer
arranque. La API queda en `http://127.0.0.1:8080` y solo es accesible desde tu equipo.

**2. Aplicación**

```bash
cp gradle.properties.example gradle.properties
./gradlew installDebug        # con un emulador en marcha
```

Para ver noticias, pon en `gradle.properties` una clave gratuita de GNews (`GNEWS_KEY`). El
resto funciona sin ella. Si compilas desde la terminal sin haber abierto el proyecto en Android
Studio, define antes `ANDROID_HOME` con la ruta del SDK.

Puedes entrar con el usuario de ejemplo `demo@atalayafin.app` / `Test1234!` o crear una cuenta.

**En un móvil real por USB:**

```bash
adb reverse tcp:8080 tcp:8080
./gradlew installDebug -PBACKEND_URL_DEBUG=http://127.0.0.1:8080/
```

**Por internet:** `cloudflared tunnel --url http://127.0.0.1:8080` da una dirección HTTPS
temporal. Se indica en `BACKEND_URL_RELEASE` y se compila la versión `release`;
`gradle.properties.example` explica cómo firmarla.

## Decisiones de seguridad

- Contraseñas de usuario guardadas con bcrypt y sesiones con token aleatorio que caduca a los 30 días.
- Las credenciales no están en el código: viven en `.env` y `gradle.properties`, que Git ignora.
- Apache solo publica `backend/public/`; la configuración y los scripts quedan fuera de la web.
- La API usa un usuario de MySQL limitado a su base de datos, no `root`.
- La versión `release` solo admite HTTPS y no registra el tráfico de red.
- La contraseña de firma del APK se lee de una variable de entorno y no se escribe en disco.

## Limitaciones y mejoras previstas

- **Acciones y ETF** muestran precios de ejemplo, rotulados como tales, porque no encontré una
  fuente gratuita sin registro. Criptomonedas y divisas usan cotizaciones reales.
- **La clave de GNews viaja dentro del APK**, de donde se podría extraer. La mejora prevista es
  que el backend haga esas llamadas y guarde las respuestas en caché.
- **No hay tests automáticos.** La app se ha probado a mano en un emulador y en un móvil real.

## Origen del proyecto

AtalayaFin nació como **DataMarkets**, un proyecto en grupo del ciclo de Desarrollo de
Aplicaciones Multiplataforma (DAM). Las pantallas, la API y el esquema de datos originales son
trabajo de todo el equipo, y su autoría se conserva en el historial de Git.

Después lo continué por mi cuenta: entorno con Docker, credenciales fuera del código,
configuración separada para `debug` y `release`, publicación mediante túnel, firma del APK,
rediseño con Material 3 y modo oscuro, y cotizaciones reales en el seguimiento y en los gráficos.

**Manuel Montalbán**
