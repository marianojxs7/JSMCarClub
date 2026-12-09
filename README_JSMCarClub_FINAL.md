# JSMCarClub

**Proyecto final – Desarrollo Web y Patrones**  
**Universidad Fidélitas**

JSMCarClub es una aplicación web para la publicación, consulta y administración de vehículos. Permite a los visitantes explorar el catálogo, buscar y filtrar vehículos, consultar fotografías y detalles, comparar opciones y registrarse. Los clientes pueden administrar sus favoritos y su perfil. Los usuarios con permisos administrativos gestionan vehículos, fotografías, marcas, tipos, usuarios y publicaciones Premium.

La plataforma funciona como un catálogo e intermediario de contacto: no incluye carrito de compras ni una pasarela de pago bancaria. Las operaciones Premium se registran administrativamente después de confirmar el pago por un medio externo.

---

## 1. Tecnologías

| Tecnología | Uso en el proyecto |
|---|---|
| Java 26 | Lenguaje principal. |
| Spring Boot 4.1.1 | Configuración y ejecución de la aplicación web. |
| Spring MVC | Enrutamiento y controladores HTTP. |
| Spring Security | Autenticación, autorización y protección de rutas. |
| Spring Data JPA | Repositorios para consultar y persistir entidades. |
| Hibernate | Implementación ORM para mapear entidades Java a tablas relacionales. |
| MySQL 8 | Motor de base de datos relacional. |
| Thymeleaf | Motor de plantillas HTML integrado con Spring. |
| Bootstrap 5.3.3 | Componentes y diseño adaptable; se carga desde CDN. |
| Bootstrap Icons 1.11.3 | Iconografía de la interfaz; se carga desde CDN. |
| HTML5, CSS3 y JavaScript | Estructura, estilos e interacciones del navegador. |
| Web Storage API (`sessionStorage`) | Conserva temporalmente los vehículos seleccionados para comparar. |
| Maven y Maven Wrapper | Gestión de dependencias y ejecución de tareas del proyecto. |
| Git y GitHub | Control de versiones y colaboración. |
| Apache NetBeans | Entorno de desarrollo utilizado. |

Las dependencias Java se declaran en `pom.xml`. Bootstrap y Bootstrap Icons se cargan desde CDN, por lo que la interfaz requiere conexión a Internet para descargar esos recursos.

## 2. Arquitectura

El proyecto sigue el patrón **Modelo–Vista–Controlador (MVC)** y separa el acceso a datos y la lógica de negocio en capas:

- `domain`: entidades que representan los datos del sistema.
- `repository`: interfaces de acceso a datos mediante Spring Data JPA.
- `service`: reglas de negocio, validaciones y operaciones.
- `controller`: recepción y procesamiento de solicitudes HTTP.
- `templates`: vistas HTML renderizadas con Thymeleaf.
- `static`: archivos CSS, JavaScript, imágenes y otros recursos estáticos.
- `application.properties`: configuración de Spring Boot, conexión a MySQL y recursos.

Flujo general: navegador → controlador → servicio → repositorio/JPA → MySQL. La respuesta vuelve al navegador mediante una vista Thymeleaf.

## 3. Funcionalidades

### Visitantes
- Consultar la página de inicio y el catálogo.
- Buscar vehículos y aplicar filtros.
- Filtrar publicaciones Premium.
- Consultar el detalle, descripción, ubicación y fotografías.
- Comparar de dos a tres vehículos.
- Crear una cuenta e iniciar sesión.

### Clientes
- Consultar y actualizar el perfil.
- Agregar y quitar vehículos de favoritos.
- Utilizar las funcionalidades públicas del catálogo y comparador.

### Colaboradores
- Acceder al panel administrativo.
- Registrar, editar y gestionar vehículos.
- Administrar fotografías, marcas y tipos de vehículos.
- Registrar operaciones de publicaciones Premium.

