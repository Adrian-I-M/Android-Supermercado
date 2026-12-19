<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['estado' => 'error', 'mensaje' => 'Método no permitido'], JSON_UNESCAPED_UNICODE);
    exit;
}

$rawInput = file_get_contents('php://input');
$data = json_decode($rawInput ?: '', true);

if (!is_array($data)) {
    http_response_code(400);
    echo json_encode(['estado' => 'error', 'mensaje' => 'JSON inválido'], JSON_UNESCAPED_UNICODE);
    exit;
}

$clienteNombre = trim((string) ($data['cliente_nombre'] ?? ''));
$direccion = trim((string) ($data['direccion'] ?? ''));
$total = isset($data['total']) ? (float) $data['total'] : -1.0;
$lineas = $data['lineas'] ?? null;

if ($clienteNombre === '' || $direccion === '' || $total < 0 || !is_array($lineas) || count($lineas) === 0) {
    http_response_code(400);
    echo json_encode([
        'estado' => 'error',
        'mensaje' => 'Faltan datos obligatorios del pedido o las líneas están vacías'
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

try {
    $pdo->beginTransaction();

    $stmtPedido = $pdo->prepare(
        'INSERT INTO pedidos (cliente_nombre, direccion, total)
         VALUES (:cliente_nombre, :direccion, :total)'
    );
    $stmtPedido->execute([
        ':cliente_nombre' => $clienteNombre,
        ':direccion' => $direccion,
        ':total' => $total,
    ]);

    $pedidoId = (int) $pdo->lastInsertId();

    $stmtLinea = $pdo->prepare(
        'INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario)
         VALUES (:pedido_id, :producto_id, :cantidad, :precio_unitario)'
    );

    $stmtStock = $pdo->prepare(
        'UPDATE productos
         SET stock = stock - :cantidad
         WHERE id = :producto_id AND stock >= :cantidad_check'
    );

    foreach ($lineas as $linea) {
        if (!is_array($linea)) {
            throw new RuntimeException('Línea de pedido no válida');
        }

        $productoId = isset($linea['producto_id']) ? (int) $linea['producto_id'] : 0;
        $cantidad = isset($linea['cantidad']) ? (int) $linea['cantidad'] : 0;
        $precioUnitario = isset($linea['precio_unitario']) ? (float) $linea['precio_unitario'] : -1.0;

        if ($productoId <= 0 || $cantidad <= 0 || $precioUnitario < 0) {
            throw new RuntimeException('Datos inválidos en una línea de pedido');
        }

        $stmtStock->execute([
            ':cantidad' => $cantidad,
            ':producto_id' => $productoId,
            ':cantidad_check' => $cantidad,
        ]);

        if ($stmtStock->rowCount() === 0) {
            throw new RuntimeException("Stock insuficiente o producto inexistente (ID: $productoId)");
        }

        $stmtLinea->execute([
            ':pedido_id' => $pedidoId,
            ':producto_id' => $productoId,
            ':cantidad' => $cantidad,
            ':precio_unitario' => $precioUnitario,
        ]);
    }

    $pdo->commit();

    http_response_code(201);
    echo json_encode([
        'estado' => 'ok',
        'mensaje' => 'Pedido creado correctamente',
        'pedido_id' => $pedidoId
    ], JSON_UNESCAPED_UNICODE);
} catch (RuntimeException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    http_response_code(400);
    echo json_encode([
        'estado' => 'error',
        'mensaje' => $e->getMessage()
    ], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    http_response_code(500);
    echo json_encode([
        'estado' => 'error',
        'mensaje' => 'Error al registrar el pedido'
    ], JSON_UNESCAPED_UNICODE);
}
