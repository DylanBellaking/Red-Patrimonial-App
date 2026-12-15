# Red Patrimonial App

Aplicación Android para explorar el patrimonio de Santiago, consultar recintos y eventos, crear rutas, guardar favoritos y gestionar visitas y salidas pedagógicas.

## Ejecución local

1. **MySQL**. Inicia MySQL en WampServer y comprueba la conexión a `localhost:3306` desde Workbench. El backend crea el esquema `red_patrimonial` y las tablas si la cuenta tiene permisos. El proyecto incluye datos de demostración.
2. **IntelliJ IDEA**. Abre [backend/pom.xml](backend/pom.xml) como proyecto Maven. Usa JDK 17 o 21 para el proyecto y Maven. Configura `DB_USER` y `DB_PASSWORD` en la ejecución de `RedPatrimonialApplication`. Si usas Wamp local con root sin contraseña, coloca `--spring.datasource.username=root --spring.datasource.password=` en Program arguments. Ejecuta la clase y verifica [la conexión a MySQL](http://localhost:8080/api/salud).
3. **Android Studio**. Abre [app-android](app-android), instala SDK 34 y sincroniza Gradle. Ejecuta el módulo app en un emulador con API 26 o superior. La dirección `http://10.0.2.2:8080/` permite que el emulador acceda al servidor del computador. Mantén activos MySQL y el backend.
4. **Prueba de acceso**. Pulsa el botón demo docente e inicia sesión con `docente@demo.cl` y `Demo1234`. Comprueba que la búsqueda de recintos devuelve resultados.

Si aparece `Connection refused`, verifica que MySQL escuche en el puerto 3306. Si aparece `Access denied`, revisa las credenciales de la configuración activa en IntelliJ.

## Base de datos y API

- [Consultas de lectura para Workbench](backend/database/consultas.sql) para revisar cuentas, recintos, visitas y eventos.
- **El [script original de reinicio](backend/database/red_patrimonial.sql) borra y vuelve a crear el esquema completo.** Úsalo únicamente para reiniciar una base de demostración que puedas descartar.
- [Modelo de datos y endpoints](backend/README.md), [colección de Postman](backend/postman/RedPatrimonial.postman_collection.json) y [Swagger local](http://localhost:8080/swagger-ui.html).

## Cómo se organiza Android

El código está en [com.arzobispado.redpatrimonial](app-android/app/src/main/java/com/arzobispado/redpatrimonial).

| Package | Responsabilidad |
| --- | --- |
| ui.screens, ui.components, ui.theme | Pantallas y componentes de Jetpack Compose, colores y tipografía |
| navigation | Destinos, rutas y navegación entre pantallas |
| viewmodel | Acciones del usuario, corrutinas y estado observable de cada pantalla |
| model | Estructuras de datos de la app |
| data.repository | Coordinación de las operaciones de datos |
| data.remote | Retrofit, métodos HTTP y DTO que Gson convierte a JSON y viceversa |
| data.local | Room, DAO y conversores para SQLite |
| util | Ubicación, cálculos geográficos, fechas y validaciones |

Al buscar recintos, BuscarScreen recibe la selección y ExplorarViewModel aplica los filtros. Compose actualiza la lista cuando cambia el estado. Para iniciar sesión, AuthViewModel coordina la operación con AuthRepository y Retrofit. En el backend, los controladores reciben las peticiones, los servicios aplican las reglas y los repositorios acceden a MySQL.

## Pruebas y firma

Desde la carpeta backend ejecuta `mvn test` con Maven o usa la tarea test de IntelliJ. Las pruebas usan JUnit 5 y H2. Desde app-android ejecuta `.\gradlew.bat testDebugUnitTest` en Windows para las pruebas de conversores, validaciones y cálculos geográficos con JUnit 4.

La compilación de desarrollo usa la firma debug de Android. Para release, Gradle lee un archivo local keystore.properties con storeFile, storePassword, keyAlias y keyPassword. Mantén el almacén de claves y sus contraseñas fuera de Git.
