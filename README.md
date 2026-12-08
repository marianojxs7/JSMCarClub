# JSMCarClub

Proyecto Desarrollo Web y Patrones

Universidad Fidélitas

## Descripción del proyecto

JSMCarClub es una aplicación web orientada a la
administración y publicación de vehículos.

La plataforma permite consultar vehículos disponibles,
aplicar filtros de búsqueda, visualizar fotografías,
comparar características y guardar publicaciones como
favoritas.

También incorpora un panel administrativo para gestionar
vehículos, marcas, tipos, usuarios, fotografías y
transacciones relacionadas con publicaciones premium.

## Tecnologías utilizadas

- Java 26.
- Spring Boot 4.1.1.
- Spring MVC.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- MySQL 8.
- Thymeleaf.
- Bootstrap 5.
- HTML5.
- CSS3.
- JavaScript.
- Web Storage API.
- Maven.
- Git y GitHub.
- Apache NetBeans.

## Arquitectura del sistema

El proyecto utiliza el patrón Modelo-Vista-Controlador
(MVC), separando las responsabilidades de presentación,
lógica de negocio y acceso a datos.

### Capas principales

- Domain: entidades del modelo de datos.
- Repository: acceso a la base de datos mediante JPA.
- Service: lógica de negocio y validaciones.
- Controller: procesamiento de solicitudes HTTP.
- Templates: vistas HTML mediante Thymeleaf.
- Static: recursos estáticos de la aplicación.

## Funcionalidades

### Visitantes

- Consultar la página de inicio.
- Visualizar el catálogo de vehículos.
- Buscar vehículos.
- Aplicar filtros por características.
- Consultar detalles y fotografías.
- Comparar entre dos y tres vehículos.
- Registrar una cuenta.
- Iniciar sesión.

### Clientes

- Acceder a las funcionalidades públicas.
- Consultar y actualizar su perfil.
- Agregar vehículos a favoritos.
- Eliminar vehículos de favoritos.

### Colaboradores

- Acceder al panel administrativo.
- Registrar y modificar vehículos.
- Gestionar marcas y tipos de vehículos.
- Gestionar fotografías.
- Registrar transacciones premium.

### Administradores

- Acceder a las funcionalidades administrativas.
- Administrar usuarios.
- Gestionar roles y estados de las cuentas.
- Consultar información general del sistema.

## Base de datos

El proyecto utiliza una base de datos relacional MySQL
denominada jsmcarclub.

Está conformada por las siguientes diez tablas:

1. usuario
2. rol
3. vehiculo
4. marca
5. tipo_vehiculo
6. combustible
7. transmision
8. favorito
9. fotografia
10. transaccion

Las relaciones entre entidades se administran mediante
Hibernate, JPA y restricciones de integridad referencial.

## Módulo transaccional

El sistema permite registrar pagos asociados con
publicaciones premium.

Una transacción completada actualiza la condición premium
del vehículo correspondiente.

La operación se realiza mediante una transacción de base
de datos para mantener la consistencia de la información.

El módulo registra pagos previamente confirmados.
No realiza cobros bancarios directamente ni utiliza una
pasarela de pagos externa.

## Seguridad

El sistema incorpora:

- Autenticación mediante Spring Security.
- Contraseñas protegidas mediante BCrypt.
- Autorización basada en roles.
- Protección CSRF.
- Validación del estado de las cuentas.
- Validaciones de formularios en el servidor.
- Protección de las rutas administrativas.
- Configuración de credenciales mediante variables
  de entorno.

La eliminación de vehículos con transacciones asociadas
se realiza mediante la desactivación de la publicación,
conservando su historial transaccional.

## Internacionalización

La aplicación permite seleccionar entre español e inglés.

La configuración utiliza los siguientes archivos:

- messages.properties
- messages_es.properties
- messages_en.properties

La selección del idioma se mantiene durante la sesión.

## Investigación adicional

Se implementó un comparador de vehículos utilizando
Web Storage API mediante sessionStorage.

Esta funcionalidad permite mantener temporalmente los
identificadores de los vehículos seleccionados mientras
el usuario navega por el catálogo.

El comparador permite identificar:

- Menor precio.
- Menor kilometraje.
- Año más reciente.
- Diferencia de precios.

La documentación de esta investigación se encuentra
en el archivo INVESTIGACION.md.

## Gestión de fotografías

Las fotografías se administran mediante registros
asociados a cada vehículo.

