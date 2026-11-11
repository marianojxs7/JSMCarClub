-- Respaldo reconstruido de JSMCarClub a partir de los 10 dumps proporcionados.
-- Importa en una base separada para NO modificar la base jsmcarclub existente.
-- Datos y estructura corresponden a la exportacion del 11-11-2026.

CREATE DATABASE IF NOT EXISTS jsmcarclub_respaldo
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE jsmcarclub_respaldo;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `fotografia`;
DROP TABLE IF EXISTS `favorito`;
DROP TABLE IF EXISTS `transaccion`;
DROP TABLE IF EXISTS `vehiculo`;
DROP TABLE IF EXISTS `usuario`;
DROP TABLE IF EXISTS `rol`;
DROP TABLE IF EXISTS `marca`;
DROP TABLE IF EXISTS `tipo_vehiculo`;
DROP TABLE IF EXISTS `combustible`;
DROP TABLE IF EXISTS `transmision`;

-- Estructura: rol
CREATE TABLE `rol` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK43kr6s7bts1wqfv43f7jd87kp` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Datos: rol
INSERT INTO `rol` VALUES (1,'Administración completa del sistema','ADMINISTRADOR'),(2,'Gestión de vehículos y publicaciones','COLABORADOR'),(3,'Usuario registrado de la plataforma','CLIENTE');

-- Estructura: marca
CREATE TABLE `marca` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKg42kcgw83i65q054yikohi8b9` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Datos: marca
INSERT INTO `marca` VALUES (7,'Audi'),(5,'BMW'),(13,'Chevrolet'),(8,'Ford'),(2,'Honda'),(3,'Hyundai'),(9,'Kia'),(11,'Mazda'),(6,'Mercedes-Benz'),(14,'Mitsubishi'),(4,'Nissan'),(15,'Subaru'),(10,'Suzuki'),(1,'Toyota'),(12,'Volkswagen');

-- Estructura: tipo_vehiculo
CREATE TABLE `tipo_vehiculo` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKcvjjknqwylrwelqbudcg86aug` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Datos: tipo_vehiculo
INSERT INTO `tipo_vehiculo` VALUES (7,'Camioneta'),(6,'Convertible'),(5,'Coupé'),(8,'Deportivo'),(4,'Hatchback'),(3,'Pickup'),(1,'Sedán'),(2,'SUV');

-- Estructura: combustible
CREATE TABLE `combustible` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK7s07qvnxsk9dqsgwxxudq1rly` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Datos: combustible
INSERT INTO `combustible` VALUES (2,'Diésel'),(4,'Eléctrico'),(1,'Gasolina'),(3,'Híbrido');

-- Estructura: transmision
CREATE TABLE `transmision` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKctv1hwjd5lpliiapjwv6p7ynt` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Datos: transmision
INSERT INTO `transmision` VALUES (1,'Automática'),(3,'CVT'),(2,'Manual');

-- Estructura: usuario
CREATE TABLE `usuario` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `contrasena` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `correo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `rol_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2mlfr087gb1ce55f2j87o74t` (`correo`),
  KEY `FKshkwj12wg6vkm6iuwhvcfpct8` (`rol_id`),
  CONSTRAINT `FKshkwj12wg6vkm6iuwhvcfpct8` FOREIGN KEY (`rol_id`) REFERENCES `rol` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- Datos: usuario
INSERT INTO `usuario` VALUES (1,_binary '','$2a$10$zh2E4qQ4cviT9WxJvnh4Bey4YhWrHAuBJUnz//YuCduCkTCXUBVlS','admin@jsmcarclub.com','admin','00000000',1);

