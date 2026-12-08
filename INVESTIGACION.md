# Investigación adicional - JSMCarClub

## 1. Tecnología investigada

Web Storage API mediante sessionStorage.

## 2. Descripción

Web Storage API permite almacenar información mediante
pares de clave y valor dentro del navegador web.

La propiedad sessionStorage permite mantener información
durante la sesión de una pestaña, incluso cuando se recarga
la página o se navega entre diferentes vistas del mismo
origen.

A diferencia de localStorage, sessionStorage está orientado
al almacenamiento temporal durante la sesión de navegación.

## 3. Problemática identificada

Los usuarios interesados en adquirir un vehículo necesitan
consultar diferentes publicaciones para comparar precios,
kilometraje, año, combustible y otras características.

Consultar cada publicación individualmente puede dificultar
la comparación de las alternativas disponibles.

## 4. Solución implementada

Se desarrolló un comparador de vehículos integrado dentro
del catálogo de JSMCarClub.

La funcionalidad permite seleccionar entre dos y tres
vehículos y consultar sus características simultáneamente.

Los identificadores seleccionados se almacenan temporalmente
en sessionStorage, permitiendo conservar la selección
al recargar la página o aplicar filtros en el catálogo.

## 5. Arquitectura de la implementación

La funcionalidad respeta el modelo MVC utilizado
en el proyecto.

### ComparadorController.java

Recibe los identificadores de los vehículos seleccionados,
solicita la información a la capa de servicios y prepara
los datos necesarios para generar la vista.

### ComparadorService.java

Valida los identificadores recibidos, comprueba que los
vehículos se encuentren activos y obtiene sus datos
mediante los servicios existentes.

También calcula:

- Menor precio.
- Mayor precio.
- Menor kilometraje.
- Año más reciente.
- Diferencia entre el precio mayor y el menor.

### comparador.js

Administra la selección de vehículos utilizando
sessionStorage.

Permite agregar vehículos, quitarlos, limpiar la selección
y construir la solicitud enviada al controlador.

### comparador.html

Presenta los resultados mediante Thymeleaf y Bootstrap,
mostrando las características de los vehículos en una
tabla comparativa.

### catalogo/listado.html

Integra los botones de selección y el panel de control
del comparador dentro del catálogo existente.

## 6. Almacenamiento de información

La clave utilizada en sessionStorage es:

jsmcarclub.comparador

Ejemplo de valor almacenado:

["1", "2"]

Únicamente se almacenan los identificadores de los vehículos.

Los precios, fotografías y características se consultan
desde la base de datos mediante Spring Boot y JPA.

No se almacenan contraseñas, credenciales ni información
personal del usuario mediante esta funcionalidad.

## 7. Validaciones

La implementación incorpora validaciones tanto en el
navegador como en el servidor:

- Selección mínima de dos vehículos diferentes.
- Selección máxima de tres vehículos diferentes.
- Prevención de identificadores duplicados.
- Verificación de existencia de los vehículos.
- Verificación del estado activo de las publicaciones.
- Manejo de errores de almacenamiento del navegador.

Las validaciones del servidor permiten evitar que las
restricciones del comparador dependan exclusivamente
del código JavaScript.

## 8. Internacionalización

La funcionalidad se encuentra integrada con el sistema
de internacionalización de JSMCarClub.

Los botones, mensajes, características y encabezados
pueden visualizarse en español e inglés.

## 9. Aporte al proyecto

El comparador facilita la consulta simultánea de diferentes
vehículos, permitiendo que el usuario evalúe alternativas
antes de contactar al propietario.

La incorporación de Web Storage API permite mantener una
selección temporal sin crear tablas adicionales ni requerir
el inicio de sesión.

La información principal continúa siendo administrada
mediante MySQL, Hibernate y JPA.

## 10. Pruebas funcionales

Se realizaron pruebas de:

- Selección y eliminación de vehículos.
- Persistencia de la selección al recargar la página.
- Persistencia de la selección al aplicar filtros.
- Comparación de características.
- Cálculo de diferencia de precios.
- Validación de identificadores inexistentes.
- Restricción de la cantidad de vehículos.
- Internacionalización en español e inglés.
- Funcionamiento sin autenticación.
- Limpieza de la selección.

## 11. Limitaciones

La selección es temporal y depende de la disponibilidad
de sessionStorage en el navegador.

No se sincroniza entre dispositivos ni se almacena
permanentemente en la cuenta del usuario.

Los cambios de disponibilidad de los vehículos se
comprueban cuando se solicita una nueva comparación.

## 12. Conclusión

La incorporación de Web Storage API permitió ampliar
las funcionalidades de JSMCarClub mediante un comparador
integrado con su arquitectura MVC.

Esta implementación complementa las funcionalidades
existentes del catálogo, mantiene la internacionalización
y facilita la evaluación de diferentes vehículos mediante
información consultada desde la base de datos.

## 13. Referencias

[1] MDN Web Docs, "Window: sessionStorage property".
https://developer.mozilla.org/en-US/docs/Web/API/Window/sessionStorage

[2] MDN Web Docs, "Using the Web Storage API".
https://developer.mozilla.org/en-US/docs/Web/API/Web_Storage_API/Using_the_Web_Storage_API

[3] MDN Web Docs, "Web Storage API".
https://developer.mozilla.org/en-US/docs/Web/API/Web_Storage_API

[4] Spring Framework, "@RequestParam".
https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestparam.html