Actualmente se utilizan direcciones URL de imágenes
externas, almacenadas en la base de datos.

El sistema permite administrar su descripción y orden
de visualización.

## Requisitos de instalación

- Java Development Kit 26.
- MySQL Server 8.
- Git.
- Conexión a Internet para descargar dependencias
  y consultar recursos externos.
- Apache NetBeans (opcional).
- MySQL Workbench (opcional).

El proyecto incluye Maven Wrapper.

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/marianojxs7/JSMCarClub.git
```

### 2. Seleccionar la rama

Durante el desarrollo del Avance 3:

```bash
git checkout joel-avance3
```

Una vez integrados los avances del equipo, utilizar
la rama correspondiente a la entrega final.

### 3. Preparar la base de datos

Crear una base de datos local denominada jsmcarclub.

Para cargar los datos de demostración, importar el archivo:

JSMCarClub_Avance3_Demo.sql

ADVERTENCIA: el respaldo elimina y recrea las tablas
del esquema jsmcarclub. Utilizar exclusivamente una
instalación local de pruebas sin información importante.

### 4. Configurar el usuario de MySQL

Utilizar un usuario local con permisos sobre el esquema
jsmcarclub.

No almacenar las credenciales de MySQL directamente
en application.properties.

### 5. Configurar las variables de entorno

Desde PowerShell:

```powershell
$env:SPRING_DATASOURCE_USERNAME = "USUARIO_MYSQL"

$env:SPRING_DATASOURCE_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña MySQL" -AsSecureString)).Password
```

Opcionalmente, se puede configurar otra dirección de
conexión mediante:

```powershell
$env:JSM_DB_URL = "jdbc:mysql://localhost:3306/jsmcarclub"
```

Si se utiliza una base de datos nueva sin administrador,
configurar también:

```powershell
$env:JSM_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña inicial del administrador" -AsSecureString)).Password
```

Esta variable únicamente se utiliza para crear el
administrador cuando todavía no existe.

### 6. Ejecutar la aplicación

Abrir una terminal en la carpeta que contiene pom.xml.

En la estructura actual del repositorio:

```powershell
cd jsmcarclub/jsmcarclub
```

Ejecutar:

```powershell
.\mvnw.cmd clean spring-boot:run
```

### 7. Acceder a la aplicación

Abrir en el navegador:

http://localhost:8080/

## Usuarios de demostración

Las siguientes cuentas corresponden exclusivamente al
respaldo SQL de demostración.

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@jsmcarclub.com | DemoAdmin2026! |
| Cliente | cliente@jsmcarclub.com | DemoCliente2026! |
| Colaborador | cliente2@jsmcarclub.com | DemoColaborador2026! |

Estas credenciales son públicas y únicamente deben
utilizarse para pruebas académicas locales.

## Rutas principales

| Ruta | Funcionalidad |
| --- | --- |
| / | Página de inicio |
| /catalogo | Catálogo de vehículos |
| /comparador | Comparador |
| /login | Inicio de sesión |
| /registro | Registro |
| /perfil | Perfil de usuario |
| /favoritos | Vehículos favoritos |
| /admin/dashboard | Panel administrativo |
| /admin/vehiculos | Gestión de vehículos |
| /admin/marcas | Gestión de marcas |
| /admin/tipos | Gestión de tipos |
| /admin/usuarios | Gestión de usuarios |
| /admin/transacciones | Historial transaccional |

## Pruebas funcionales

Durante el desarrollo del Avance 3 se realizaron
pruebas manuales de:

- Registro y autenticación.
- Autorización por roles.
- Actualización del perfil.
- Gestión de favoritos.
- Operaciones CRUD.
- Filtros del catálogo.
- Gestión de fotografías.
- Registro de publicaciones premium.
- Internacionalización.
- Comparación de vehículos.
- Validaciones de formularios.
- Integridad referencial.
- Conexión con MySQL.
- Compilación y arranque de Spring Boot.

## Documentación

- README.md: descripción e instrucciones del proyecto.
- INVESTIGACION.md: investigación adicional.
- JSMCarClub_Avance3_Demo.sql: respaldo de demostración.

## Control de versiones

El proyecto utiliza Git y GitHub para gestionar el
desarrollo colaborativo.

Los avances se realizan mediante ramas de trabajo,
commits y procesos de integración.

## Finalidad

Proyecto desarrollado con fines académicos para el
curso Desarrollo Web y Patrones de la Universidad
Fidélitas.