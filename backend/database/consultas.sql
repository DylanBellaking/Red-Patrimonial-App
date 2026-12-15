USE red_patrimonial;
SHOW TABLES;

-- Cuenta de demostración
SELECT id, nombre, email, rol, activo + 0 AS activo
FROM usuarios WHERE email = 'docente@demo.cl';

-- Recintos activos
SELECT id, nombre, tipo, comuna, direccion, estado
FROM recintos WHERE activo = 1 ORDER BY comuna, nombre;

-- Visitas pendientes
SELECT v.id, v.fecha_hora, u.nombre AS docente, r.nombre AS recinto, v.tamano_grupo, v.estado
FROM visitas v
JOIN usuarios u ON u.id = v.docente_id
JOIN recintos r ON r.id = v.recinto_id
WHERE v.estado = 'PENDIENTE' ORDER BY v.fecha_hora;

-- Próximos eventos visibles
SELECT e.titulo, e.tipo, e.fecha_hora, r.nombre AS recinto
FROM eventos e JOIN recintos r ON r.id = e.recinto_id
WHERE e.oculto = 0 AND e.fecha_hora >= NOW() ORDER BY e.fecha_hora;

-- Usuarios por rol
SELECT rol, COUNT(*) AS total_usuarios FROM usuarios GROUP BY rol ORDER BY total_usuarios DESC, rol;
