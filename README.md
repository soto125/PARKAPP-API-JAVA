# ParkApp API (Spring Boot)

Cómo ejecutar localmente:

Requisitos: Java 17+, Maven, PostgreSQL con DB `parkapp`.

1) Ajusta credenciales en `src/main/resources/application.yml` si es necesario.
2) Ejecuta:
```powershell
mvn spring-boot:run
```
3) Flyway creará el esquema automáticamente.

Endpoints de prueba: aún no hay controladores expuestos (fase de esquema). Swagger UI funcionará una vez agreguemos controladores.
