# jmeact3_t4 — CRUD completo en Spring Boot + MySQL

CRUD completo en Spring Boot 4.1.2 (Java 21) conectado a una base de datos **real MySQL**, con **dos entidades relacionadas**, vistas Thymeleaf dentro del mismo proyecto y API REST JSON para probar con Postman o Bruno. Sin proyecto de frontend separado.

> **Enlaces de entrega (rellenar antes de subir a Classroom):**
> - Repositorio GitHub: `https://github.com/<tu-usuario>/jmeact3_t4`
> - Proyecto corriendo en el VPS: `http://<tu-vps>:8102/` (vistas) y `http://<tu-vps>:8102/api/productos` (API)
> - Colección Postman: `postman/jmeact3_t4.postman_collection.json` 
> - Colección Bruno: carpeta `bruno/` 

## Entidades y relación

| Entidad | Tabla | Campos |
|---|---|---|
| `Producto` (principal) | `productos` | `id`, `nombre`, `precio`, `categoria_id` (FK) |
| `categoria` | `categorias` | `id`, `nombre` |

**Relación: uno a muchos / muchos a uno.**

- Un `Producto` pertenece a **una** `Categoria`: `@ManyToOne` + `@JoinColumn(name = "categoria_id")` en `Producto.java`.
- Una `Categoria` tiene **muchos** `Producto`: `@OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL)` en `categoria.java`.
- La llave foránea `productos.categoria_id` apunta a `categorias.id`. Al consultar un producto se ve el **nombre de su categoría**, no solo el id (en la vista `/productos` y en el JSON: `"categoria": {"id": 1, "nombre": "Electronica"}`).

```java
// Producto.java
@ManyToOne(fetch = FetchType.EAGER, optional = false)
@JoinColumn(name = "categoria_id", nullable = false)
private categoria categoria;

// categoria.java
@OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Producto> productos;
```

> Nota: la clase se llama `categoria` en minúscula porque así venía en el proyecto original y todos los archivos ya la importaban así. En un proyecto nuevo lo correcto sería `Categoria`.

## Estructura (separación de capas)

```
src/main/java/com/jmeact3_t4/jmeact3_t4/
├── Jmeact3T4Application.java
├── entity/       Producto.java, categoria.java
├── repository/   proRepository.java, catRepo.java        (JpaRepository)
├── service/      proService.java, CategoriaService.java  (lógica de negocio)
└── controller/
    ├── productoController.java      (REST  /api/productos)
    ├── CategoriaController.java     (REST  /api/categorias)
    ├── ProductoWebController.java   (vistas /productos)
    ├── CategoriaWebController.java  (vistas /categorias)
    ├── HomeController.java          (vista /)
    └── GlobalExceptionHandler.java  (404 / 400 en JSON)
src/main/resources/
├── application.properties   (puerto 8102, BD por variables de entorno)
├── data.sql                 (datos semilla, no se duplican)
└── templates/               (Thymeleaf: index, productos/, categorias/)
    static/css/style.css
postman/  colección Postman lista para importar
bruno/    colección Bruno (environments local y vps)
deploy/   jmeact3_t4.service (systemd) + desplegar-vps.sh
```

## Endpoints

### API REST (JSON — Postman / Bruno)

| Método | URL | Acción | Respuesta |
|---|---|---|---|
| GET | `/api/productos` | Listar todos | 200, con `categoria.nombre` |
| GET | `/api/productos/{id}` | Uno por id | 200 / 404 |
| POST | `/api/productos` | Crear | **201** |
| PUT | `/api/productos/{id}` | Actualizar | 200 / 404 |
| DELETE | `/api/productos/{id}` | Eliminar | 204 / 404 |
| GET/POST/PUT/DELETE | `/api/categorias` (+ `/{id}`) | CRUD de categorías | igual |

Ejemplo crear producto (primero debe existir la categoría con ese id):

```json
POST /api/productos
{ "nombre": "Mouse inalambrico", "precio": 499.00, "categoria": { "id": 1 } }
```

Ejemplo crear categoría:

```json
POST /api/categorias
{ "nombre": "Electronica" }
```

