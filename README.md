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
- **Publicación de reseñas:** los usuarios autenticados pueden valorar restaurantes (desde el Sprint 2, únicamente las cuentas particulares).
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
- **Sistema de roles:** registro de cuentas particulares (`USUARIO`) y comerciales (`ESTABLECIMIENTO`).
- **Interfaz según el rol:** identificación del tipo de cuenta en la sesión y el perfil; formulario de publicación de reseñas reservado a usuarios particulares.
- **Autorización en el backend:** comprobación del rol en el controlador y en el servicio de reseñas.
- **Validación de roles:** rechazo de roles desconocidos, nulos y valores numéricos, incluso cuando se envían como texto.
- **Modelo de propiedad:** relación opcional entre restaurantes y sus propietarios.
- **Gestión de restaurantes propios (CRUD):** alta, consulta, edición y eliminación desde un panel privado exclusivo de establecimientos.
- **Autorización por propiedad:** cada establecimiento únicamente puede gestionar sus propios restaurantes; el propietario se asigna a partir de la sesión autenticada.
- **Validación de restaurantes:** comprobación de campos obligatorios, longitudes máximas y normalización de espacios en el servidor, complementada con validaciones HTML5 y JavaScript.
- **Protección de reseñas:** bloqueo de la eliminación de restaurantes con reseñas asociadas y tratamiento de conflictos de integridad referencial.
- **Sincronización del catálogo:** actualización del listado público, filtro por ciudad y selector de reseñas tras las operaciones CRUD.
- **Panel de gestión:** contador, formularios reutilizables, confirmación de eliminación, mensajes de estado y limpieza de datos al cerrar sesión.

## 🛠️ Tecnologías utilizadas

### Backend

- Java 25
- Spring Boot
- Spring Data JPA
- Hibernate
- Spring Security
- Jackson 3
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
    │   │   │   ├── CsrfController.java
    │   │   │   ├── UsuarioController.java
    │   │   │   ├── RestauranteController.java
    │   │   │   └── ResenaController.java
    │   │   ├── dto/
    │   │   │   ├── RestauranteRequest.java
    │   │   │   ├── RestauranteResponse.java
    │   │   │   └── ...
    │   │   ├── model/
    │   │   ├── repository/
    │   │   ├── service/
    │   │   │   ├── UsuarioService.java
    │   │   │   ├── ResenaService.java
    │   │   │   └── RestauranteService.java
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
            │   ├── RestauranteServiceTest.java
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
- MySQL 8.0.16 o posterior (para la aplicación efectiva de restricciones CHECK).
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
| `rol` | VARCHAR(20) | Obligatorio; `USUARIO` por defecto o `ESTABLECIMIENTO`. |
| `password_hash` | VARCHAR(255) | Contraseña protegida mediante BCrypt. |
| `fecha_registro` | TIMESTAMP | Fecha de creación de la cuenta. |

La restricción `chk_usuario_rol` limita los roles admitidos. La tabla `restaurantes` incorpora `propietario_id` (`BIGINT`, opcional), con la clave foránea `fk_restaurante_propietario` hacia `usuarios.id`. Un usuario puede estar relacionado con varios restaurantes y cada restaurante tiene como máximo un propietario. El backend de gestión comprueba que el propietario sea una cuenta de tipo `ESTABLECIMIENTO`. Los restaurantes de ejemplo sin propietario se pueden consultar públicamente, pero no gestionar desde cuentas comerciales.

El orden de creación de las tablas es `usuarios`, `restaurantes` y `resenas`.

El script incorpora tres restaurantes de ejemplo, sin propietario asignado:

- La Pizza de Sevilla.
- El Rincón del Tapeo.
- Burger House.

### Migración desde versiones anteriores

En una instalación nueva no es necesario aplicar estas migraciones: `foodroute.sql` incorpora la estructura actual. `CREATE TABLE IF NOT EXISTS` no actualiza tablas existentes.

