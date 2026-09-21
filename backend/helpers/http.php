<?php

declare(strict_types=1);

// Utilidades para responder. json_response envía una respuesta JSON con su código HTTP y termina.
// read_json_body lee el JSON que llega en una peticion.

/**
 * Respuestas JSON y lectura del cuerpo para la API REST.
 */

// Para enviar una respuesta JSON al cliente de forma limpia y estandarizada:
function json_response(int $statusCode, array $payload): never
{
    http_response_code($statusCode); // Establece codigo respuesta HTTP ej: 200 o 404
    header('Content-Type: application/json; charset=utf-8'); // Cabecera

    // Convierte array PHP  a formato JSON, e imprime:
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR);
    exit; // Detiene la ejecución el script PHP en este momento. Por eso el retorno es :never
}

//Recibimos y leemos JSON:
/**
 * @return array<string, mixed>
 */
function read_json_body(): array // devuelve siempre un array
{
    // Guardamos los datos de la petición HTTP que llego al servidor:
    $raw = file_get_contents('php://input');

    if ($raw === false || $raw === '') { // Dos problemas: la lectura fallo o el cuerpo llego vacio
        return [];
    }

    try { // Convertir el texto JSON en un array de PHP
        $data = json_decode($raw, true, 512, JSON_THROW_ON_ERROR);
    } catch (JsonException) {
        json_response(400, ['error' => 'JSON inválido']);
    }

    return is_array($data) ? $data : []; // Operador ternario. Comprueba si data es un array
}

