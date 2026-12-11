# Kari-itos Backend

Backend de **Kari-itos Store**, desarrollado con Java y Spring Boot.

Este proyecto contiene la lógica de negocio, servicios y API REST que permiten la comunicación entre las aplicaciones frontend, móvil y la base de datos.

## Tecnologías

- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- Maven
- PostgreSQL
- API REST

## Requisitos previos

- JDK compatible con la versión configurada en el proyecto.
- Maven (o Maven Wrapper).
- PostgreSQL.
- IDE compatible con Java.

## Instalación

Clonar el repositorio:

```bash
git clone https://github.com/T-U-M-A-K-I/Kari-itos-Backend.git
```

Ingresar al proyecto:

```bash
cd Kari-itos-Backend
```

## Configuración

Configurar las credenciales y propiedades de conexión a PostgreSQL en el archivo de configuración correspondiente.

No publicar contraseñas ni claves privadas en el repositorio.

## Ejecución

Si el proyecto incluye Maven Wrapper:

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

También puedes ejecutar:

```bash
mvn spring-boot:run
```

## Compilación

```bash
mvn clean package
```

## Pruebas

Ejecutar las pruebas automatizadas:

```bash
mvn test
```

## API REST

El backend proporciona servicios REST para la comunicación con las aplicaciones de Kari-itos Store.

## Recursos adicionales

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Documentación de Spring](https://docs.spring.io/spring-boot/index.html)
- [Java](https://www.oracle.com/java/)

---

**Kari-itos Store**  
Backend | T-U-M-A-K-I