Errores: id inexistente → `404 {"error": "Producto no encontrado con id ..."}`; datos inválidos (nombre vacío, precio negativo, categoría inexistente) → `400 {"error": "..."}`.

### Vistas Thymeleaf (navegador)

| URL | Qué hace |
|---|---|
| `http://localhost:8102/` | Inicio, con enlaces a todo |
| `http://localhost:8102/productos` | Lista (muestra nombre de categoría), nuevo, editar, eliminar |
| `http://localhost:8102/categorias` | Lista (con n.º de productos), nuevo, editar, eliminar |

## Requisitos

- Java 21, Maven (incluye `mvnw` / `mvnw.cmd`, no hace falta instalar Maven)
- MySQL o MariaDB corriendo (local o en el VPS)

## 1. Preparar la base de datos

```sql
CREATE DATABASE jmeact3_t4 CHARACTER SET utf8mb4;
-- Crea un usuario propio para la app en vez de usar root (recomendado):
-- CREATE USER 'jmeact3'@'localhost' IDENTIFIED BY 'tu_password';
-- GRANT ALL PRIVILEGES ON jmeact3_t4.* TO 'jmeact3'@'localhost';
```

Las tablas `categorias` y `productos` las crea Hibernate (`ddl-auto=update`). `data.sql` inserta 3 categorías y 4 productos de ejemplo (con `INSERT IGNORE`, no se duplica al reiniciar).

## 2. Correr en local

Las credenciales **no** están escritas en `application.properties`: se pasan por variables de entorno. Si no defines nada, usa `localhost:3306/jmeact3_t4`, usuario `root` y contraseña vacía.

```powershell
# PowerShell (Windows)
$env:DB_PASSWORD="tu_password"
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
DB_PASSWORD="tu_password" ./mvnw spring-boot:run
```

Abre `http://localhost:8102/` — deberías ver el inicio y 4 productos semilla.

## 3. Probar el CRUD

**En el navegador:** `/productos` → Nuevo producto → elige categoría → Guardar; luego Editar y Eliminar.

**Con Postman:** importa `postman/jmeact3_t4.postman_collection.json`. Tiene 10 peticiones (5 de categorías, 5 de productos). Cambia la variable `baseUrl` a `http://TU_VPS:8102` para probar el VPS.

**Con Bruno:** abre la carpeta `bruno/` en Bruno, elige el environment `local` (o `vps`, cambiando la IP en `bruno/environments/vps.bru`).

Orden sugerido: crear categoría → crear producto con `categoria.id` → listar (verifica `categoria.nombre`) → actualizar → eliminar → listar de nuevo.

## 4. Despliegue en el VPS (puerto 8102)

Puerto **8102**, distinto al de las Actividades 1 y 2, así que esas instancias siguen corriendo.

```bash
# En el VPS: instala MySQL si falta y crea la BD
sudo apt install mysql-server
sudo systemctl status mysql
sudo mysql -e "CREATE DATABASE jmeact3_t4 CHARACTER SET utf8mb4;"

# Desde tu PC, en la raíz del proyecto (compila, sube el jar e instala el servicio):
./deploy/desplegar-vps.sh usuario@TU_VPS
# Antes, edita deploy/jmeact3_t4.service y pon la DB_PASSWORD real.
# O hazlo a mano:
./mvnw clean package -DskipTests
scp target/jmeact3_t4-0.0.1-SNAPSHOT.jar usuario@TU_VPS:/opt/jmeact3_t4/
sudo systemctl restart jmeact3_t4
sudo systemctl status jmeact3_t4
curl http://localhost:8102/api/productos
```

Verifica desde fuera: `http://TU_VPS:8102/` y `http://TU_VPS:8102/api/productos`. Si el VPS tiene firewall (ufw), abre el puerto: `sudo ufw allow 8102/tcp`.

## Capturas de pantalla (para el README de entrega)

Pega aquí tus capturas (carpeta sugerida `docs/capturas/`):

