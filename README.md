# Instituto Guayaquil Central - Backend (Spring Boot)

API RESTful desarrollada en **Java 21** con **Spring Boot 4** para gestionar la información del Instituto Guayaquil Central.

## 🚀 Características Principales

*   **Seguridad con JWT**: Autenticación stateless con roles (ROLE_ADMIN).
*   **CRUD Completo**: Gestión de Cursos, Instructores, Catálogos (Días, Modalidades, Tipos) y Solicitudes de Contacto.
*   **Subida de Archivos**: Integración con **Supabase Storage** para almacenar fotos de instructores.
*   **Migraciones Automáticas**: Uso de **Flyway** para crear y versionar el esquema de base de datos.
*   **Manejo Global de Errores**: Respuestas estandarizadas (400, 401, 403, 404, 409, 500) con mensajes claros.
*   **Documentación**: Swagger UI / OpenAPI 3 para probar los endpoints.

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje**: Java 21 (OpenJDK)
*   **Framework**: Spring Boot 4.1.1
*   **Base de Datos**: PostgreSQL (Alojado en Supabase).
*   **Almacenamiento**: Supabase Storage (Bucket: `igc-imagenes`).
*   **Migraciones**: Flyway.
*   **Hosting**: Render (Docker).
*   **Documentación**: SpringDoc OpenAPI (Swagger UI).

## 📦 Instalación y Desarrollo Local

1. Clona el repositorio:
   ```bash
   git clone https://github.com/jaydanvilla/Project_Backend_Instituto-IGC_SpringBoot.git
