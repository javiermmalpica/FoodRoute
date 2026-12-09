# 🍽️ FoodRoute

**Proyecto Intermodular — Desarrollo de Aplicaciones Web (DAW)**

## 📌 Descripción del proyecto

FoodRoute es una aplicación web orientada al descubrimiento de restaurantes y al intercambio de experiencias gastronómicas entre usuarios.

El objetivo principal del proyecto es desarrollar una plataforma donde los usuarios puedan encontrar establecimientos, consultar opiniones, valorar restaurantes y compartir sus propias experiencias.

Este proyecto se desarrolla como parte del Proyecto Intermodular del Ciclo Formativo de Grado Superior en Desarrollo de Aplicaciones Web (DAW).

## 🚀 Funcionalidades implementadas

Durante el primer incremento del proyecto se han desarrollado las siguientes funcionalidades:

- **Listado de restaurantes:** consulta de establecimientos almacenados en MySQL.
- **Búsqueda por ciudad:** filtrado dinámico de restaurantes mediante JavaScript.
- **Registro de usuarios:** creación de cuentas con nombre, correo electrónico y contraseña.
- **Protección de contraseñas:** almacenamiento mediante hash BCrypt.
- **Validación de usuarios:** prevención del registro de correos electrónicos duplicados.
- **Inicio y cierre de sesión:** autenticación básica mediante sesiones HTTP.
- **Publicación de reseñas:** los usuarios autenticados pueden valorar restaurantes.
- **Valoraciones:** puntuaciones de 1 a 5 estrellas almacenadas en MySQL.
- **Consulta de reseñas:** visualización de los comentarios publicados por otros usuarios.
- **Puntuación media:** cálculo y visualización de la valoración media de cada restaurante.

## 🛠️ Tecnologías utilizadas

### Backend
- Java 25
- Spring Boot
- Spring Data JPA
- Hibernate
- API REST
- Maven

### Frontend
- HTML5
- CSS3
- JavaScript

### Base de datos
- MySQL
- MySQL Workbench

### Herramientas de desarrollo
- IntelliJ IDEA
- Git y GitHub

## 🗂️ Estructura del proyecto

```text
foodroute/
├── foodroute.sql
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/foodroute/
        │   ├── controller/
        │   ├── dto/
        │   ├── model/
        │   ├── repository/
        │   ├── service/
        │   └── FoodrouteApplication.java
        └── resources/
            ├── static/
            │   ├── index.html
            │   ├── styles.css
            │   └── app.js
            └── application.properties
```

La aplicación sigue una estructura por capas que separa los controladores, la lógica de negocio, los repositorios y las entidades de la base de datos.

## ⚙️ Configuración y ejecución

### Requisitos

Para ejecutar el proyecto en un entorno local es necesario disponer de:

- JDK 25.
- MySQL.
- Maven o el Maven Wrapper incluido en el proyecto.
- Un IDE compatible con Java, como IntelliJ IDEA.

### Configuración de MySQL

La aplicación utiliza una base de datos denominada `foodroute`.

Para facilitar la instalación del proyecto, se incluye el archivo `foodroute.sql` en la raíz del repositorio. Este script permite crear la base de datos, sus tablas y tres restaurantes de ejemplo.

**Pasos para preparar la base de datos:**

1. Iniciar el servidor MySQL.
2. Abrir MySQL Workbench y conectarse con un usuario que tenga permisos para crear bases de datos y tablas.
3. Seleccionar **File → Open SQL Script...** y abrir el archivo `foodroute.sql`.
4. Ejecutar el script completo mediante el botón del rayo.
5. Comprobar que se ha creado la base de datos `foodroute` con las siguientes tablas:
    - `restaurantes`: información de los establecimientos.
    - `usuarios`: información de las cuentas registradas.
    - `resenas`: opiniones y puntuaciones relacionadas con usuarios y restaurantes.

El script incorpora tres restaurantes de ejemplo: La Pizza de Sevilla, El Rincón del Tapeo y Burger House.

### Crear el usuario de conexión de la aplicación

Después de ejecutar el script, se debe crear un usuario de MySQL para la aplicación. Desde MySQL Workbench, conectado con una cuenta administradora, se pueden ejecutar las siguientes instrucciones:

```sql
CREATE USER 'foodroute_app'@'127.0.0.1'
IDENTIFIED BY 'CAMBIAR_POR_UNA_CONTRASENA_SEGURA';

GRANT SELECT, INSERT, UPDATE, DELETE
ON foodroute.*
TO 'foodroute_app'@'127.0.0.1';
```

La contraseña mostrada es un valor de ejemplo y debe sustituirse por una contraseña propia. Esa misma contraseña debe configurarse en la variable de entorno `DB_PASSWORD` utilizada por Spring Boot.

**Nota:** si el usuario `foodroute_app` ya existe en MySQL, no es necesario volver a crearlo; basta con comprobar que tiene los permisos correspondientes.

El proyecto utiliza `spring.jpa.hibernate.ddl-auto=validate`, por lo que Hibernate comprueba que las tablas existan y tengan la estructura esperada, pero no las crea automáticamente.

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

1. Clonar el repositorio de GitHub.
2. Abrir el proyecto en IntelliJ IDEA.
3. Iniciar MySQL y ejecutar el script `foodroute.sql`.
4. Crear el usuario de conexión y configurar la variable `DB_PASSWORD`.
5. Ejecutar la clase `FoodrouteApplication`.
6. Abrir en el navegador:

**http://localhost:8081**

## 🔗 API REST

La aplicación dispone de endpoints para consultar restaurantes y gestionar usuarios y reseñas.

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/restaurantes` | Consultar restaurantes |
| POST | `/api/usuarios/registro` | Registrar usuario |
| POST | `/api/usuarios/login` | Iniciar sesión |
| POST | `/api/usuarios/logout` | Cerrar sesión |
| GET | `/api/usuarios/sesion` | Comprobar sesión |
| POST | `/api/resenas` | Publicar una reseña |
| GET | `/api/resenas/restaurante/{restauranteId}` | Consultar las reseñas de un restaurante |

## ✅ Pruebas realizadas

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

Las pruebas realizadas en este incremento son principalmente manuales y funcionales.

## 📈 Próximas mejoras

En futuras iteraciones está previsto incorporar:

- Perfiles de usuario más completos.
- Perfiles de establecimientos.
- Gestión de restaurantes.
- Fotografías de restaurantes y platos.
- Filtros de búsqueda avanzados.
- Rutas gastronómicas con mapas.
- Funcionalidades sociales, como seguidores y publicaciones.
- Mejoras de seguridad y diseño adaptable.
- Ampliación de las pruebas automatizadas.

## 📚 Estado del proyecto

**Incremento 1 — Sprint 1**

Se ha desarrollado una primera versión funcional de FoodRoute centrada en el listado de restaurantes, el registro y autenticación básica de usuarios y la publicación y consulta de reseñas.

Además, se ha incorporado un script SQL para facilitar la preparación de la base de datos y la ejecución del proyecto en otros equipos.

El proyecto continúa en desarrollo y las funcionalidades previstas se incorporarán progresivamente en los siguientes incrementos.

## 👨‍💻 Autor

Proyecto académico desarrollado por Javier Martínez Malpica.

**Ciclo Formativo:** Grado Superior en Desarrollo de Aplicaciones Web (DAW).

**Centro educativo:** CESUR.