# Nexus Store – Backend (Spring Boot)

API REST de **Nexus Store** (tienda de licencias de videojuegos) – DSY1104 Desarrollo Fullstack II, Evaluación Final Transversal.

| Tecnología | Uso |
|---|---|
| Java 21 + Spring Boot 3.3.3 | API REST |
| Spring Data JPA + Oracle XE | Persistencia (modelo de datos y lógica de negocio) |
| Spring Security + JWT (jjwt 0.12) | Autenticación con roles `ADMIN` / `CLIENTE` / `VENDEDOR` |
| springdoc-openapi 2.6 | Swagger UI |
| JUnit 5 + MockMvc + H2 | Pruebas |

## 1. Requisitos
- JDK 21 y Maven 3.9+ (o el `mvnw` si lo agregas con `mvn wrapper:wrapper`).
- Oracle XE en `localhost:1521/XEPDB1` (puedes cambiarlo con variables de entorno).

## 2. Configuración (las credenciales NO se suben a GitHub)
Copia `application-local.properties.example` como `application-local.properties` (queda ignorado por Git) y completa tu clave de Oracle:

```properties
spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/XEPDB1
spring.datasource.username=system
spring.datasource.password=TU_CLAVE_DE_ORACLE
```

Alternativa: variables de entorno `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `CORS_ORIGINS`.

> **Importante:** haz respaldo antes de actualizar. **No ejecutes scripts DROP TABLE** sobre tu base existente: eliminarían pedidos, licencias y usuarios. Hibernate (`ddl-auto=update`) creará las tablas nuevas si tu usuario Oracle tiene permisos. Las contraseñas nuevas se guardan con **BCrypt**.

## 3. Ejecutar
```bash
mvn spring-boot:run
```
- API: http://localhost:8080/api
- **Swagger UI: http://localhost:8080/swagger-ui.html**
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health: http://localhost:8080/actuator/health

Al primer arranque se cargan datos iniciales (`DataInitializer`):

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin.nexus@gmail.com` | `<ADMIN_PASSWORD>` (configurable con `ADMIN_PASSWORD`) |
| CLIENTE | Crear cuenta desde Registro | Elegir clave propia |

y 6 juegos base, más hasta 40 títulos adicionales en la instalación demostrativa (sin duplicar por título). En producción desactiva el cliente demo (`nexus.seed.demo-client=false`) y cambia la clave del admin y `JWT_SECRET`.

