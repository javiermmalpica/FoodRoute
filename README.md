# 🍽️ FoodRoute

**Proyecto Intermodular — Desarrollo de Aplicaciones Web (DAW)**

## 📌 Descripción del proyecto

FoodRoute es una aplicación web orientada al descubrimiento de restaurantes y al intercambio de experiencias gastronómicas entre usuarios.

El objetivo principal del proyecto es desarrollar una plataforma donde los usuarios puedan encontrar establecimientos, consultar opiniones, valorar restaurantes y compartir sus propias experiencias.

Este proyecto se desarrolla como parte del Proyecto Intermodular del Ciclo Formativo de Grado Superior en Desarrollo de Aplicaciones Web (DAW).

## 🚀 Funcionalidades implementadas

### Incremento 1 — Sprint 1

- **Listado de restaurantes:** consulta de establecimientos almacenados en MySQL.
- **Búsqueda por ciudad:** filtrado dinámico de restaurantes mediante JavaScript.
- **Registro de usuarios:** creación de cuentas con nombre, correo electrónico y contraseña.
- **Protección de contraseñas:** almacenamiento mediante hash BCrypt.
- **Validación de usuarios:** prevención del registro de correos electrónicos duplicados.
- **Inicio y cierre de sesión:** autenticación mediante sesiones HTTP.
- **Publicación de reseñas:** los usuarios autenticados pueden valorar restaurantes.
- **Valoraciones:** puntuaciones de 1 a 5 estrellas almacenadas en MySQL.
- **Consulta de reseñas:** visualización de los comentarios publicados por otros usuarios.
- **Puntuación media:** cálculo y visualización de la valoración media de cada restaurante.

### Incremento 2 — Sprint 2 (en desarrollo)

- **Pruebas automatizadas:** incorporación de pruebas unitarias, de controladores y de seguridad mediante JUnit, Mockito y MockMvc.
- **Protección CSRF:** incorporación de Spring Security para proteger las peticiones que modifican información.
- **Perfil personal:** consulta de los datos del usuario autenticado.
- **Edición del perfil:** modificación del nombre y de la ciudad del usuario.
- **Fecha de registro:** visualización de la fecha de creación de la cuenta.
- **Reseñas propias:** consulta del historial personal de reseñas, ordenado por fecha de publicación descendente.
- **Estadísticas personales:** visualización del número de reseñas publicadas y de la puntuación media otorgada por el usuario.
- **Privacidad del perfil:** acceso restringido mediante sesiones HTTP y exclusión del hash de la contraseña de las respuestas de la API.
- **Validaciones adicionales:** comprobación de los datos recibidos durante la actualización del perfil.
- **Diseño adaptable:** adaptación de la interfaz del perfil a dispositivos móviles.

## 🛠️ Tecnologías utilizadas

### Backend

- Java 25
- Spring Boot
- Spring Data JPA
- Hibernate
- Spring Security
- BCrypt
- API REST
- Maven

### Frontend

- HTML5
- CSS3
- JavaScript
- Fetch API

### Base de datos

- MySQL 8
- MySQL Workbench

### Pruebas automatizadas

- JUnit 5
- Mockito
- MockMvc
- Spring Boot Test
- Spring Security Test

### Herramientas de desarrollo

- IntelliJ IDEA
- Git y GitHub

## 🗂️ Estructura del proyecto

```text
foodroute/
├── foodroute.sql
├── pom.xml
├── README.md
├── mvnw
├── mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/foodroute/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   ├── service/
    │   │   └── FoodrouteApplication.java
    │   └── resources/
    │       ├── static/
    │       │   ├── index.html
    │       │   ├── styles.css
    │       │   └── app.js
    │       └── application.properties
    └── test/
        └── java/com/foodroute/
            ├── config/
            │   └── SecurityConfigTest.java
            ├── controller/
            │   ├── UsuarioControllerTest.java
            │   ├── RestauranteControllerTest.java
            │   └── ResenaControllerTest.java
            ├── service/
            │   ├── UsuarioServiceTest.java
            │   └── ResenaServiceTest.java
            └── FoodrouteApplicationTests.java
```

