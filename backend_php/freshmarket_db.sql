-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 13-12-2026 a las 21:05:52
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `freshmarket_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `lineas_pedido`
--

CREATE TABLE `lineas_pedido` (
  `id` int(11) NOT NULL,
  `pedido_id` int(11) NOT NULL,
  `producto_id` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `pedidos`
--

CREATE TABLE `pedidos` (
  `id` int(11) NOT NULL,
  `cliente_nombre` varchar(100) NOT NULL,
  `direccion` varchar(200) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `fecha_pedido` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `categoria` varchar(50) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stock` int(11) NOT NULL DEFAULT 0,
  `imagen_url` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`id`, `nombre`, `descripcion`, `categoria`, `precio`, `stock`, `imagen_url`) VALUES
(1, 'Leche Entera Asturiana 1L', 'Brick de leche entera UHT de origen nacional.', 'Lácteos', 1.15, 42, 'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600'),
(2, 'Yogur Natural Pack 4x125g', 'Pack de cuatro yogures naturales cremosos.', 'Lácteos', 1.85, 30, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=600'),
(3, 'Queso Curado Cuña 250g', 'Queso de oveja curado con sabor intenso.', 'Lácteos', 4.50, 15, 'https://images.unsplash.com/photo-1452195100486-9cc805987862?w=600'),
(4, 'Aguacate Hass (Malla 500g)', 'Aguacate maduro listo para consumir.', 'Frutería', 2.89, 18, 'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=600'),
(5, 'Plátano de Canarias 1kg', 'Plátano de Canarias dulce y aromático.', 'Frutería', 2.10, 35, 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=600'),
(6, 'Naranja de Zumo 2kg', 'Malla de naranjas jugosas ideales para zumo.', 'Frutería', 2.65, 25, 'https://images.unsplash.com/photo-1547514701-42782101795e?w=600'),
(7, 'Tomate Rama 1kg', 'Tomates frescos en rama de sabor equilibrado.', 'Frutería', 2.30, 22, 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=600'),
(8, 'Barra de Pan Rústico', 'Pan horneado cada mañana con corteza crujiente.', 'Panadería', 0.95, 40, 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600'),
(9, 'Croissant de Mantequilla (4 uds)', 'Bollería tierna elaborada con mantequilla.', 'Panadería', 2.40, 20, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=600'),
(10, 'Pan de Molde Integral 450g', 'Rebanadas de pan integral rico en fibra.', 'Panadería', 1.75, 28, 'https://images.unsplash.com/photo-1586444248902-2f64eddc13df?w=600'),
(11, 'Agua Mineral Natural 1,5L', 'Botella de agua mineral de manantial.', 'Bebidas', 0.55, 60, 'https://images.unsplash.com/photo-1548839140-29a749e1cf4d?w=600'),
(12, 'Zumo de Naranja Exprimido 1L', 'Zumo 100 % exprimido sin azúcares añadidos.', 'Bebidas', 2.25, 24, 'https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?w=600'),
(13, 'Refresco de Cola Pack 6x330ml', 'Pack de seis latas de refresco de cola.', 'Bebidas', 3.90, 19, 'https://images.unsplash.com/photo-1554866585-cd94860890b7?w=600'),
(14, 'Café Molido Natural 250g', 'Café tostado y molido de aroma intenso.', 'Bebidas', 3.45, 16, 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=600');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_lineas_pedido` (`pedido_id`),
  ADD KEY `fk_lineas_producto` (`producto_id`);

--
-- Indices de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `productos`
--
ALTER TABLE `productos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  ADD CONSTRAINT `fk_lineas_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_lineas_producto` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
