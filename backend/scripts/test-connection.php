<?php

declare(strict_types=1);

/**
 * Prueba de conexión PDO a la base atalayafin.
 * Uso: docker compose exec web php scripts/test-connection.php
 *
 * Está fuera de public/ a propósito: muestra datos internos (versión de MySQL, número de
 * usuarios, errores de conexión) que no deben verse desde la web.
 */

require_once dirname(__DIR__) . '/config/database.php';

try {
    $pdo = get_pdo();
    echo 'Conexión PDO: OK', PHP_EOL;
    echo 'MySQL: ', $pdo->query('SELECT VERSION()')->fetchColumn(), PHP_EOL;
    echo 'Filas en usuarios: ', $pdo->query('SELECT COUNT(*) FROM usuarios')->fetchColumn(), PHP_EOL;
    echo 'Base de datos "', DB_NAME, '" accesible.', PHP_EOL;
} catch (PDOException $e) {
    fwrite(STDERR, 'Error PDO: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}
