<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode(['estado' => 'error', 'mensaje' => 'Método no permitido'], JSON_UNESCAPED_UNICODE);
    exit;
}

$cliente = isset($_GET['cliente']) ? trim((string) $_GET['cliente']) : '';

try {
    $sqlPedidos = 'SELECT id, cliente_nombre, direccion, total, fecha_pedido
                   FROM pedidos';
    $paramsPedidos = [];

    if ($cliente !== '') {
        $sqlPedidos .= ' WHERE cliente_nombre LIKE :cliente';
        $paramsPedidos[':cliente'] = '%' . $cliente . '%';
    }

    $sqlPedidos .= ' ORDER BY fecha_pedido DESC, id DESC';

    $stmtPedidos = $pdo->prepare($sqlPedidos);
    $stmtPedidos->execute($paramsPedidos);
    $pedidos = $stmtPedidos->fetchAll();

    if (count($pedidos) === 0) {
        echo json_encode([
            'estado' => 'ok',
            'pedidos' => []
        ], JSON_UNESCAPED_UNICODE);
        exit;
    }

    $stmtLineas = $pdo->prepare(
        'SELECT lp.id, lp.pedido_id, lp.producto_id, pr.nombre AS producto_nombre,
                lp.cantidad, lp.precio_unitario
         FROM lineas_pedido lp
         LEFT JOIN productos pr ON pr.id = lp.producto_id
         WHERE lp.pedido_id = :pedido_id
         ORDER BY lp.id ASC'
    );

    foreach ($pedidos as &$pedido) {
        $pedidoId = (int) $pedido['id'];
        $stmtLineas->execute([':pedido_id' => $pedidoId]);
        $lineas = $stmtLineas->fetchAll();

        $totalArticulos = 0;
        foreach ($lineas as &$linea) {
            $linea['id'] = (int) $linea['id'];
            $linea['pedido_id'] = (int) $linea['pedido_id'];
            $linea['producto_id'] = (int) $linea['producto_id'];
            $linea['cantidad'] = (int) $linea['cantidad'];
            $linea['precio_unitario'] = (float) $linea['precio_unitario'];
            $totalArticulos += $linea['cantidad'];
        }
        unset($linea);

        $pedido['id'] = $pedidoId;
        $pedido['total'] = (float) $pedido['total'];
        $pedido['total_articulos'] = $totalArticulos;
        $pedido['lineas'] = $lineas;
    }
    unset($pedido);

    echo json_encode([
        'estado' => 'ok',
        'pedidos' => $pedidos
    ], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        'estado' => 'error',
        'mensaje' => 'Error al consultar el historial de pedidos'
    ], JSON_UNESCAPED_UNICODE);
}