Antes de migrar una base de datos existente, realizar una copia de seguridad y comprobar su estructura:

```sql
USE foodroute;
DESCRIBE usuarios;
DESCRIBE restaurantes;
SHOW CREATE TABLE usuarios;
SHOW CREATE TABLE restaurantes;
```

Si falta la columna `ciudad` (versiones del Sprint 1), ejecutar:

```sql
ALTER TABLE usuarios
ADD COLUMN ciudad VARCHAR(100) NULL AFTER email;
```

Si falta la columna `rol` y su restricción, ejecutar:

```sql
ALTER TABLE usuarios
    ADD COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO' AFTER ciudad,
    ADD CONSTRAINT chk_usuario_rol
        CHECK (rol IN ('USUARIO', 'ESTABLECIMIENTO'));
```

Si falta la columna `propietario_id` y su clave foránea, ejecutar:

```sql
ALTER TABLE restaurantes
    ADD COLUMN propietario_id BIGINT NULL,
    ADD CONSTRAINT fk_restaurante_propietario
        FOREIGN KEY (propietario_id) REFERENCES usuarios(id);
```

Cada bloque debe ejecutarse únicamente si faltan sus elementos. Si una migración se aplicó parcialmente, añadir solo los elementos pendientes. Los usuarios existentes reciben el rol `USUARIO` al añadir la columna y los restaurantes existentes conservan sus datos con propietario nulo. No es necesario eliminar tablas ni registros.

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

spring.jackson.datatype.enum.fail-on-numbers-for-enums=true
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
5. Si se utiliza una base de datos de una versión anterior, aplicar únicamente las migraciones pendientes.
6. Crear el usuario de conexión y configurar la variable `DB_PASSWORD`.
7. Ejecutar la clase `FoodrouteApplication`.
8. Abrir en el navegador:

**http://localhost:8081**

## 🔗 API REST

La aplicación dispone de 15 endpoints para consultar y gestionar restaurantes, usuarios, perfiles y reseñas.

| Método | Endpoint | Función | Requiere sesión | Requiere CSRF |
|---|---|---|---|---|
| GET | `/api/restaurantes` | Consultar restaurantes | No | No |
| GET | `/api/restaurantes/mis-restaurantes` | Consultar restaurantes propios (ESTABLECIMIENTO) | Sí | No |
| POST | `/api/restaurantes` | Crear restaurante (ESTABLECIMIENTO) | Sí | Sí |
| PUT | `/api/restaurantes/{id}` | Actualizar restaurante propio (ESTABLECIMIENTO) | Sí | Sí |
| DELETE | `/api/restaurantes/{id}` | Eliminar restaurante propio sin reseñas (ESTABLECIMIENTO) | Sí | Sí |
| GET | `/api/csrf` | Obtener el token CSRF | No | No |
| POST | `/api/usuarios/registro` | Registrar cuenta particular o comercial | No | Sí |
| POST | `/api/usuarios/login` | Iniciar sesión | No | Sí |
| POST | `/api/usuarios/logout` | Cerrar sesión | No | Sí |
| GET | `/api/usuarios/sesion` | Comprobar sesión y recuperar el rol | Sí | No |
| GET | `/api/usuarios/perfil` | Consultar el perfil personal | Sí | No |
| PUT | `/api/usuarios/perfil` | Actualizar el perfil personal | Sí | Sí |
| POST | `/api/resenas` | Publicar una reseña (solo rol USUARIO) | Sí | Sí |
| GET | `/api/resenas/restaurante/{restauranteId}` | Consultar las reseñas de un restaurante | No | No |
| GET | `/api/resenas/mis-resenas` | Consultar las reseñas propias | Sí | No |

### Ejemplo de registro con rol

```json
{
    "nombre": "Establecimiento Ejemplo",
    "email": "establecimiento@example.com",
    "password": "CONTRASENA_DE_EJEMPLO",
    "rol": "ESTABLECIMIENTO"
}
```

