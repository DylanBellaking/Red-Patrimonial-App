-- =====================================================================
-- Red Patrimonial de Santiago · Base de datos MySQL (Prueba 3, DSY1105)
-- Equipo: Jesica Huamán · Dylan Torres
--
-- Crea la base "red_patrimonial" con todas las tablas y los datos demo.
-- Las fechas de eventos, visitas y aperturas se calculan desde el día en que
-- ejecutas el script (CURDATE()), así siempre aparecen como próximos.
--
-- Cómo usarlo en MySQL Workbench:
--   File > Open SQL Script > red_patrimonial.sql > ejecutar todo (rayo).
--   Ojo: el script BORRA y vuelve a crear la base red_patrimonial.
--
-- No es obligatorio: si no lo ejecutas, el backend crea la base y las tablas
-- solo (createDatabaseIfNotExist + ddl-auto=update) y carga los mismos datos.
--
-- Cuentas demo (todas con la clave Demo1234, guardada con BCrypt):
--   admin@demo.cl      Administrador de la Red
--   turista@demo.cl    Turista
--   docente@demo.cl    Docente / Delegado
--   encargado@demo.cl  Encargado de la Catedral (recinto 1)
--   guia@demo.cl       Guía voluntario de la Catedral
-- =====================================================================

DROP DATABASE IF EXISTS red_patrimonial;
CREATE DATABASE red_patrimonial CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE red_patrimonial;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

