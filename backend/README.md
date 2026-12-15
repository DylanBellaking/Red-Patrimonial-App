# API REST Red Patrimonial (Spring Boot)

Instrucciones de ejecución: ver el `README.md` de la raíz.

- Base de datos: **MySQL** `red_patrimonial` (se crea sola). Configuración en `src/main/resources/application.properties`.
- Script con tablas y datos demo: `database/red_patrimonial.sql`.
- Pruebas: `mvn test` (usa H2 en memoria, `src/test/resources/application.properties`).
- Imágenes subidas: carpeta `uploads/` (se crea sola).

## Modelo entidad-relación
```mermaid
erDiagram
    USUARIO }o--o| RECINTO : "encargado/guía de"
    RECINTO ||--o{ BLOQUE_HORARIO : tiene
    RECINTO ||--o{ EVENTO : publica
    RECINTO ||--o{ AVISO : levanta
    RECINTO ||--o{ GUIA : registra
    RUTA ||--|{ PARADA_RUTA : contiene
    PARADA_RUTA }o--|| RECINTO : visita
    USUARIO ||--o{ RUTA : crea
    USUARIO ||--o{ SALIDA_PEDAGOGICA : planifica
    SALIDA_PEDAGOGICA }o--o| RUTA : usa
    USUARIO ||--o{ VISITA : solicita
    VISITA }o--|| RECINTO : en
    VISITA }o--o| SALIDA_PEDAGOGICA : pertenece
    VISITA }o--o| GUIA : asignado
    GUIA |o--o| USUARIO : cuenta
    USUARIO ||--o{ FAVORITO : guarda
    USUARIO ||--o{ NOTIFICACION : recibe
```

## Tablas en MySQL
`usuarios`, `recintos`, `recinto_imagenes`, `bloques_horarios`, `eventos`, `avisos`, `rutas`, `paradas_ruta`, `guias`, `salidas_pedagogicas`, `visitas`, `favoritos`, `notificaciones`.

## Endpoints principales
| Método | Ruta | Acceso | CU |
|---|---|---|---|
| GET | /api/salud | público | prueba de conexión con MySQL |
| POST | /api/auth/register, /api/auth/login | público | 01, 02 |
| POST | /api/auth/refresh | autenticado | renovar token |
| GET/PUT | /api/auth/me | autenticado | 03 |
| GET · POST · DELETE | /api/favoritos, /api/favoritos/{tipo}/{refId} | autenticado | 14 |
| GET · PATCH | /api/notificaciones, /{id}/leida, /leidas | autenticado | 15 |
| POST (multipart) | /api/recintos/{id}/imagenes, /api/imagenes | Encargado/Admin | 09, 21, 24 |
| GET | /api/recintos/pagina?page=&size= | público | 05 (paginado) |
| GET | /api/sync | público | 04 |
| GET | /api/recintos?q=&tipo=&estado= · /cercanos · /{id} · /{id}/bloques | público | 05-10 |
| PUT · PATCH estado · POST bloques | /api/recintos/{id}… | Encargado/Admin | 21-23 |
| POST · PATCH activo | /api/recintos | Admin | 32 |
| GET · POST · PUT · DELETE | /api/eventos, /api/avisos | GET público; escritura Encargado | 11, 24-26 |
| GET · POST | /api/rutas/oficiales, /api/rutas/calcular, /api/rutas | mixto | 12-14, 34 |
| POST · GET | /api/salidas, /api/visitas, /api/visitas/mias | Docente | 16-20 |
| GET · PATCH | /api/visitas/recinto, /{id}/respuesta, /{id}/guia | Encargado | 27, 29 |
| CRUD | /api/recintos/{id}/guias | Encargado | 18, 28 |
| GET · PATCH | /api/guia/recorridos | Guía | 30, 31 |
| GET · PATCH | /api/admin/usuarios, /api/admin/publicaciones, …/moderacion | Admin | 33, 35 |