Enviar mediante `POST /api/usuarios/registro` con `Content-Type: application/json`, token CSRF válido y la cookie de sesión asociada al token. El rol omitido se interpreta como `USUARIO`; un rol explícitamente nulo o inválido devuelve HTTP 400. La respuesta de registro conserva el mensaje y el identificador de la cuenta creada (HTTP 201).

El inicio de sesión devuelve `mensaje`, `usuarioId` y `rol`. La consulta `GET /api/usuarios/sesion` devuelve, cuando existe una sesión válida:

```json
{
    "autenticado": true,
    "usuarioId": 1,
    "rol": "USUARIO"
}
```

Si no existe una sesión válida, devuelve HTTP 401 con `autenticado: false`.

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

El correo electrónico, la contraseña y el rol no pueden modificarse mediante este endpoint.

### Ejemplo de creación de un restaurante

**Petición:**

```http
POST /api/restaurantes
Content-Type: application/json
X-CSRF-TOKEN: TOKEN_CSRF_VALIDO
```

```json
{
    "nombre": "Restaurante Ejemplo",
    "ciudad": "Huelva",
    "categoria": "Tapas",
    "descripcion": "Cocina tradicional andaluza",
    "direccion": "Calle de ejemplo, 10"
}
```

**Respuesta de ejemplo (HTTP 201):**

```json
{
    "id": 4,
    "nombre": "Restaurante Ejemplo",
    "ciudad": "Huelva",
    "categoria": "Tapas",
    "descripcion": "Cocina tradicional andaluza",
    "direccion": "Calle de ejemplo, 10"
}
```

La petición requiere una sesión de establecimiento y un token CSRF válido asociado a ella. El identificador del propietario se obtiene de la sesión, no del cuerpo JSON. Los DTO `RestauranteRequest` y `RestauranteResponse` no exponen los datos del propietario.

La actualización utiliza el mismo formato JSON mediante `PUT /api/restaurantes/{id}` y devuelve HTTP 200. La consulta privada devuelve una lista ordenada por nombre, incluso si está vacía. La eliminación mediante `DELETE /api/restaurantes/{id}` devuelve HTTP 204 sin cuerpo cuando se completa correctamente. Los restaurantes ajenos, sin propietario o inexistentes se rechazan con HTTP 403 en las operaciones de gestión por identificador. Los restaurantes con reseñas asociadas no se eliminan (HTTP 409).

### Códigos de respuesta HTTP

| Código | Significado |
|---|---|
| 200 OK | Consulta u operación realizada correctamente. |
| 201 Created | Usuario, reseña o restaurante creados correctamente. |
| 204 No Content | Restaurante eliminado correctamente, sin cuerpo de respuesta. |
| 400 Bad Request | Datos inválidos o errores de validación. |
| 401 Unauthorized | Usuario no autenticado o credenciales incorrectas. |
| 403 Forbidden | Token CSRF ausente o inválido, rol sin permisos o falta de propiedad del restaurante. |
| 409 Conflict | Eliminación impedida por reseñas asociadas u otro conflicto de integridad referencial. |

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

### Roles y autorización

| Operación disponible | Visitante | USUARIO | ESTABLECIMIENTO |
|---|---|---|---|
| Consultar restaurantes y reseñas públicas | Sí | Sí | Sí |
| Consultar y editar el perfil propio | No | Sí | Sí |
| Consultar el historial propio de reseñas | No | Sí | Sí |
| Publicar reseñas | No | Sí | No |
| Consultar restaurantes propios | No | No | Sí |
| Crear restaurantes | No | No | Sí |
| Editar restaurantes propios | No | No | Sí |
| Eliminar restaurantes propios sin reseñas asociadas | No | No | Sí |

La gestión de restaurantes propios está implementada. El registro comercial no permite apropiarse de restaurantes existentes.