/*!50503 SET NAMES utf8mb4 */;
DROP TABLE IF EXISTS `avisos`;
CREATE TABLE `avisos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `creado_en` datetime(6) DEFAULT NULL,
  `mensaje` varchar(280) NOT NULL,
  `oculto` bit(1) NOT NULL,
  `tipo` enum('ALERTA','APERTURA_ESPECIAL','CIERRE_EXCEPCIONAL','INFORMATIVO') NOT NULL,
  `vigente_hasta` datetime(6) NOT NULL,
  `recinto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKht2baynt69yyvswyu3tw1ckam` (`recinto_id`),
  CONSTRAINT `FKht2baynt69yyvswyu3tw1ckam` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `avisos` (`id`, `creado_en`, `mensaje`, `oculto`, `tipo`, `vigente_hasta`, `recinto_id`) VALUES (1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Templo en celebración: visitas turísticas suspendidas hasta las 13:00',0,'INFORMATIVO',TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '16:00:00'),3);
INSERT INTO `avisos` (`id`, `creado_en`, `mensaje`, `oculto`, `tipo`, `vigente_hasta`, `recinto_id`) VALUES (2,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Cerrado por trabajos de restauración',0,'CIERRE_EXCEPCIONAL',TIMESTAMP(CURDATE() + INTERVAL 30 DAY, '10:00:00'),6);
DROP TABLE IF EXISTS `bloques_horarios`;
CREATE TABLE `bloques_horarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fecha` date NOT NULL,
  `hora_fin` time(6) NOT NULL,
  `hora_inicio` time(6) NOT NULL,
  `observacion` varchar(255) DEFAULT NULL,
  `recinto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2sxbxh7f258xh2s5mpsf159jb` (`recinto_id`),
  CONSTRAINT `FK2sxbxh7f258xh2s5mpsf159jb` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `bloques_horarios` (`id`, `fecha`, `hora_fin`, `hora_inicio`, `observacion`, `recinto_id`) VALUES (1,(CURDATE() + INTERVAL 3 DAY),'19:00:00','16:00:00','Apertura especial Día del Patrimonio (prueba)',4);
DROP TABLE IF EXISTS `eventos`;
CREATE TABLE `eventos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `creado_en` datetime(6) DEFAULT NULL,
  `descripcion` varchar(2000) DEFAULT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `imagen_url` varchar(255) DEFAULT NULL,
  `oculto` bit(1) NOT NULL,
  `tipo` enum('CONCIERTO','CULTURAL','EXPOSICION','LITURGIA') NOT NULL,
  `titulo` varchar(120) NOT NULL,
  `recinto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKqhjl4p6an3ul2irmt5feecse4` (`recinto_id`),
  CONSTRAINT `FKqhjl4p6an3ul2irmt5feecse4` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `eventos` (`id`, `creado_en`, `descripcion`, `fecha_hora`, `imagen_url`, `oculto`, `tipo`, `titulo`, `recinto_id`) VALUES (1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Coro de prueba interpreta obras del período colonial.',TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '19:00:00'),'https://picsum.photos/seed/ev1/800/500',0,'CONCIERTO','Concierto de música sacra',1);
INSERT INTO `eventos` (`id`, `creado_en`, `descripcion`, `fecha_hora`, `imagen_url`, `oculto`, `tipo`, `titulo`, `recinto_id`) VALUES (2,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Muestra simulada de pinturas de la serie franciscana.',TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '11:00:00'),'https://picsum.photos/seed/ev2/800/500',0,'EXPOSICION','Exposición de arte colonial',2);
INSERT INTO `eventos` (`id`, `creado_en`, `descripcion`, `fecha_hora`, `imagen_url`, `oculto`, `tipo`, `titulo`, `recinto_id`) VALUES (3,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Celebración litúrgica con acceso libre.',TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '12:00:00'),'https://picsum.photos/seed/ev3/800/500',0,'LITURGIA','Misa solemne patronal',3);
INSERT INTO `eventos` (`id`, `creado_en`, `descripcion`, `fecha_hora`, `imagen_url`, `oculto`, `tipo`, `titulo`, `recinto_id`) VALUES (4,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Actividad cultural con guía (datos de prueba).',TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '20:00:00'),'https://picsum.photos/seed/ev8/800/500',0,'CULTURAL','Recorrido nocturno por la gruta',8);
INSERT INTO `eventos` (`id`, `creado_en`, `descripcion`, `fecha_hora`, `imagen_url`, `oculto`, `tipo`, `titulo`, `recinto_id`) VALUES (5,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Taller para familias y colegios en el museo.',TIMESTAMP(CURDATE() + INTERVAL 8 DAY, '10:00:00'),'https://picsum.photos/seed/ev11/800/500',0,'CULTURAL','Taller familiar de patrimonio',11);
INSERT INTO `eventos` (`id`, `creado_en`, `descripcion`, `fecha_hora`, `imagen_url`, `oculto`, `tipo`, `titulo`, `recinto_id`) VALUES (6,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Concierto de prueba en parroquia periférica.',TIMESTAMP(CURDATE() + INTERVAL 10 DAY, '18:00:00'),'https://picsum.photos/seed/ev12/800/500',0,'CONCIERTO','Concierto de órgano',12);
DROP TABLE IF EXISTS `favoritos`;
CREATE TABLE `favoritos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `creado_en` datetime(6) DEFAULT NULL,
  `ref_id` bigint NOT NULL,
  `subtitulo` varchar(160) DEFAULT NULL,
  `tipo` enum('EVENTO','RECINTO','RUTA') NOT NULL,
  `titulo` varchar(160) NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfd4ex9eg7moatvdy4fphshj6u` (`usuario_id`,`tipo`,`ref_id`),
  CONSTRAINT `FKq9wif2hcqfxj8t49wo613wm0h` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `favoritos` (`id`, `creado_en`, `ref_id`, `subtitulo`, `tipo`, `titulo`, `usuario_id`) VALUES (1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),1,'Santiago','RECINTO','Catedral Metropolitana de Santiago',2);
INSERT INTO `favoritos` (`id`, `creado_en`, `ref_id`, `subtitulo`, `tipo`, `titulo`, `usuario_id`) VALUES (2,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),1,'Santiago','RECINTO','Catedral Metropolitana de Santiago',3);
DROP TABLE IF EXISTS `guias`;
CREATE TABLE `guias` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `disponibilidad` varchar(255) DEFAULT NULL,
  `idiomas` varchar(255) DEFAULT NULL,
  `nombre` varchar(80) NOT NULL,
  `recinto_id` bigint NOT NULL,
  `usuario_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKp5nn6ime3j5eb33dptab820cr` (`usuario_id`),
  KEY `FKdaetxp0fmujoo9yvl8awimk2x` (`recinto_id`),
  CONSTRAINT `FKdaetxp0fmujoo9yvl8awimk2x` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`),
  CONSTRAINT `FKmip8m2wnyi2ocyqcotjtu5p87` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `guias` (`id`, `activo`, `disponibilidad`, `idiomas`, `nombre`, `recinto_id`, `usuario_id`) VALUES (1,1,'Lun a Vie 10:00 - 13:00','Español, Inglés','Guía Demo',1,5);
INSERT INTO `guias` (`id`, `activo`, `disponibilidad`, `idiomas`, `nombre`, `recinto_id`, `usuario_id`) VALUES (2,1,'Sáb y Dom 11:00 - 17:00','Español, Portugués','Guía Voluntario B',1,NULL);
INSERT INTO `guias` (`id`, `activo`, `disponibilidad`, `idiomas`, `nombre`, `recinto_id`, `usuario_id`) VALUES (3,0,'','Español','Guía Voluntario C',1,NULL);
DROP TABLE IF EXISTS `notificaciones`;
CREATE TABLE `notificaciones` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `creado_en` datetime(6) DEFAULT NULL,
  `leida` bit(1) NOT NULL,
  `mensaje` varchar(400) NOT NULL,
  `recinto_id` bigint DEFAULT NULL,
  `titulo` varchar(120) NOT NULL,
  `usuario_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK1mxbjb81ft61gwlh0kabubndc` (`usuario_id`),
  CONSTRAINT `FK1mxbjb81ft61gwlh0kabubndc` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `notificaciones` (`id`, `creado_en`, `leida`, `mensaje`, `recinto_id`, `titulo`, `usuario_id`) VALUES (1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),0,'Guarda recintos en favoritos y te avisaremos de sus eventos y aperturas especiales.',NULL,'Bienvenido/a a la Red Patrimonial',2);
DROP TABLE IF EXISTS `paradas_ruta`;
CREATE TABLE `paradas_ruta` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `orden` int NOT NULL,
  `recinto_id` bigint NOT NULL,
  `ruta_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKpanrxca2mdafqf1tjnd3ermlx` (`recinto_id`),
  KEY `FKj6lpcqia07kmmnq4huh2mpwbp` (`ruta_id`),
  CONSTRAINT `FKj6lpcqia07kmmnq4huh2mpwbp` FOREIGN KEY (`ruta_id`) REFERENCES `rutas` (`id`),
  CONSTRAINT `FKpanrxca2mdafqf1tjnd3ermlx` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (1,1,1,1);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (2,2,4,1);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (3,3,3,1);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (4,4,5,1);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (5,5,2,1);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (6,1,6,2);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (7,2,7,2);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (8,3,8,2);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (9,1,10,3);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (10,2,11,3);
INSERT INTO `paradas_ruta` (`id`, `orden`, `recinto_id`, `ruta_id`) VALUES (11,3,12,3);
DROP TABLE IF EXISTS `recinto_imagenes`;
CREATE TABLE `recinto_imagenes` (
  `recinto_id` bigint NOT NULL,
  `url` varchar(255) DEFAULT NULL,
  KEY `FKlfb6jmj9p7ddorre65tm3rpp1` (`recinto_id`),
  CONSTRAINT `FKlfb6jmj9p7ddorre65tm3rpp1` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (1,'https://picsum.photos/seed/catedral1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (1,'https://picsum.photos/seed/catedral2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (1,'https://picsum.photos/seed/catedral3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (2,'https://picsum.photos/seed/sanfrancisco1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (2,'https://picsum.photos/seed/sanfrancisco2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (2,'https://picsum.photos/seed/sanfrancisco3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (3,'https://picsum.photos/seed/merced1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (3,'https://picsum.photos/seed/merced2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (3,'https://picsum.photos/seed/merced3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (4,'https://picsum.photos/seed/santodomingo1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (4,'https://picsum.photos/seed/santodomingo2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (4,'https://picsum.photos/seed/santodomingo3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (5,'https://picsum.photos/seed/sanagustin1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (5,'https://picsum.photos/seed/sanagustin2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (5,'https://picsum.photos/seed/sanagustin3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (6,'https://picsum.photos/seed/salvador1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (6,'https://picsum.photos/seed/salvador2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (6,'https://picsum.photos/seed/salvador3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (7,'https://picsum.photos/seed/archivo1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (7,'https://picsum.photos/seed/archivo2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (7,'https://picsum.photos/seed/archivo3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (8,'https://picsum.photos/seed/lourdes1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (8,'https://picsum.photos/seed/lourdes2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (8,'https://picsum.photos/seed/lourdes3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (9,'https://picsum.photos/seed/colegio1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (9,'https://picsum.photos/seed/colegio2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (9,'https://picsum.photos/seed/colegio3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (10,'https://picsum.photos/seed/sacramentinos1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (10,'https://picsum.photos/seed/sacramentinos2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (10,'https://picsum.photos/seed/sacramentinos3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (11,'https://picsum.photos/seed/maipu1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (11,'https://picsum.photos/seed/maipu2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (11,'https://picsum.photos/seed/maipu3/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (12,'https://picsum.photos/seed/puentealto1/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (12,'https://picsum.photos/seed/puentealto2/800/500');
INSERT INTO `recinto_imagenes` (`recinto_id`, `url`) VALUES (12,'https://picsum.photos/seed/puentealto3/800/500');
DROP TABLE IF EXISTS `recintos`;
CREATE TABLE `recintos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `actualizado_en` datetime(6) DEFAULT NULL,
  `comuna` varchar(60) DEFAULT NULL,
  `descripcion_historica` varchar(4000) DEFAULT NULL,
  `direccion` varchar(255) NOT NULL,
  `estado` enum('ABIERTO','CERRADO','EN_CELEBRACION') NOT NULL,
  `horario_regular` varchar(255) DEFAULT NULL,
  `latitud` double NOT NULL,
  `longitud` double NOT NULL,
  `nombre` varchar(120) NOT NULL,
  `tipo` enum('ARCHIVO','COLEGIO','MUSEO','TEMPLO') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (1,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Catedral Metropolitana de Santiago. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Plaza de Armas s/n','ABIERTO','Lun a Dom 09:00 - 19:00',-33.4378,-70.6504,'Catedral Metropolitana de Santiago','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (2,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Iglesia y Museo de San Francisco. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Av. Libertador Bernardo O\'Higgins 834','ABIERTO','Mar a Dom 10:00 - 18:00',-33.4446,-70.6489,'Iglesia y Museo de San Francisco','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (3,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Basílica de la Merced. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Mac Iver 341','EN_CELEBRACION','Lun a Sáb 08:00 - 20:00',-33.4365,-70.6475,'Basílica de la Merced','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (4,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Iglesia de Santo Domingo. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Santo Domingo 961','CERRADO','Lun a Vie 11:00 - 13:00',-33.4355,-70.6517,'Iglesia de Santo Domingo','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (5,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Iglesia de San Agustín. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Estado 181','ABIERTO','Lun a Sáb 09:00 - 18:00',-33.4405,-70.6494,'Iglesia de San Agustín','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (6,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Basílica del Salvador. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Huérfanos 1781','CERRADO','Cerrada por restauración',-33.44,-70.664,'Basílica del Salvador','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (7,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Archivo Histórico Arzobispal (sintético). Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Dirección de prueba 1200','ABIERTO','Lun a Vie 09:30 - 13:30',-33.4412,-70.661,'Archivo Histórico Arzobispal (sintético)','ARCHIVO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (8,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Quinta Normal','Descripción histórica de prueba para Basílica de Lourdes. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Av. Portales 3271','ABIERTO','Lun a Dom 08:00 - 20:00',-33.4372,-70.6832,'Basílica de Lourdes','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (9,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Colegio Patrimonial San Ignacio (sintético). Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Alonso Ovalle 1452','CERRADO','Visitas con agendamiento',-33.4478,-70.6588,'Colegio Patrimonial San Ignacio (sintético)','COLEGIO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (10,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Santiago','Descripción histórica de prueba para Iglesia de los Sacramentinos. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Arturo Prat 471','ABIERTO','Lun a Sáb 10:00 - 18:00',-33.4521,-70.647,'Iglesia de los Sacramentinos','TEMPLO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (11,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Maipú','Descripción histórica de prueba para Museo del Carmen de Maipú. Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Av. 5 de Abril 260','ABIERTO','Mar a Dom 10:00 - 17:00',-33.5104,-70.7577,'Museo del Carmen de Maipú','MUSEO');
INSERT INTO `recintos` (`id`, `activo`, `actualizado_en`, `comuna`, `descripcion_historica`, `direccion`, `estado`, `horario_regular`, `latitud`, `longitud`, `nombre`, `tipo`) VALUES (12,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'Puente Alto','Descripción histórica de prueba para Parroquia Patrimonial de Puente Alto (sintético). Este texto es sintético y será reemplazado por el contenido oficial del Área de Cultura del Arzobispado.','Plaza de Puente Alto s/n','ABIERTO','Lun a Dom 09:00 - 19:00',-33.611,-70.5757,'Parroquia Patrimonial de Puente Alto (sintético)','TEMPLO');
DROP TABLE IF EXISTS `rutas`;
CREATE TABLE `rutas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `creado_en` datetime(6) DEFAULT NULL,
  `descripcion` varchar(1000) DEFAULT NULL,
  `distancia_km` double DEFAULT NULL,
  `duracion_estimada_min` int DEFAULT NULL,
  `medio` enum('AUTO','A_PIE','TRANSPORTE') DEFAULT NULL,
  `nombre` varchar(120) NOT NULL,
  `oficial` bit(1) NOT NULL,
  `publicada` bit(1) NOT NULL,
  `creador_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKp0wdhtcd7jvub13613kr65br0` (`creador_id`),
  CONSTRAINT `FKp0wdhtcd7jvub13613kr65br0` FOREIGN KEY (`creador_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `rutas` (`id`, `creado_en`, `descripcion`, `distancia_km`, `duracion_estimada_min`, `medio`, `nombre`, `oficial`, `publicada`, `creador_id`) VALUES (1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Templos históricos en torno a la Plaza de Armas.',2.11,130,'A_PIE','Ruta Fundacional',1,1,1);
INSERT INTO `rutas` (`id`, `creado_en`, `descripcion`, `distancia_km`, `duracion_estimada_min`, `medio`, `nombre`, `oficial`, `publicada`, `creador_id`) VALUES (2,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Patrimonio menos conocido hacia el poniente de Santiago.',3.14,72,'TRANSPORTE','Ruta Poniente',1,1,1);
INSERT INTO `rutas` (`id`, `creado_en`, `descripcion`, `distancia_km`, `duracion_estimada_min`, `medio`, `nombre`, `oficial`, `publicada`, `creador_id`) VALUES (3,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'Recintos fuera del centro: Maipú y Puente Alto.',42.09,162,'AUTO','Ruta Periférica Sur',1,1,1);
DROP TABLE IF EXISTS `salidas_pedagogicas`;
CREATE TABLE `salidas_pedagogicas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `creado_en` datetime(6) DEFAULT NULL,
  `fecha` date NOT NULL,
  `nombre` varchar(120) NOT NULL,
  `objetivo` varchar(500) DEFAULT NULL,
  `tamano_grupo` int NOT NULL,
  `docente_id` bigint NOT NULL,
  `ruta_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKnrv3q23wtj7q11e2b47wbhoue` (`docente_id`),
  KEY `FKha2qg8462cxuky3aydsw27vcs` (`ruta_id`),
  CONSTRAINT `FKha2qg8462cxuky3aydsw27vcs` FOREIGN KEY (`ruta_id`) REFERENCES `rutas` (`id`),
  CONSTRAINT `FKnrv3q23wtj7q11e2b47wbhoue` FOREIGN KEY (`docente_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

DROP TABLE IF EXISTS `usuarios`;
CREATE TABLE `usuarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `creado_en` datetime(6) DEFAULT NULL,
  `email` varchar(120) NOT NULL,
  `institucion` varchar(255) DEFAULT NULL,
  `nombre` varchar(80) NOT NULL,
  `notificaciones` bit(1) NOT NULL,
  `password` varchar(255) NOT NULL,
  `rol` enum('ADMIN','DOCENTE','ENCARGADO','GUIA','TURISTA') NOT NULL,
  `recinto_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkfsp0s1tflm1cwlj8idhqsad0` (`email`),
  KEY `FKgyny5fdqivu4b1xccw4iahymk` (`recinto_id`),
  CONSTRAINT `FKgyny5fdqivu4b1xccw4iahymk` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `usuarios` (`id`, `activo`, `creado_en`, `email`, `institucion`, `nombre`, `notificaciones`, `password`, `rol`, `recinto_id`) VALUES (1,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'admin@demo.cl',NULL,'Admin Red Patrimonial',1,'$2a$10$JgdCAc3evm1oRz1Cg/44w.gzwkhmBGHpgUSPKTRRhntTLfHXtpGNW','ADMIN',NULL);
INSERT INTO `usuarios` (`id`, `activo`, `creado_en`, `email`, `institucion`, `nombre`, `notificaciones`, `password`, `rol`, `recinto_id`) VALUES (2,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'turista@demo.cl',NULL,'Turista Demo',1,'$2a$10$liJPmxCKEvMsQOwtIgMEQ..RYs5cAftbUfNz2IsEV4ng4PdzsTW7.','TURISTA',NULL);
INSERT INTO `usuarios` (`id`, `activo`, `creado_en`, `email`, `institucion`, `nombre`, `notificaciones`, `password`, `rol`, `recinto_id`) VALUES (3,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:15'),'docente@demo.cl','Colegio Ficticio N°1','Docente Demo',1,'$2a$10$VZgpmPq2Nurb.5IaNc.NTe7RQzdsWbLqlbRvnBfwYKMKJB54G.1yW','DOCENTE',NULL);
INSERT INTO `usuarios` (`id`, `activo`, `creado_en`, `email`, `institucion`, `nombre`, `notificaciones`, `password`, `rol`, `recinto_id`) VALUES (4,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'encargado@demo.cl',NULL,'Encargado Catedral',1,'$2a$10$t0sRzW8qm4/3.QBiSSzv8.3EiLsIbcl7jijwzeIo1mMoYsaHLXsz2','ENCARGADO',1);
INSERT INTO `usuarios` (`id`, `activo`, `creado_en`, `email`, `institucion`, `nombre`, `notificaciones`, `password`, `rol`, `recinto_id`) VALUES (5,1,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'guia@demo.cl',NULL,'Guía Demo',1,'$2a$10$sVeBljwPIY/cdPAzesyH..i5Nfm8ylDzEL/wj7VsyC2PonfMGGRHy','GUIA',1);
DROP TABLE IF EXISTS `visitas`;
CREATE TABLE `visitas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `comentario` varchar(500) DEFAULT NULL,
  `creado_en` datetime(6) DEFAULT NULL,
  `estado` enum('ACEPTADA','CANCELADA','PENDIENTE','RECHAZADA') NOT NULL,
  `estado_asignacion` enum('CONFIRMADA','PENDIENTE_CONFIRMACION','RECHAZADA','SIN_GUIA','SOLICITADO') NOT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `motivo_rechazo` varchar(255) DEFAULT NULL,
  `requiere_guia` bit(1) NOT NULL,
  `tamano_grupo` int NOT NULL,
  `docente_id` bigint NOT NULL,
  `guia_id` bigint DEFAULT NULL,
  `recinto_id` bigint NOT NULL,
  `salida_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKiuhsr0wbbth69m2uvvuwaw1d4` (`docente_id`),
  KEY `FK86a95shpc8xrq1y536v1rh3a` (`guia_id`),
  KEY `FKdk8s9xsssgv8axey2yuqhs0sf` (`recinto_id`),
  KEY `FKk2ya68owjqh5lc8cqtce12m8` (`salida_id`),
  CONSTRAINT `FK86a95shpc8xrq1y536v1rh3a` FOREIGN KEY (`guia_id`) REFERENCES `guias` (`id`),
  CONSTRAINT `FKdk8s9xsssgv8axey2yuqhs0sf` FOREIGN KEY (`recinto_id`) REFERENCES `recintos` (`id`),
  CONSTRAINT `FKiuhsr0wbbth69m2uvvuwaw1d4` FOREIGN KEY (`docente_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKk2ya68owjqh5lc8cqtce12m8` FOREIGN KEY (`salida_id`) REFERENCES `salidas_pedagogicas` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `visitas` (`id`, `comentario`, `creado_en`, `estado`, `estado_asignacion`, `fecha_hora`, `motivo_rechazo`, `requiere_guia`, `tamano_grupo`, `docente_id`, `guia_id`, `recinto_id`, `salida_id`) VALUES (1,'Curso de 2° medio',TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'PENDIENTE','SOLICITADO',TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '10:00:00'),NULL,1,30,3,NULL,1,NULL);
INSERT INTO `visitas` (`id`, `comentario`, `creado_en`, `estado`, `estado_asignacion`, `fecha_hora`, `motivo_rechazo`, `requiere_guia`, `tamano_grupo`, `docente_id`, `guia_id`, `recinto_id`, `salida_id`) VALUES (2,NULL,TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '10:50:16'),'ACEPTADA','PENDIENTE_CONFIRMACION',TIMESTAMP(CURDATE() + INTERVAL 9 DAY, '11:00:00'),NULL,1,25,3,1,1,NULL);

SET FOREIGN_KEY_CHECKS = 1;

-- Consultas útiles para la demo en Workbench:
-- SELECT * FROM recintos;          -- templos y museos (crear templo como Admin)
-- SELECT * FROM eventos;           -- eventos publicados por el encargado
-- SELECT * FROM avisos;            -- avisos sobre el mapa
-- SELECT * FROM rutas; SELECT * FROM paradas_ruta;
-- SELECT * FROM visitas;           -- solicitudes de visita y guía asignado (guia_id)
-- SELECT * FROM favoritos; SELECT * FROM notificaciones;
-- SELECT id, nombre, email, rol FROM usuarios;
