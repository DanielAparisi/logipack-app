# LogiPack Express: aplicación de escritorio (hito 3)

Aplicación Swing que se conecta mediante JDBC a la base de datos MySQL de LogiPack Express.

## Requisitos

- Java 17 o superior.
- Maven 3.9 o superior (o el que trae integrado el IDE).
- MySQL 8.4 con la base de datos `logipack_express` creada con los scripts de tablas y datos, vuestras rutinas del hito 2 y vuestras vistas del hito 3.
- Solo si vais a usar los tests (opcionales): vuestros scripts de rutinas y vistas en `sql/logipack_express_rutinas.sql` y `sql/logipack_express_vistas.sql`.

## Configuración

Editad `config.properties` con el usuario y la contraseña de vuestro MySQL.

## Ejecución

Desde esta carpeta:

```sh
mvn compile exec:java
```

o, desde el IDE, ejecutad la clase `es.upm.etsisi.bd.logipack.App` con esta carpeta como directorio de trabajo.

## Tests

```sh
mvn test                          # todos los tests
mvn test -Dtest=SeguimientoTest   # solo los de una clase
```

Los tests usan una base de datos aparte (`logipack_test`, configurable en `config.properties`) que **se borra y se vuelve a crear** en cada ejecución a partir de los scripts SQL, de modo que siempre parten de los mismos datos.

## Estructura

| Paquete | Contenido |
|---|---|
| `dao` | `ConexionBD` (apertura de la conexión) y `LogiPackDAO` (todo el acceso a la base de datos) |
| `modelo` | Clases de datos (records) que intercambian la interfaz y el DAO |
| `gui` | Ventana principal y pestañas de la interfaz |
