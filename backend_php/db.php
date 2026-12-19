<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode(['estado' => 'error', 'mensaje' => 'Método no permitido'], JSON_UNESCAPED_UNICODE);
    exit;
}

$categoria = isset($_GET['categoria']) ? trim((string) $_GET['categoria']) : '';
$q = isset($_GET['q']) ? trim((string) $_GET['q']) : '';

$sql = 'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
        FROM productos
        WHERE stock > 0';
$params = [];

if ($categoria !== '' && strcasecmp($categoria, 'Todas') !== 0) {
    $sql .= ' AND categoria = :categoria';
    $params[':categoria'] = $categoria;
}

if ($q !== '') {
    $sql .= ' AND (nombre LIKE :q_nombre OR descripcion LIKE :q_desc)';
    $busqueda = '%' . $q . '%';
    $params[':q_nombre'] = $busqueda;
    $params[':q_desc'] = $busqueda;
}

$sql .= ' ORDER BY nombre ASC';

try {
    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $productos = $stmt->fetchAll();

    foreach ($productos as &$prod) {
        $prod['id'] = (int) $prod['id'];
        $prod['precio'] = (float) $prod['precio'];
        $prod['stock'] = (int) $prod['stock'];
    }
    unset($prod);

    echo json_encode([
        'estado' => 'ok',
        'productos' => $productos
    ], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        'estado' => 'error',
        'mensaje' => 'Error al obtener los productos'
    ], JSON_UNESCAPED_UNICODE);
}