## 4. Endpoints
| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/registro` | Público (siempre crea rol CLIENTE) |
| POST | `/api/auth/login` | Público → access token (15 min) + refresh token (7 días) |
| POST | `/api/auth/refresh` | Público (con refresh token; rotación de un solo uso) |
| POST | `/api/auth/logout` | Público (revoca el refresh token) |
| GET | `/api/auth/me` | Autenticado |
| GET | `/api/juegos`, `/api/juegos/{id}`, `/api/juegos/categorias` | Público |
| POST / PUT / DELETE | `/api/juegos`, `/api/juegos/{id}` | **ADMIN** |
| GET / PUT / DELETE | `/api/usuarios`, `/api/usuarios/{id}` | **ADMIN** |
| POST | `/api/pedidos` | Autenticado (valida stock, calcula total, emite licencias) |
| GET | `/api/pedidos/mis-pedidos`, `/api/pedidos/{id}` | Autenticado (dueño o ADMIN) |
| GET / DELETE | `/api/pedidos`, `/api/pedidos/{id}` | **ADMIN** (listar todos / anular) |
| GET | `/api/licencias/mis-licencias` | Autenticado |
| GET | `/api/licencias` | **ADMIN** |

Probar en Swagger: `POST /api/auth/login` → copia el `accessToken` → botón **Authorize** → pega el token.

## 5. Reglas de negocio
- Precio final = precio − descuento %, calculado **en el servidor** (BigDecimal, 2 decimales). El cliente solo envía `juegoId` y `cantidad`.
- Stock validado y descontado con bloqueo pesimista; si falta stock → `409` y no cambia nada (transacción atómica).
- Una licencia (clave `NX77-XXXX-XXXX`) por cada unidad comprada.
- IVA 19 % desglosado en neto / IVA / total.
- No se puede eliminar un juego con pedidos asociados (`409`); anular un pedido devuelve el stock y elimina sus licencias.
- Siempre queda al menos un ADMIN activo; no puedes eliminarte a ti mismo.

## 6. Seguridad
- Contraseñas con BCrypt; registro público no permite elegir rol.
- JWT HS256 firmado, con `iss`, `exp`, `typ` (access/refresh), rol y id. Un refresh token no sirve como access token.
- Refresh tokens guardados **hasheados (SHA-256)**; rotación en cada uso y detección de reutilización (revoca todas las sesiones).
- API *stateless*, CORS restringido a los orígenes configurados, errores en formato JSON uniforme sin filtrar detalles internos.
- Autorización en dos capas: reglas por URL (`SecurityConfig`) y `@PreAuthorize` en los controladores.

## 7. Pruebas
```bash
mvn test
```
Usan H2 en memoria (perfil `test`), no requieren Oracle. Cubren JWT (firma, expiración, tipo), registro/login/refresh/logout, permisos por rol (401/403), CRUD de juegos, y compras (stock, total, licencias, anulación).

## 8. Mejoras premium: reseñas persistentes

| Método | Ruta v1 | Acceso |
|---|---|---|
| GET | `/api/v1/resenas/resumen` | Público: promedio y cantidad por juego |
| GET | `/api/v1/juegos/{juegoId}/resenas` | Público: detalle de opiniones y compra verificada |
| PUT | `/api/v1/juegos/{juegoId}/resenas/mia` | CLIENTE / ADMIN: crea o edita su propia opinión |
| DELETE | `/api/v1/juegos/{juegoId}/resenas/mia` | CLIENTE / ADMIN: elimina su propia opinión |

Entidad `NEXUS_RESENAS` con unicidad `(JUEGO_ID, USUARIO_ID)` y validación de puntuación/longitud. No se generan puntuaciones ficticias. El estado de compra verificada depende de la existencia de un pedido **COMPLETADO** para el usuario y el juego.

Se añadieron **seis pruebas de integración** en `ResenaControllerTest`. La cantidad final de pruebas exitosas deberá verificarse ejecutando `mvn clean test` en tu equipo.

## 9. Estructura
```
src/main/java/com/nexus/backend
├── config/        OpenApiConfig, DataInitializer
├── controller/    Auth, Juego, Usuario, Pedido, Licencia
├── dto/           Requests/Responses con validaciones
├── entity/        Usuario, Juego, Pedido, DetallePedido, Licencia, RefreshToken
├── exception/     Excepciones + GlobalExceptionHandler
├── repository/    Spring Data JPA
├── security/      JwtService, JwtAuthenticationFilter, SecurityConfig, handlers 401/403
└── service/       Lógica de negocio
```


## Entrega EFT 5.1
Se añadieron campos de perfil, RUN módulo 11, dominios de correo, regiones/comunas del Anexo 2, CRUD administrativo, código de producto y stock crítico, contacto persistido, detalles de blog y video local. Compras y licencias son simulación académica.

### Configuración obligatoria backend
Copia `application-local.properties.example` a `application-local.properties` en el backend y configura Oracle, secreto JWT Base64 de 32 bytes y un administrador con correo permitido y clave de 4 a 10 caracteres (recomendado 10). Generación en PowerShell: `$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)`; en Linux/macOS `openssl rand -base64 32`. No subas el archivo local a GitHub. Si migras desde 4.0, crea una cuenta admin con dominio permitido mediante configuración inicial; los usuarios de dominio antiguo requieren cambio de correo antes del nuevo login. Haz respaldo de Oracle antes de aplicar ddl-auto=update.

### Validación de entrega
Frontend: `npm install`, `npm run build`, `npm test`. Backend: `mvn clean test`, `mvn spring-boot:run` (JDK 21). Verificar Swagger en http://localhost:8080/swagger-ui.html. No se han ejecutado las suites completas en el entorno de edición.


## Revisión 5.2 EFT
- Stock crítico configurable, validación completa de perfil al editar, código de producto sin máximo de aplicación, precisión monetaria ampliada a Oracle NUMBER(38,2).
- Se incluyen workflows GitHub Actions para ejecutar build, pruebas y publicar resultados; no han sido ejecutados desde este entorno.
- Para la base Oracle existente, respaldar primero; verificar las columnas monetarias y la nueva columna CODIGO_COMPLETO (CLOB).
- Los perfiles antiguos deben completarse desde Editar antes de cambiar rol/estado. El usuario inicial conserva los datos disponibles y no se crea una identidad ficticia.
- No hay usuario cliente de demostración con contraseña predeterminada.