La aplicación sigue una arquitectura por capas que separa las responsabilidades de sus componentes:

- `config`: configuración de seguridad de la aplicación.
- `controller`: recepción de peticiones HTTP y gestión de respuestas de la API REST.
- `dto`: objetos utilizados para intercambiar información entre el cliente y el servidor.
- `model`: entidades relacionadas con las tablas de MySQL.
- `repository`: acceso y persistencia de datos mediante Spring Data JPA.
- `service`: lógica de negocio y validaciones.
- `static`: interfaz de usuario desarrollada con HTML, CSS y JavaScript.
- `test`: pruebas automatizadas de servicios, controladores, seguridad y carga del contexto de Spring Boot.

## ⚙️ Configuración y ejecución

### Requisitos

Para ejecutar el proyecto en un entorno local es necesario disponer de:

- JDK 25.
- MySQL 8.
- Maven o el Maven Wrapper incluido en el proyecto.
- Un IDE compatible con Java, como IntelliJ IDEA.
- Git para clonar el repositorio.

### Configuración de MySQL

La aplicación utiliza una base de datos denominada `foodroute`.

Para facilitar la instalación del proyecto, se incluye el archivo `foodroute.sql` en la raíz del repositorio. Este script permite crear la base de datos, sus tablas y tres restaurantes de ejemplo.

**Pasos para preparar la base de datos:**

1. Iniciar el servidor MySQL.
2. Abrir MySQL Workbench y conectarse con un usuario que tenga permisos para crear bases de datos y tablas.
3. Seleccionar **File → Open SQL Script...** y abrir el archivo `foodroute.sql`.
4. Ejecutar el script completo mediante el botón del rayo.
5. Comprobar que se ha creado la base de datos `foodroute`.

### Estructura de la base de datos

| Tabla | Descripción |
|---|---|
| `restaurantes` | Información de los establecimientos gastronómicos. |
| `usuarios` | Datos de las cuentas registradas y perfiles personales. |
| `resenas` | Opiniones y puntuaciones relacionadas con usuarios y restaurantes. |

La tabla `usuarios` contiene los siguientes campos:

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | BIGINT | Identificador único del usuario. |
| `nombre` | VARCHAR(100) | Nombre del usuario. |
| `email` | VARCHAR(150) | Correo electrónico único. |
| `ciudad` | VARCHAR(100) | Ciudad del usuario, de carácter opcional. |
| `password_hash` | VARCHAR(255) | Contraseña protegida mediante BCrypt. |
| `fecha_registro` | TIMESTAMP | Fecha de creación de la cuenta. |

El script incorpora tres restaurantes de ejemplo:

- La Pizza de Sevilla.
- El Rincón del Tapeo.
- Burger House.

### Migración desde el Sprint 1

Si la base de datos fue creada durante el Sprint 1, es necesario incorporar la nueva columna `ciudad` a la tabla `usuarios`.

Ejecutar la siguiente instrucción únicamente si dicha columna todavía no existe:

```sql
USE foodroute;

ALTER TABLE usuarios
ADD COLUMN ciudad VARCHAR(100) NULL AFTER email;
```

Para comprobar la estructura de la tabla:

```sql
DESCRIBE usuarios;
```

Esta modificación conserva los usuarios y las reseñas existentes.

En una instalación nueva no es necesario realizar esta migración, ya que el archivo `foodroute.sql` incorpora directamente la columna.

### Crear el usuario de conexión de la aplicación

Después de ejecutar el script, se debe crear un usuario de MySQL para la aplicación.

Desde MySQL Workbench, conectado con una cuenta administradora, se pueden ejecutar las siguientes instrucciones:

```sql
CREATE USER 'foodroute_app'@'127.0.0.1'
IDENTIFIED BY 'CAMBIAR_POR_UNA_CONTRASENA_SEGURA';

GRANT SELECT, INSERT, UPDATE, DELETE
ON foodroute.*
TO 'foodroute_app'@'127.0.0.1';
```

La contraseña mostrada es un valor de ejemplo y debe sustituirse por una contraseña propia.

Esa misma contraseña debe configurarse en la variable de entorno `DB_PASSWORD` utilizada por Spring Boot.