### Administradores
- Acceder a las funciones de colaboradores.
- Administrar usuarios y sus roles/estados.
- Consultar y gestionar los módulos administrativos.

Los vehículos marcados como reservados o inactivos no se muestran como disponibles en el catálogo público. La administración conserva el registro del vehículo.

## 4. Base de datos

La aplicación utiliza el esquema MySQL `jsmcarclub`. El proyecto contiene diez entidades/tablas:

1. `usuario`
2. `rol`
3. `vehiculo`
4. `marca`
5. `tipo_vehiculo`
6. `combustible`
7. `transmision`
8. `favorito`
9. `fotografia`
10. `transaccion`

Las relaciones se representan mediante asociaciones JPA y claves foráneas. Hibernate administra el mapeo objeto-relacional.

### Tabla transaccional

La tabla `transaccion` registra operaciones de publicación Premium. Cada registro incluye monto, método de pago, estado, tipo de servicio, fecha, vehículo y usuario que registró la operación.

El servicio `TransaccionService.registrarPublicacionPremium` ejecuta la operación dentro de `@Transactional`, comprueba permisos y datos, bloquea el vehículo durante la operación y activa la condición Premium cuando guarda la transacción. El sistema registra pagos confirmados manualmente; no procesa cargos bancarios ni se conecta a una pasarela externa.

**Tarifa configurada en el código actual:** ₡15.000 para una publicación Premium. Los métodos admitidos son efectivo, transferencia, SINPE Móvil y tarjeta. El pago se confirma fuera del sistema antes de registrar la operación. La condición Premium se almacena como un indicador del vehículo; en el modelo actual no se observa un campo de vencimiento automático.

### Inicialización de datos

`DataInitializer.java` crea los roles iniciales (`ADMINISTRADOR`, `COLABORADOR`, `CLIENTE`) y, si las tablas correspondientes están vacías, agrega valores iniciales de marcas, tipos, combustibles y transmisiones. También crea el administrador inicial si todavía no existe y se configura `JSM_ADMIN_PASSWORD`.

La propiedad `spring.jpa.hibernate.ddl-auto=update` está configurada en `application.properties`. Hibernate puede actualizar el esquema según las entidades; para producción se recomienda utilizar migraciones versionadas y respaldos.

## 5. Seguridad

La seguridad se configura en `SecurityConfig.java` y utiliza Spring Security.

- **Autenticación:** inicio de sesión con correo y contraseña, utilizando `CustomUserDetailsService`.
- **Hash de contraseñas:** `BCryptPasswordEncoder`; las contraseñas no se guardan como texto plano.
- **Autorización por roles:** `ADMINISTRADOR`, `COLABORADOR` y `CLIENTE`.
- **Rutas administrativas:** `/admin/**` requiere rol de administrador o colaborador; `/admin/usuarios/**` requiere administrador.
- **Perfil y favoritos:** requieren una sesión autenticada.
- **Rutas públicas:** inicio, catálogo, comparador, detalles, registro, login y recursos estáticos.
- **Estado de cuenta y sesión:** se comprueba que el usuario siga existiendo, esté activo y conserve el rol asociado a la autenticación. Si la sesión deja de ser válida, se limpia y se redirige al login.
- **Cierre de sesión:** invalida la sesión HTTP y elimina la cookie `JSESSIONID`.
- **CSRF:** se mantiene la protección CSRF predeterminada de Spring Security.
- **Validación:** las operaciones sensibles y los formularios aplican validaciones en el servidor.

La configuración de seguridad no sustituye las medidas de despliegue: en un entorno público se debe utilizar HTTPS, restringir el acceso de red a MySQL y proteger las credenciales mediante variables de entorno o un gestor de secretos.

## 6. Internacionalización

La aplicación permite seleccionar español e inglés. Los textos se administran mediante:

- `messages.properties`
- `messages_es.properties`
- `messages_en.properties`

`LocaleConfig.java` utiliza `SessionLocaleResolver` y `LocaleChangeInterceptor`, con el parámetro `lang`, para cambiar el idioma y mantener la selección durante la sesión.