-- Estructura: vehiculo
CREATE TABLE `vehiculo` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `anio` int NOT NULL,
  `descripcion` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_publicacion` datetime(6) NOT NULL,
  `kilometraje` int NOT NULL,
  `modelo` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre_propietario` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `placa` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `precio` double NOT NULL,
  `premium` bit(1) NOT NULL,
  `telefono_propietario` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `combustible_id` bigint NOT NULL,
  `marca_id` bigint NOT NULL,
  `usuario_id` bigint NOT NULL,
  `tipo_vehiculo_id` bigint NOT NULL,
  `transmision_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqt70ab7dm6c22avc6b4koit9c` (`placa`),
  KEY `FKsn21j5hwe2ah2y83tk7b32094` (`combustible_id`),
  KEY `FKkhbi3kqfa08r839lyrv5wemya` (`marca_id`),
  KEY `FKtex4a0jxvvqcu1f8uft84y5ib` (`usuario_id`),
  KEY `FK8si429jg12xpnu65gsn2a1r44` (`tipo_vehiculo_id`),
  KEY `FKexpt3jclgthtktgcxhashptqv` (`transmision_id`),
  CONSTRAINT `FK8si429jg12xpnu65gsn2a1r44` FOREIGN KEY (`tipo_vehiculo_id`) REFERENCES `tipo_vehiculo` (`id`),
  CONSTRAINT `FKexpt3jclgthtktgcxhashptqv` FOREIGN KEY (`transmision_id`) REFERENCES `transmision` (`id`),
  CONSTRAINT `FKkhbi3kqfa08r839lyrv5wemya` FOREIGN KEY (`marca_id`) REFERENCES `marca` (`id`),
  CONSTRAINT `FKsn21j5hwe2ah2y83tk7b32094` FOREIGN KEY (`combustible_id`) REFERENCES `combustible` (`id`),
  CONSTRAINT `FKtex4a0jxvvqcu1f8uft84y5ib` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- La exportacion original no contenia registros en vehiculo.

-- Estructura: fotografia
CREATE TABLE `fotografia` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `orden` int NOT NULL,
  `url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vehiculo_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2g9x6afhwj8l6gdxbj8tmyihk` (`vehiculo_id`),
  CONSTRAINT `FK2g9x6afhwj8l6gdxbj8tmyihk` FOREIGN KEY (`vehiculo_id`) REFERENCES `vehiculo` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- La exportacion original no contenia registros en fotografia.

-- Estructura: favorito
CREATE TABLE `favorito` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fecha_registro` datetime(6) NOT NULL,
  `usuario_id` bigint NOT NULL,
  `vehiculo_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdfyo4vuer6uc8wf9kwr2nbuif` (`usuario_id`,`vehiculo_id`),
  KEY `FKmo49q2keidxapxwdek8a58wx` (`vehiculo_id`),
  CONSTRAINT `FKmo49q2keidxapxwdek8a58wx` FOREIGN KEY (`vehiculo_id`) REFERENCES `vehiculo` (`id`),
  CONSTRAINT `FKtexs274tw5tyvj5uowwooa1fw` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- La exportacion original no contenia registros en favorito.

-- Estructura: transaccion
CREATE TABLE `transaccion` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `estado` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `metodo_pago` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `monto` double NOT NULL,
  `tipo_servicio` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `usuario_id` bigint NOT NULL,
  `vehiculo_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKe4k4dkaj7tcpfnup7hkljdj4u` (`usuario_id`),
  KEY `FKlfgl9ynbub3q5nd971res9gwl` (`vehiculo_id`),
  CONSTRAINT `FKe4k4dkaj7tcpfnup7hkljdj4u` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `FKlfgl9ynbub3q5nd971res9gwl` FOREIGN KEY (`vehiculo_id`) REFERENCES `vehiculo` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
-- La exportacion original no contenia registros en transaccion.

SET FOREIGN_KEY_CHECKS = 1;

-- Verificacion
SHOW TABLES;
SELECT COUNT(*) AS total_usuarios FROM usuario;
SELECT COUNT(*) AS total_marcas FROM marca;
SELECT COUNT(*) AS total_vehiculos FROM vehiculo;