**Nota:** si el usuario `foodroute_app` ya existe en MySQL, no es necesario volver a crearlo; basta con comprobar que tiene los permisos correspondientes.

El proyecto utiliza `spring.jpa.hibernate.ddl-auto=validate`, por lo que Hibernate comprueba que las tablas existan y tengan la estructura esperada, pero no las crea ni las modifica automáticamente.

### Configuración de la conexión

En el archivo `src/main/resources/application.properties` se configura la conexión a MySQL.

La contraseña debe proporcionarse mediante la variable de entorno `DB_PASSWORD`, sin incluir credenciales privadas en el repositorio.

Ejemplo de configuración:

```properties
spring.application.name=foodroute
server.port=8081

spring.datasource.url=jdbc:mysql://127.0.0.1:3306/foodroute
spring.datasource.username=foodroute_app
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
```

**Para configurar `DB_PASSWORD` en IntelliJ IDEA:**

1. Abrir el proyecto en IntelliJ IDEA.
2. Acceder a **Run → Edit Configurations...**.
3. Seleccionar la configuración de ejecución `FoodrouteApplication`.
4. Localizar el apartado **Environment variables**.
5. Añadir la variable `DB_PASSWORD` con la contraseña del usuario `foodroute_app`.
6. Guardar la configuración.

No se deben incluir contraseñas reales en el código fuente ni en los archivos publicados en GitHub.

### Ejecución

1. Clonar el repositorio de GitHub:

```bash
git clone https://github.com/javiermmalpica/FoodRoute.git
```

2. Abrir el proyecto en IntelliJ IDEA.
3. Configurar el JDK 25.
4. Iniciar MySQL y ejecutar el script `foodroute.sql`.
5. Si se utiliza una base de datos del Sprint 1, comprobar si es necesario aplicar la migración.
6. Crear el usuario de conexión y configurar la variable `DB_PASSWORD`.
7. Ejecutar la clase `FoodrouteApplication`.
8. Abrir en el navegador:

**http://localhost:8081**

## 🔗 API REST

La aplicación dispone de endpoints para consultar restaurantes y gestionar usuarios, perfiles y reseñas.

| Método | Endpoint | Función | Requiere sesión | Requiere CSRF |
|---|---|---|---|---|
| GET | `/api/restaurantes` | Consultar restaurantes | No | No |
| GET | `/api/csrf` | Obtener el token CSRF | No | No |
| POST | `/api/usuarios/registro` | Registrar usuario | No | Sí |
| POST | `/api/usuarios/login` | Iniciar sesión | No | Sí |
| POST | `/api/usuarios/logout` | Cerrar sesión | No | Sí |
| GET | `/api/usuarios/sesion` | Comprobar sesión | Sí | No |
| GET | `/api/usuarios/perfil` | Consultar el perfil personal | Sí | No |
| PUT | `/api/usuarios/perfil` | Actualizar el perfil personal | Sí | Sí |
| POST | `/api/resenas` | Publicar una reseña | Sí | Sí |
| GET | `/api/resenas/restaurante/{restauranteId}` | Consultar las reseñas de un restaurante | No | No |
| GET | `/api/resenas/mis-resenas` | Consultar las reseñas propias | Sí | No |

### Ejemplo de actualización del perfil

**Petición:**

```http
PUT /api/usuarios/perfil
Content-Type: application/json
X-CSRF-TOKEN: TOKEN_CSRF_VALIDO
```

```json
{
    "nombre": "Usuario Actualizado",
    "ciudad": "Huelva"
}
```

**Respuesta de ejemplo (HTTP 200):**

```json
{
    "id": 1,
    "nombre": "Usuario Actualizado",
    "email": "usuario@example.com",
    "ciudad": "Huelva",
    "fechaRegistro": "2026-12-16T10:00:00"
}
```

La petición debe incluir la cookie de sesión correspondiente al usuario autenticado.

El correo electrónico y la contraseña no pueden modificarse mediante este endpoint.

### Códigos de respuesta HTTP