## 7. Funcionalidad de investigación adicional: comparador

El comparador utiliza la Web Storage API del navegador, específicamente `sessionStorage`, para guardar temporalmente los identificadores de los vehículos seleccionados. El archivo principal de esta funcionalidad es `static/js/comparador.js`.

Permite seleccionar entre dos y tres vehículos y presentar una comparación de características, incluyendo:
- Precio.
- Kilometraje.
- Año.
- Tipo, combustible y transmisión.
- Estado y condición Premium.
- Diferencia entre el precio mayor y el menor.

El servidor vuelve a consultar los vehículos y valida los identificadores antes de presentar el resultado. `sessionStorage` mantiene la selección durante la sesión de navegación de esa pestaña; no es una tabla ni un almacenamiento permanente en MySQL.

## 8. Gestión de fotografías

Las fotografías se administran desde el módulo administrativo y se relacionan con los vehículos mediante la entidad `Fotografia`.

En esta versión, los archivos cargados se almacenan en el directorio local `uploads`, configurado mediante `app.upload.dir`. `UploadResourceConfig.java` publica esos archivos bajo la ruta `/uploads/**`.

Por ello, al mover la aplicación a otra computadora o servidor también se debe trasladar el directorio `uploads` y conservar sus archivos. Las fotografías no se almacenan en Cloudinary ni en Amazon S3 en esta versión.

## 9. Requisitos previos

- JDK 26.
- MySQL Server 8.
- Acceso a Internet para descargar dependencias Maven y recursos CDN.
- Git, si se desea clonar el repositorio.
- Apache NetBeans y MySQL Workbench son opcionales.
- El proyecto incluye Maven Wrapper.

## 10. Instalación y configuración

### 10.1 Obtener el código

Si se utiliza el repositorio GitHub del equipo:

```bash
git clone https://github.com/marianojxs7/JSMCarClub.git
```

Abrir la carpeta del proyecto Maven que contiene `pom.xml`. En el ZIP de entrega, la carpeta del proyecto es `jsmcarclub/`.

### 10.2 Crear la base de datos local

En MySQL Workbench o en una consola MySQL:

```sql
CREATE DATABASE jsmcarclub
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

El archivo ZIP de esta versión no incluye un respaldo `.sql` independiente. Al iniciar, Hibernate está configurado con `ddl-auto=update` para crear/actualizar las tablas mapeadas. `DataInitializer` agrega los roles y catálogos iniciales descritos anteriormente.

Si el equipo entrega un respaldo de datos de demostración por separado, debe importarse únicamente en una base local de pruebas y siguiendo las instrucciones de ese respaldo.

### 10.3 Configurar las credenciales

El archivo `src/main/resources/application.properties` contiene los valores predeterminados de conexión a AWS RDS y un marcador para la contraseña. Para ejecutar localmente, se recomienda sobrescribir la configuración mediante variables de entorno, sin guardar contraseñas en el repositorio.

En PowerShell, antes de iniciar la aplicación:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/jsmcarclub"
$env:SPRING_DATASOURCE_USERNAME = "root"
$env:SPRING_DATASOURCE_PASSWORD = "CONTRASENA_MYSQL_LOCAL"
```

Para crear el administrador inicial en una base nueva, configurar también:

```powershell
$env:JSM_ADMIN_PASSWORD = "CONTRASENA_SEGURA_ADMIN"
```

`JSM_ADMIN_PASSWORD` solo se utiliza cuando `admin@jsmcarclub.com` todavía no existe. La contraseña debe cumplir las validaciones del inicializador. No se debe publicar ni compartir una contraseña personal.

Si se ejecuta contra AWS en lugar de MySQL local, configurar `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` con los valores de la instancia autorizada.

### 10.4 Ejecutar la aplicación

Desde la carpeta que contiene `pom.xml`, en Windows PowerShell:

