# AlmuerzoYa — API REST (`almuerzoservice`)

API REST desarrollada en **Spring Boot** para gestionar los pedidos de almuerzo de un restaurante, protegida con autenticación **JWT (JSON Web Token)** y aislamiento de pedidos por usuario autenticado.

## Tecnologías

- **Java 17** + **Spring Boot**
- **Spring Web (MVC)**
- **Spring Security** (stateless con filtro JWT y contraseñas cifradas con **BCrypt**)
- **Spring Data JPA** + **Hibernate**
- **Jakarta Bean Validation**
- **JJWT (`0.12.6`)**
- **MySQL** (uso local) y **PostgreSQL** (despliegue en Render)
- **Docker** + **Render Blueprint (`render.yaml`)**

## Estructura por capas

```text
src/main/java/com/capunay/almuerzoservice/
├── config/       # SecurityConfig, GlobalExceptionHandler
├── controller/   # AuthController, AlmuerzoController
├── dto/          # Request/Response records con validaciones
├── entity/       # Usuario, Almuerzo, Rol
├── repository/   # UsuarioRepository, AlmuerzoRepository
├── security/     # JwtService, JwtAuthFilter, JwtAuthenticationEntryPoint, CustomUserDetailsService
└── service/      # AuthService, AlmuerzoService
```

## Endpoints

### Autenticación (públicos)

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `POST` | `/auth/register` | Registra un usuario (`USER` por defecto) y devuelve el token JWT |
| `POST` | `/auth/login` | Valida email y contraseña y devuelve el token JWT |

### Pedidos de almuerzo (protegidos con `Authorization: Bearer <token>`)

Sin token, o con un token inválido/vencido, responden **`401 Unauthorized`**. Cada usuario solo puede ver, editar o eliminar sus propios pedidos.

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/almuerzos` | Lista los pedidos del usuario autenticado (incluye `total = cantidad * precio`) |
| `GET` | `/almuerzos/{id}` | Obtiene un pedido por su ID |
| `POST` | `/almuerzos` | Registra un nuevo pedido (`fechaPedido` asignada automáticamente) |
| `PUT` | `/almuerzos/{id}` | Actualiza un pedido o lo marca como entregado |
| `DELETE` | `/almuerzos/{id}` | Anula/elimina un pedido |
| `GET` | `/almuerzos/resumen` | Devuelve el resumen del día (cantidad de pedidos, almuerzos vendidos y monto total) |

## Variables de entorno

| Variable | Descripción | Valor por defecto (local) |
| :--- | :--- | :--- |
| `PORT` | Puerto HTTP del servidor | `8080` |
| `DB_URL` | URL JDBC de conexión | `jdbc:mysql://localhost:3306/almuerzodb?...` |
| `DB_USERNAME` | Usuario de base de datos | `root` |
| `DB_PASSWORD` | Contraseña de base de datos | *(vacío)* |
| `DB_DRIVER` | Driver JDBC | `com.mysql.cj.jdbc.Driver` |
| `DDL_AUTO` | Estrategia JPA DDL | `update` |
| `JWT_SECRET` | Clave secreta HMAC para firmar JWT | *(clave de desarrollo >= 256 bits)* |
| `JWT_EXPIRATION` | Expiración del token en milisegundos | `86400000` (24 h) |

## Ejecución local y pruebas

```bash
# Ejecutar pruebas de integración (H2 en memoria)
./gradlew test

# Ejecutar la aplicación en local
./gradlew bootRun
```

## Despliegue en Render

El repositorio incluye [Dockerfile](Dockerfile) y [render.yaml](render.yaml):

1. En **Render Dashboard**, selecciona **New + → Blueprint**.
2. Conecta este repositorio (`cruizarlesemir/almuerzoservice`).
3. Render creará automáticamente la base PostgreSQL (`almuerzodb`) y el servicio web (`almuerzoservice`) con el perfil `render`.

## Colección de Postman

En [postman/AlmuerzoService.postman_collection.json](postman/AlmuerzoService.postman_collection.json) se incluyen todos los endpoints, guardado automático de `{{token}}` al iniciar sesión/registrarse y la prueba de respuesta `401` sin token.
