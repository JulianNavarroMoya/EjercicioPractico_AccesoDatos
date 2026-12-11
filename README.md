# 🐾 Clínica Veterinaria

Aplicación de escritorio en Java para gestionar las mascotas de una clínica veterinaria y sus visitas. Los datos de partida se cargan desde un fichero JSON, se importan a MySQL y se consultan o modifican tanto con JDBC como con Hibernate.

El proyecto incluye una clase `Main` que ejecuta el flujo completo de la aplicación de principio a fin.

---

## Funcionalidades

- **Carga del JSON**: lee `mascotas.json` con Jackson y convierte las fechas a `LocalDate`.
- **Agenda diaria**: genera un fichero `agenda-AAAA-MM-DD.txt` con las visitas de un día concreto, ordenadas por nombre de mascota. Si ese día no hay visitas, el fichero lo indica.
- **Importación a MySQL**: inserta las mascotas y sus visitas solo si no existen ya (mismo nombre y mismo dueño). Ejecutarla dos veces seguidas inserta 0 la segunda vez.
- **Registro de visitas**: inserta la visita y actualiza `ultima_visita` en una única transacción.
- **Facturación por mascota**: calcula el importe total facturado a cada mascota.
- **Alta con Hibernate**: guarda una mascota nueva junto con todas sus visitas mediante cascada.
- **Ficha completa**: muestra una mascota con todas sus visitas cargadas en la misma consulta.
- **Reasignación de visitas**: mueve una visita de una mascota a otra conservando su fecha, motivo e importe.
- **Visitas caras**: lista las visitas que superan un importe mínimo, ordenadas de mayor a menor, con el nombre de la mascota y de su dueño.

---

## Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 27 |
| Maven | 3.9+ |
| Hibernate ORM | 7.4.13.Final |
| MySQL Connector/J | 26.10.0 |
| Jackson (`databind` + `jsr310`) | 2.18.2 |
| Lombok | 1.18.48 |

---

## Estructura del proyecto

```
EjercicioPractico_AccesoDatos/
├── pom.xml
├── .gitignore
└── src/
    ├── main/
    │   ├── java/
    │   │   └── org/example/
    │   │       ├── Main.java
    │   │       ├── DataSourceFactory.java
    │   │       ├── SessionFactoryProvider.java
    │   │       ├── models/
    │   │       │   ├── Mascota.java
    │   │       │   ├── Visita.java
    │   │       │   ├── MascotaJson.java
    │   │       │   └── VisitaJson.java
    │   │       ├── repositories/
    │   │       │   ├── Repository.java
    │   │       │   ├── MascotaRepository.java
    │   │       │   └── VisitaRepository.java
    │   │       └── services/
    │   │           ├── FicherosService.java
    │   │           ├── JdbcService.java
    │   │           └── HibernateService.java
    │   └── resources/
    │       ├── hibernate.cfg.xml
    │       ├── init.sql
    │       └── mascotas.json
```

- `models`: entidades JPA (`Mascota`, `Visita`) y records para los datos del JSON.
- `repositories`: acceso a datos con Hibernate (interfaz genérica + repositorios concretos).
- `services`: lógica de ficheros, JDBC e Hibernate. Cada servicio abre su propia conexión.
- `Main`: ejecuta todo el flujo en orden y muestra los resultados por consola.

---

## Base de datos

La aplicación usa MySQL en `localhost:3309` y la base de datos `ad`.

El esquema está en `src/main/resources/init.sql` y crea las tablas `mascota` y `visita`:

```bash
mysql -h 127.0.0.1 -P 3309 -u <usuario> -p < src/main/resources/init.sql
```

> La base de datos `ad` debe existir previamente; el script solo crea las tablas.

Si quieres usar otra base de datos, cambia el nombre en `DataSourceFactory`, en `init.sql` y en `hibernate.cfg.xml`.

---

## Configuración

Las credenciales **no están en el código** ni en `hibernate.cfg.xml`. Se leen de las variables de entorno `DB_USER` y `DB_PASSWORD`.

---

## Ejecución

1. Crea las tablas con `init.sql`.
2. Define `DB_USER` y `DB_PASSWORD`.
3. Compila el proyecto:
4. Ejecuta la clase `org.example.Main` desde IntelliJ IDEA (o con `java` usando el classpath de Maven).

`Main` realiza, en orden: carga del JSON, generación de la agenda, importación a MySQL, registro de una visita, facturación, alta de una mascota con visitas en Hibernate, consulta de la ficha completa, movimiento de una visita y listado de visitas caras.

---

## Ejemplo de agenda

Para el día `2026-11-20` se genera `agenda-2026-11-20.txt`:

```
AGENDA DEL 2026-11-20
====================
Kiwi - Corte de uñas y revisión

Total de visitas: 1
```

---

## Notas

- La importación es **idempotente**: comprueba nombre y dueño antes de insertar.
- Las escrituras se hacen en transacción con `commit` y `rollback`.
- `hibernate.hbm2ddl.auto` está en `validate`: Hibernate comprueba el esquema pero no lo modifica.
- Las colecciones se cargan con `FetchType.LAZY`; cuando se necesitan fuera de la sesión se usa `JOIN FETCH`.
- Las consultas usan `PreparedStatement` con `?` para evitar inyección SQL.
- Los ficheros `agenda-*.txt` se generan en la raíz del proyecto y están incluidos en `.gitignore`.

Para dejar la base de datos vacía antes de una nueva ejecución:

```sql
DELETE FROM visita;
DELETE FROM mascota;
ALTER TABLE mascota AUTO_INCREMENT = 1;
ALTER TABLE visita AUTO_INCREMENT = 1;
```

> `TRUNCATE TABLE mascota` no funciona mientras exista la clave foránea de `visita`.

---

## Autor

Julián Navarro Moya