```powershell
.\mvnw.cmd clean spring-boot:run
```

En sistemas Unix/macOS:

```bash
./mvnw clean spring-boot:run
```

También puede abrirse el proyecto desde NetBeans y ejecutarse como proyecto Maven/Spring Boot.

### 10.5 Abrir en el navegador

```text
http://localhost:8080/
```

## 11. Usuarios de prueba

El código crea automáticamente el usuario administrador inicial `admin@jsmcarclub.com` si no existe y se ha definido `JSM_ADMIN_PASSWORD`.

Los clientes pueden registrarse desde `/registro`. Los usuarios colaboradores deben ser creados o asignados desde la administración, según los permisos configurados.

Este paquete no incluye un archivo SQL de demostración ni contraseñas públicas predeterminadas para cliente y colaborador. Para una demostración académica, preparar cuentas de prueba desde la aplicación y compartir sus credenciales de manera segura con el docente.

## 12. Rutas principales

| Ruta | Función |
|---|---|
| `/` | Página de inicio |
| `/catalogo` | Catálogo de vehículos |
| `/comparador` | Comparador de vehículos |
| `/vehiculo/{id}` | Detalle de un vehículo |
| `/login` | Inicio de sesión |
| `/registro` | Registro de clientes |
| `/perfil` | Perfil del usuario autenticado |
| `/favoritos` | Favoritos del cliente |
| `/admin/dashboard` | Panel administrativo |
| `/admin/vehiculos` | Gestión de vehículos |
| `/admin/fotografias` | Gestión de fotografías |
| `/admin/marcas` | Gestión de marcas |
| `/admin/tipos` | Gestión de tipos de vehículos |
| `/admin/usuarios` | Gestión de usuarios |
| `/admin/transacciones` | Registro e historial de transacciones Premium |

El acceso efectivo depende de la autenticación y del rol asignado.

## 13. Estructura del proyecto

```text
jsmcarclub/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .mvn/
└── src/
    ├── main/
    │   ├── java/com/jsmcarclub/jsmcarclub/
    │   │   ├── controller/
    │   │   ├── domain/
    │   │   ├── repository/
    │   │   ├── service/
    │   │   ├── SecurityConfig.java
    │   │   ├── LocaleConfig.java
    │   │   ├── DataInitializer.java
    │   │   └── UploadResourceConfig.java
    │   └── resources/
    │       ├── templates/
    │       ├── static/css/
    │       ├── static/js/
    │       ├── static/images/
    │       ├── messages.properties
    │       ├── messages_es.properties
    │       ├── messages_en.properties
    │       └── application.properties
    └── test/
```

## 14. Control de versiones y colaboración

El proyecto utiliza Git y GitHub para el control de versiones. La evidencia de colaboración debe consultarse en el repositorio remoto: ramas, commits, pull requests y revisiones realizadas por los integrantes.

El ZIP de entrega es una copia del código fuente y no contiene el historial `.git`; por tanto, la evidencia de contribuciones debe presentarse mediante el enlace al repositorio GitHub.

Repositorio indicado por el equipo:  
https://github.com/marianojxs7/JSMCarClub

## 15. Consideraciones para ejecución y entrega

- Mantener la carpeta `uploads` junto al proyecto para conservar las fotografías cargadas localmente.
- No publicar contraseñas de MySQL ni de usuarios de prueba en GitHub.
- Verificar que MySQL esté iniciado y que el usuario configurado tenga permisos sobre `jsmcarclub`.
- Confirmar que el puerto 8080 esté disponible.
- Confirmar conexión a Internet para los recursos Bootstrap cargados desde CDN.
- Mantener el script o respaldo SQL de entrega en un archivo separado y actualizado, ya que no está incluido en este ZIP.
- Para un despliegue público, configurar HTTPS, secretos y reglas de red adecuadas.

---

**Proyecto académico desarrollado para el curso Desarrollo Web y Patrones, Universidad Fidélitas.**
