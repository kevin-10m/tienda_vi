# TechShop – Tienda de tecnología

Proyecto del curso hecho con **Spring Boot**, **Thymeleaf** y **Bootstrap**. Es una tienda en línea de productos de tecnología con catálogo público, carrito de compras, facturación y un módulo de administración protegido con Spring Security.

## Tecnologías

- Java 21 y Spring Boot 4 (Web MVC, Data JPA, Validation, Security)
- Thymeleaf + thymeleaf-extras-springsecurity6
- Bootstrap 5, Font Awesome y jQuery (WebJars)
- MySQL (Aiven en la nube o local)
- Firebase Storage para las imágenes de categorías y productos
- Internacionalización: español, inglés, francés y portugués

## Funcionalidades por semana

| Semana | Funcionalidad |
|---|---|
| 1 a 3 | HTML, Bootstrap, Thymeleaf y conexión a la base de datos en Aiven |
| 4 | Mantenimiento de categorías con imágenes en Firebase |
| 5 | Mantenimiento de productos |
| 6 | Consultas derivadas, JPQL y SQL nativas por rango de precio |
| 8 | Página principal de la tienda con filtro por categoría |
| 9 | Login con Spring Security y usuarios/roles desde la base de datos |
| 10 | Reglas de acceso desde la tabla `ruta`, página 403 y mantenimientos de roles, rutas, constantes y usuarios |
| 11 | Carrito de compras y facturación (factura + ventas + rebajo de existencias) |
| 12 | Registro de usuarios nuevos y asignación de roles a usuarios |

## Cómo ejecutarlo

1. Ejecutar `src/main/resources/creaTablas.sql` en MySQL. El script crea la base `techshop`, las tablas y los datos de ejemplo.
2. Revisar la conexión en `src/main/resources/application.properties`. Hay una línea para la base local y otra para Aiven.
3. Abrir el proyecto en NetBeans y ejecutarlo, o desde la terminal:

   ```bash
   mvn spring-boot:run
   ```

4. Entrar a `http://localhost` (la aplicación usa el puerto 80).

## Usuarios de prueba

| Usuario | Contraseña | Roles |
|---|---|---|
| juan | 123 | ADMIN, VENDEDOR, USER |
| rebeca | 456 | VENDEDOR, USER |
| pedro | 789 | USER |

También se pueden crear cuentas nuevas desde **Ingresar → Regístrese**. Los usuarios nuevos reciben el rol USER.

## Permisos

Las reglas de acceso se leen de la tabla `ruta` cuando arranca la aplicación:

- **ADMIN**: guardar y eliminar categorías y productos, usuarios, roles, permisos, rutas y constantes.
- **VENDEDOR**: listados de categorías y productos, y consultas.
- **USER**: facturar el carrito.
- **Público**: catálogo, carrito, login y registro.

Si se cambia una ruta desde *Administración → Seguridad → Rutas*, hay que reiniciar la aplicación para que el cambio se aplique.