| Código | Significado |
|---|---|
| 200 OK | Consulta u operación realizada correctamente. |
| 201 Created | Usuario o reseña creados correctamente. |
| 400 Bad Request | Datos inválidos o errores de validación. |
| 401 Unauthorized | Usuario no autenticado o credenciales incorrectas. |
| 403 Forbidden | Token CSRF ausente o inválido. |

## 🔐 Seguridad

Durante el Sprint 2 se ha reforzado la seguridad mediante la incorporación de Spring Security.

### Protección de contraseñas

Las contraseñas se almacenan mediante hash BCrypt y nunca se devuelven en las respuestas del perfil.

### Gestión de sesiones

La autenticación se realiza mediante sesiones HTTP.

El identificador del usuario autenticado se almacena en la sesión mediante el atributo `usuarioId`.

Las operaciones personales utilizan este identificador en lugar de confiar en identificadores de usuario proporcionados por el cliente.

Al iniciar sesión correctamente, se invalida la sesión anterior, si existe, y se establece una nueva sesión.

Al cerrar sesión, se invalida la sesión activa.

### Protección CSRF

La aplicación utiliza la protección CSRF de Spring Security para las peticiones que modifican información.

El frontend obtiene el token mediante el endpoint:

```http
GET /api/csrf
```

Posteriormente, incorpora el token a las peticiones correspondientes mediante la cabecera:

```http
X-CSRF-TOKEN
```

Las peticiones protegidas realizadas sin un token válido son rechazadas con un código HTTP 403.

El frontend incluye una función reutilizable denominada `fetchConCsrf()` para facilitar el envío de estas peticiones.

La comprobación de la autenticación y del acceso a los datos personales continúa realizándose mediante las sesiones HTTP en los controladores.

### Validación del perfil

- El nombre es obligatorio y debe contener entre 1 y 100 caracteres.
- La ciudad es opcional y no puede superar los 100 caracteres.
- Se eliminan los espacios sobrantes de los datos introducidos.
- Una ciudad vacía se almacena como un valor nulo.
- El perfil únicamente puede consultarse y modificarse mediante una sesión autenticada.
- El identificador del usuario, el correo electrónico y la contraseña no se modifican desde el formulario del perfil.

## ✅ Pruebas realizadas

### Pruebas funcionales del Sprint 1

Durante el desarrollo del primer incremento se han comprobado:

- La conexión entre Spring Boot y MySQL.
- La ejecución del script SQL y la creación de las tablas.
- La recuperación de restaurantes mediante la API REST.
- El funcionamiento del buscador por ciudad.
- El registro y almacenamiento de usuarios.
- El formato BCrypt de las contraseñas almacenadas.
- La detección de correos electrónicos duplicados.
- La persistencia del inicio de sesión.
- El cierre de sesión.
- El rechazo de publicaciones de reseñas sin autenticación.
- El almacenamiento de reseñas y sus relaciones en MySQL.
- La recuperación y visualización de valoraciones y comentarios.
- El cálculo y la visualización de la puntuación media de los restaurantes.

### Pruebas funcionales del Sprint 2

Durante el desarrollo del segundo incremento se han comprobado:

- La generación del token CSRF.
- El funcionamiento de las operaciones protegidas mediante CSRF.
- El rechazo de peticiones con tokens ausentes o inválidos.
- La consulta del perfil de un usuario autenticado.
- El rechazo del acceso al perfil sin autenticación.
- La modificación del nombre y de la ciudad.
- La persistencia de los cambios en MySQL.
- Las validaciones de los campos del perfil.
- La consulta del historial personal de reseñas.
- La separación de las reseñas de distintos usuarios.
- La ordenación descendente de las reseñas propias.
- El comportamiento del perfil de usuarios sin reseñas.
- El cálculo de las estadísticas personales.
- La limpieza de los datos personales de la interfaz al cerrar sesión.
- La adaptación del perfil a dispositivos móviles.

Se han superado satisfactoriamente las 23 pruebas funcionales realizadas específicamente sobre el módulo de perfiles.

### Pruebas automatizadas

Durante el Sprint 2 se han incorporado pruebas automatizadas utilizando JUnit, Mockito, MockMvc y Spring Security Test.