1. `01-entidades.png` — las tablas `productos` y `categorias` en MySQL Workbench / DBeaver, con la FK `categoria_id`.
2. `02-crear.png` — POST crear producto en Postman/Bruno (201) o el formulario web.
3. `03-leer.png` — GET listar productos: se ve `categoria.nombre` (no solo el id).
4. `04-actualizar.png` — PUT editar producto (200).
5. `05-eliminar.png` — DELETE (204) y lista posterior sin ese producto.
6. `06-vistas.png` — lista de productos en el navegador (`/productos`).
7. `07-vps.png` — el proyecto corriendo en el VPS (`http://TU_VPS:8102/`).

## Respuestas al cuestionario

### a) ¿Qué dos entidades elegiste y qué tipo de relación implementaste entre ellas?

**Producto y Categoria.** Relación **uno a muchos / muchos a uno**: una categoría tiene muchos productos (`@OneToMany` en `categoria`, `mappedBy = "categoria"`) y cada producto pertenece a una sola categoría (`@ManyToOne` en `Producto`, con `@JoinColumn(name = "categoria_id")`, que es la llave foránea en la tabla `productos`).

### b) ¿Qué es un Repository en Spring Data JPA y qué ventaja tiene sobre escribir tú mismo las consultas SQL?

Es una interfaz que extiende `JpaRepository<Entidad, Id>` (aquí `proRepository` y `catRepo`). Spring genera la implementación en tiempo de ejecución: con solo declarar la interfaz ya tienes `save`, `findAll`, `findById`, `deleteById`, etc., sin escribir ni una línea de SQL ni JDBC. Ventajas: menos código repetido y menos errores, consultas derivadas del nombre del método (`findByNombre`, por ejemplo), paginación y ordenamiento incluidos, y si cambia la base de datos el código Java no cambia porque JPA traduce a su dialecto.

### c) ¿Por qué es una buena práctica separar la lógica en una capa de Service en vez de ponerla directamente en el Controller?

Porque cada capa tiene una sola responsabilidad: el Controller solo recibe la petición HTTP y devuelve la respuesta; el Service concentra la lógica de negocio y las reglas (aquí: validar nombre/precio, resolver la categoría por su id y lanzar 404 si no existe, decidir si se puede eliminar). Así la lógica se puede reutilizar (la usan el controlador REST y el controlador de vistas sin duplicarla), se puede probar sola sin HTTP, y si cambia una regla solo se toca un lugar en vez de buscarla en varios controladores. Además el Service marca los límites transaccionales (`@Transactional`).

### d) Enlaces

- Repositorio GitHub: `https://github.com/<tu-usuario>/jmeact3_t4`
- Proyecto en el VPS: `http://<tu-vps>:8102/`
- Colección Postman/Bruno: en este repositorio, carpetas `postman/` y `bruno/`.

## Qué se corrigió / completó respecto al proyecto inicial

- **Faltaba el CRUD de categorías**: no había servicio ni controlador de categorías, así que no se podía crear una categoría desde la API (había que insertarla a mano en MySQL). Ahora hay `CategoriaService` + `CategoriaController` REST + vistas.
- **Faltaba GET por id** en `productoController` (solo listar, crear, actualizar y eliminar).
- **Recursión infinita en JSON**: `Producto → categoria → productos → categoria…` al serializar. Se corrigió con `@JsonIgnoreProperties("productos")` en `Producto` y `@JsonIgnore` en `categoria.productos`. Sin esto, `GET /api/productos` fallaba.
- **Crear producto con categoría inexistente fallaba** (o guardaba una categoría fantasma): `proService` ahora busca la categoría por id y devuelve 404 claro si no existe; también valida nombre y precio.
- **No había vistas**: `templates/` y `static/` estaban vacíos aunque el proyecto tenía Thymeleaf. Ahora hay inicio, lista y formulario de productos y de categorías, con el nombre de la categoría visible.
- **Credenciales en `application.properties`**: ahora se leen de variables de entorno (`DB_URL`, `DB_USER`, `DB_PASSWORD`).
- **Sin forma de probar la API**: se agregaron colecciones de Postman y Bruno, datos semilla (`data.sql`) y archivos de despliegue al VPS.
