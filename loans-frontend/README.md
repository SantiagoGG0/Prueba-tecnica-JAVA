# Sistema de Gestión de Préstamos Bancarios

API REST con Spring Boot y frontend en React para gestionar solicitudes de préstamos bancarios.

## Tecnologías

**Backend:** Spring Boot 3.2, Spring Security + JWT, Spring Data JPA, H2, Caffeine Cache, WebFlux  
**Frontend:** React 18, TypeScript, Redux Toolkit, Axios, Tailwind CSS, Vite

## Credenciales de prueba

| Rol | Email | Contraseña |
|-----|-------|------------|
| Usuario | usuario@test.com | 123 |
| Admin | admin@test.com | 123 |

## Cómo correr el proyecto

### Backend
```bash
cd loans-backend
mvn spring-boot:run
```
Corre en `http://localhost:8080`  
H2 Console disponible en `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:loansdb`)

### Frontend
```bash
cd loans-frontend
npm install
npm run dev
```
Corre en `http://localhost:5173`

## Arquitectura

El backend implementa arquitectura hexagonal con tres capas:
- **Domain:** modelos y puertos (interfaces)
- **Application:** casos de uso
- **Infrastructure:** JPA, Security, Controllers, Cache

## Decisiones técnicas

- **H2 en memoria** para simplificar el setup. En producción se cambia el datasource en `application.yml`.
- **Caffeine Cache** sobre EHCACHE por mejor integración con Spring Boot 3.
- **WebFlux** usado puntualmente en `/api/loans/stream` para streaming SSE sin migrar el stack completo.
- **JWT stateless** — no se mantiene sesión en servidor, el token contiene email y rol.
- **Redux Toolkit** para estado global de autenticación compartido entre componentes.