Las pruebas permiten comprobar la lógica de negocio, las respuestas HTTP, las validaciones, la autenticación y la protección CSRF.

| Clase de prueba | Pruebas | Superadas |
|---|---:|---:|
| UsuarioServiceTest | 25 | 25 |
| ResenaServiceTest | 20 | 20 |
| UsuarioControllerTest | 19 | 19 |
| ResenaControllerTest | 16 | 16 |
| RestauranteControllerTest | 4 | 4 |
| SecurityConfigTest | 21 | 21 |
| FoodrouteApplicationTests | 1 | 1 |
| **Total** | **106** | **106** |

**Última ejecución conjunta verificada:** 16/12/2026.

**Resultado:** 106 pruebas superadas y 0 fallos.

### Evolución de las pruebas automatizadas

| Fase del desarrollo | Pruebas acumuladas |
|---|---:|
| Inicio del Sprint 2 | 1 |
| Incorporación de pruebas de servicios y controladores | 55 |
| Incorporación de la protección CSRF | 68 |
| Incorporación del módulo de perfiles | 106 |

### Ejecutar las pruebas desde IntelliJ IDEA

1. Iniciar MySQL.
2. Comprobar que el esquema de la base de datos está actualizado.
3. Configurar la variable de entorno `DB_PASSWORD` en la configuración de ejecución de las pruebas.
4. Localizar el paquete `com.foodroute` dentro de `src/test/java`.
5. Hacer clic derecho sobre el paquete.
6. Seleccionar **Run 'All in foodroute'** o la opción equivalente para ejecutar todas las pruebas del paquete.

Las pruebas unitarias de servicios y controladores utilizan dependencias simuladas mediante Mockito.

Las pruebas de seguridad cargan el contexto de Spring Boot y utilizan los filtros de Spring Security, con determinados servicios y repositorios simulados.

La ejecución conjunta requiere una conexión disponible a MySQL debido a las pruebas que cargan el contexto de la aplicación.

### Ejecutar las pruebas mediante Maven

Con el JDK 25 seleccionado, MySQL iniciado y la variable de entorno `DB_PASSWORD` configurada en la terminal, ejecutar desde la raíz del proyecto:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd test
```

**Linux o macOS:**

```bash
./mvnw test
```

## 📈 Próximas mejoras

Durante el resto del Sprint 2 y los siguientes incrementos está previsto incorporar:

- Roles de usuario y perfiles de establecimientos.
- Gestión de restaurantes.
- Filtros de búsqueda avanzados.
- Restaurantes favoritos.
- Edición y eliminación de reseñas propias.
- Mapas interactivos mediante Leaflet y OpenStreetMap.
- Fotografías de restaurantes y experiencias gastronómicas.
- Rutas gastronómicas.
- Funcionalidades sociales.
- Mejoras adicionales de seguridad y diseño adaptable.
- Ampliación progresiva de las pruebas automatizadas.

## 📚 Estado del proyecto

### Incremento 1 — Sprint 1 (completado)

Se ha desarrollado una primera versión funcional de FoodRoute centrada en el listado de restaurantes, el registro y autenticación de usuarios y la publicación y consulta de reseñas.

Además, se ha incorporado un script SQL para facilitar la preparación de la base de datos y la ejecución del proyecto en otros equipos.

### Incremento 2 — Sprint 2 (en desarrollo)

Hasta el momento se han incorporado pruebas automatizadas, protección CSRF y un módulo de perfiles personales que permite consultar y editar los datos del usuario, visualizar sus estadísticas y acceder a su historial de reseñas.

Se ha actualizado el esquema de la base de datos para almacenar la ciudad de los usuarios.

La última ejecución conjunta ha finalizado satisfactoriamente con 106 pruebas automatizadas superadas.

El proyecto continúa en desarrollo y las funcionalidades previstas se incorporarán progresivamente durante el resto del incremento.

## 👨‍💻 Autor

Proyecto académico desarrollado por Javier Martínez Malpica.

**Ciclo Formativo:** Grado Superior en Desarrollo de Aplicaciones Web (DAW).

**Centro educativo:** CESUR.

**Repositorio:** https://github.com/javiermmalpica/FoodRoute