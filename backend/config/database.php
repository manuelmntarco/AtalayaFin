<?php

// Lee los datos de acceso -host, usuario, base...- de variables de entorno y ofrece
// la funcion get_pdo que devuelve la conexion reutilizable

declare(strict_types=1);

/**
 * Conexión PDO a MySQL — AtalayaFin.
 * Las credenciales llegan como variables de entorno desde docker-compose.yml,
 * que a su vez las toma del fichero .env (ver .env.example).
 */


const DB_ENV_VARS = ['DB_HOST', 'DB_PORT', 'DB_NAME', 'DB_USER', 'DB_PASS'];

// Cada constante toma el valor de la variable de entorno del mismo nombre
// ('' si no existe; get_pdo() lo comprueba antes de conectar)
foreach (DB_ENV_VARS as $nombre) {
    define($nombre, (string) getenv($nombre));
}
unset($nombre); // no dejar la variable suelta en los scripts que incluyen este fichero
const DB_CHARSET = 'utf8mb4';

/**
 * Instancia PDO reutilizable (singleton).
 *
 * @throws PDOException si falla la conexión
 */
function get_pdo(): PDO  // Devolverá siempre un objeto de tipo PDO
{
    static $pdo = null; // Al ser static, esta variable se crea una vez y se recuerda siempre

    // Comprueba que $pdo ya era una conexion activa. Se evita crear una nueva conexion cada vez:
    if ($pdo instanceof PDO) {
        return $pdo;
    }

    // Sin credenciales no hay conexion posible. Se lanza PDOException para que los
    // endpoints lo traten como cualquier otro error de base de datos (JSON 500)
    foreach (DB_ENV_VARS as $nombre) {
        if (constant($nombre) === '') {
            $mensaje = "Falta la variable de entorno $nombre (revisa .env y docker-compose.yml)";
            error_log($mensaje); // visible con: docker compose logs web
            throw new PDOException($mensaje);
        }
    }

    $dsn = sprintf( // Construye el DNS que es la direccion de la bbdd
        'mysql:host=%s;port=%d;dbname=%s;charset=%s',
        DB_HOST,
        DB_PORT,
        DB_NAME,
        DB_CHARSET
    );

    $options = [ // Opciones de configuracion
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ];

    $pdo = new PDO($dsn, DB_USER, DB_PASS, $options); // Se crea la conexion real con la BBDD

    return $pdo; // Devuelve la conexion creada, que es static y quedará guardada
 }