`RestauranteController` comprueba la sesión y transmite el identificador autenticado a `RestauranteService`. Este servicio verifica el rol almacenado y, para editar o eliminar, consulta el restaurante mediante su identificador y el del propietario. La propiedad no se modifica durante una edición. El repositorio limita el listado privado a los restaurantes del establecimiento autenticado.

El frontend adapta la interfaz al rol, pero la autorización efectiva se realiza en el servidor. `ResenaController` recupera el identificador desde la sesión y consulta el rol almacenado a través de `UsuarioService`. `ResenaService` vuelve a comprobar el rol antes de consultar el restaurante y guardar una reseña. Una cuenta sin permisos recibe HTTP 403; una sesión no válida recibe HTTP 401 en la comprobación de sesión y en el control de publicación.

Jackson 3 rechaza los roles numéricos mediante `spring.jackson.datatype.enum.fail-on-numbers-for-enums=true`. Se ha verificado el rechazo de `1`, `"1"` y `"ADMIN"`. El servicio de registro rechaza el rol nulo. Los valores admitidos son `USUARIO` y `ESTABLECIMIENTO`.

### Validación del perfil

- El nombre es obligatorio y debe contener entre 1 y 100 caracteres.
- La ciudad es opcional y no puede superar los 100 caracteres.
- Se eliminan los espacios sobrantes de los datos introducidos.
- Una ciudad vacía se almacena como un valor nulo.
- El perfil únicamente puede consultarse y modificarse mediante una sesión autenticada.
- El identificador del usuario, el correo electrónico y la contraseña no se modifican desde el formulario del perfil.

### Validación y gestión de restaurantes

| Campo | Obligatorio | Longitud máxima |
|---|---|---:|
| Nombre | Sí | 100 caracteres |
| Ciudad | Sí | 100 caracteres |
| Categoría | Sí | 100 caracteres |
| Descripción | No | 2000 caracteres |
| Dirección | No | 200 caracteres |

El servicio elimina espacios sobrantes y convierte los campos opcionales vacíos en `null`. Los identificadores de restaurante nulos o no positivos se rechazan. Las operaciones de escritura son transaccionales. Antes de eliminar un restaurante se comprueba si tiene reseñas; además, se trata el error de integridad que pueda producirse al ejecutar la eliminación en la base de datos.

El panel privado permite crear, editar y eliminar restaurantes, con confirmación previa del borrado. Las tarjetas utilizan `textContent` para mostrar datos como texto, evitando interpretarlos como HTML. Se deshabilitan controles durante las operaciones y se utiliza un contador de versión para descartar respuestas antiguas del panel. Al cerrar sesión se limpian los campos, el identificador de edición, el listado y el contador.

El catálogo y el selector de reseñas comparten los datos recuperados de la API. Se conserva el filtro de ciudad al actualizar el catálogo y la selección del restaurante si sigue disponible. El panel incorpora estilos adaptables; su comprobación visual específica en móviles queda pendiente.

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

Además, se han superado las 21 comprobaciones funcionales de roles y autorización (14 de registro y gestión de roles y 7 de autorización): registro de ambos tipos de cuenta, persistencia del rol, recuperación de sesión, adaptación de la interfaz, rechazo de roles inválidos, publicación permitida a particulares y bloqueada a establecimientos y visitantes, protección CSRF, lectura pública y verificación final de los registros en MySQL.

### Pruebas funcionales del CRUD de restaurantes

- **Backend:** 36 comprobaciones superadas, incluyendo consultas, creación, edición, eliminación, validaciones, permisos, propiedad, CSRF y verificaciones en MySQL.
- **Frontend:** 16 pruebas ejecutadas y superadas de 17 planificadas. Se verificaron el acceso según el rol, listado privado, creación, edición, sincronización del catálogo, cancelación y confirmación de eliminación, protección de reseñas asociadas, validaciones, persistencia, aislamiento de cuentas, selector de reseñas, acceso de visitantes y limpieza al cerrar sesión.
- **Prueba omitida:** comprobación visual específica del diseño responsive del panel CRUD. No se contabiliza como superada.
- **Corrección visual:** diferenciación del botón Eliminar mediante estilos CSS, comprobada posteriormente.

