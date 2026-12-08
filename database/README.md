# Configuración local de PostgreSQL

La aplicación usa el perfil `postgresql` por defecto. La configuración local
lee las variables de conexión de un archivo `.env` en la raíz del proyecto
(ese archivo está excluido de Git) o del entorno del sistema.

## Preparar la conexión

1. Copia `.env.example` como `.env` en la raíz del proyecto y reemplaza el
   valor de `MUSEO_DB_PASSWORD` por la contraseña de tu usuario de PostgreSQL.
   No subas `.env` al repositorio.
2. Crea la base de datos `bd_smithsoniam` en PostgreSQL.
3. Ejecuta `database/museo-smithsoniano.sql` conectado a esa base. El script
   crea las tablas y carga roles, una cuenta temporal de administrador y
   productos de ejemplo. También exige una IP en cada registro de bitácora.
   Si la tabla ya existía, revisa antes los registros históricos sin IP:

   ```sql
   SELECT id, accion, fecha_hora
   FROM bitacora
   WHERE ip_cliente IS NULL OR btrim(ip_cliente) = '';
   ```

   El cambio a `NOT NULL` fallará mientras existan registros sin IP. No les
   asignes una IP ficticia; recupera el dato real si está disponible antes de
   volver a ejecutar el script.
4. Inicia el proyecto con `.\mvnw.cmd spring-boot:run`. Hibernate valida el
   esquema al arrancar; si faltan tablas o columnas, la aplicación mostrará
   el error de conexión/esquema en vez de cambiar silenciosamente a H2.

Con PostgreSQL 17 instalado en la ruta predeterminada de Windows, estos
comandos crean la base y cargan el esquema. `psql` solicitará la contraseña
sin incluirla en el comando:

```powershell
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" -h localhost -p 5432 -U postgres -d postgres -W -c "CREATE DATABASE bd_smithsoniam;"
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" -h localhost -p 5432 -U postgres -d bd_smithsoniam -W -f .\database\museo-smithsoniano.sql
```

Si PostgreSQL usa otro puerto, usuario o base, cambia `MUSEO_DB_URL` y
`MUSEO_DB_USERNAME` en `.env`. La contraseña se configura solo en `.env` y
no debe guardarse en archivos versionados.

Las pruebas usan una base H2 aislada mediante el perfil `test`; no necesitan
una instancia de PostgreSQL.

## Despliegue asignado

Para el servidor institucional, configure las variables sin guardar credenciales
reales en archivos versionados:

```powershell
$env:MUSEO_DB_URL="jdbc:postgresql://172.17.138.37:5432/bd_smithsoniam"
$env:MUSEO_DB_USERNAME="alumno"
$env:MUSEO_DB_PASSWORD="<contraseña asignada>"
$env:MUSEO_ADMIN_EMAIL="admin@museo.local"
$env:MUSEO_ADMIN_PASSWORD="<contraseña nueva del administrador>"
$env:SERVER_PORT="8085"
.\scripts\deploy-postgresql.ps1
.\scripts\build-war.ps1
.\scripts\deploy-tomcat.ps1
```

El archivo WAR generado debe desplegarse como `museo-smithsoniano.war` en
Tomcat `172.17.42.107:8085`. Si el servidor Tomcat proporciona HTTPS con
terminación TLS, configure `MUSEO_COOKIE_SECURE=true` y
`MUSEO_FORWARD_HEADERS_STRATEGY=framework`.

## Respaldos y restauración

Crear un respaldo desde PowerShell:

```powershell
.\scripts\backup-postgres.ps1
```

Restaurarlo:

```powershell
.\scripts\restore-postgres.ps1 -BackupFile .\backups\museo-AAAAMMdd-HHmmss.dump
```

Los archivos generados pueden contener datos reales y no deben subirse al repositorio.

## Dirección IP registrada

Por defecto se registra `request.getRemoteAddr()`. Cuando la aplicación esté
detrás de un proxy o balanceador confiable, configure
`MUSEO_TRUST_FORWARDED_HEADERS=true` y asegure que el proxy valide y reescriba
el encabezado `X-Forwarded-For`. No active esta opción si clientes externos
pueden conectarse directamente al servidor.