### Pruebas automatizadas

Durante el Sprint 2 se han incorporado pruebas automatizadas utilizando JUnit, Mockito, MockMvc y Spring Security Test.

Las pruebas permiten comprobar la lógica de negocio, las respuestas HTTP, las validaciones, la autenticación y la protección CSRF.

| Clase de prueba | Pruebas | Superadas |
|---|---:|---:|
| UsuarioServiceTest | 33 | 33 |
| ResenaServiceTest | 23 | 23 |
| UsuarioControllerTest | 23 | 23 |
| ResenaControllerTest | 20 | 20 |
| RestauranteServiceTest | 37 | 37 |
| RestauranteControllerTest | 31 | 31 |
| SecurityConfigTest | 52 | 52 |
| FoodrouteApplicationTests | 1 | 1 |
| **Total** | **220** | **220** |

**Última ejecución conjunta verificada:** 18/12/2026.

**Resultado:** 220 pruebas superadas y 0 fallos (1,628 segundos según IntelliJ IDEA; código de salida 0).

El módulo CRUD aporta 85 nuevas pruebas: 37 del servicio, 27 del controlador y 21 de seguridad. Las 135 anteriores se mantienen. Las pruebas del servicio utilizan repositorios simulados; las del controlador simulan el servicio, y las de seguridad ejecutan la cadena de filtros de Spring Security con servicios simulados. Estos resultados no equivalen a una auditoría de seguridad exhaustiva ni a una prueba de cobertura completa del código.

### Evolución de las pruebas automatizadas

| Fase del desarrollo | Pruebas acumuladas |
|---|---:|
| Inicio del Sprint 2 | 1 |
| Incorporación de pruebas de servicios y controladores | 55 |
| Incorporación de la protección CSRF | 68 |
| Incorporación del módulo de perfiles | 106 |
| Sistema de roles y autorización | 135 |
| Gestión CRUD de restaurantes | 220 |

### Ejecutar las pruebas desde IntelliJ IDEA

1. Iniciar MySQL.
2. Comprobar que el esquema de la base de datos está actualizado.
3. Configurar la variable de entorno `DB_PASSWORD` en la configuración JUnit que ejecuta todas las pruebas (es independiente de la configuración de la aplicación y de las clases individuales).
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

Se ha actualizado el esquema de la base de datos para almacenar la ciudad y el rol de los usuarios y la relación opcional de propiedad de los restaurantes. Se han incorporado las cuentas comerciales y la autorización de publicación de reseñas. La gestión de restaurantes propios está implementada mediante un panel privado y cuatro endpoints adicionales, con validación de datos, autorización por propiedad, protección CSRF y restricciones de eliminación.

La última ejecución conjunta ha finalizado satisfactoriamente con 220 pruebas automatizadas superadas el 18/12/2026. El módulo CRUD cuenta además con 36 comprobaciones funcionales de backend y 16 pruebas funcionales de frontend superadas. La comprobación visual responsive específica del CRUD queda pendiente.

El proyecto continúa en desarrollo y las funcionalidades previstas se incorporarán progresivamente durante el resto del incremento. El script actualizado está preparado para instalaciones nuevas; queda pendiente verificarlo sobre una base de datos vacía.

## 👨‍💻 Autor

Proyecto académico desarrollado por Javier Martínez Malpica.

**Ciclo Formativo:** Grado Superior en Desarrollo de Aplicaciones Web (DAW).

**Centro educativo:** CESUR.

**Repositorio:** https://github.com/javiermmalpica/FoodRoute
