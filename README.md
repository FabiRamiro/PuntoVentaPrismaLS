# PuntoVentaOCR

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-2F74C0)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)
![License](https://img.shields.io/badge/licencia-MIT-green)

Sistema de punto de venta de escritorio que desarrollé en Java y JavaFX para administrar ventas, productos, inventario, usuarios y reportes. El proyecto incorpora OCR con Tesseract para extraer y validar información de comprobantes de transferencias bancarias.

Mi objetivo con este proyecto fue integrar una interfaz de escritorio, una base de datos relacional y reglas de negocio en una solución completa. También trabajé conceptos como arquitectura por capas, acceso a datos con JDBC, control de acceso por roles, contraseñas con BCrypt, exportación de reportes y procesamiento de imágenes.

## Funcionalidades principales

- Inicio de sesión, bloqueo por intentos fallidos y cambio de contraseña.
- Roles de administrador, gerente y cajero con acceso diferenciado a los módulos.
- Alta, edición, búsqueda, duplicado y baja lógica de productos.
- Categorías, códigos de barras, imágenes, existencias y alertas de stock.
- Registro de ventas con efectivo, tarjeta o transferencia.
- Cálculo de subtotal, IVA y total; actualización automática del inventario.
- Historial, anulación de ventas, devoluciones y conteo físico de inventario.
- Lectura OCR de comprobantes con Tesseract y validación manual del resultado.
- Reportes de ventas, ganancias, inventario y productos más vendidos.
- Exportación a PDF y respaldo/restauración de MySQL.
- Bitácora de acciones y sesiones de los usuarios.

## Tecnologías utilizadas

| Tecnología | Uso dentro del proyecto |
| --- | --- |
| Java 17 | Lógica de negocio y aplicación de escritorio |
| JavaFX 21 + FXML | Interfaz gráfica y definición de vistas |
| MySQL 8 | Persistencia relacional |
| JDBC | Comunicación entre Java y MySQL |
| Maven | Dependencias, compilación y empaquetado |
| Tess4J / Tesseract | Reconocimiento óptico de caracteres |
| BCrypt | Hash seguro de contraseñas |
| iText y Apache POI | Exportación de información |
| JUnit 5 | Base para pruebas automatizadas |

## Arquitectura

Organicé el código por responsabilidades para que la interfaz, las reglas y la base de datos no quedaran mezcladas:

```text
src/main/
├── java/com/pos/puntoventaocr/
│   ├── config/       # Configuración de MySQL
│   ├── controllers/  # Eventos y coordinación de las vistas JavaFX
│   ├── dao/          # Consultas y operaciones JDBC
│   ├── models/       # Entidades y procesamiento OCR
│   └── utils/        # Sesión, contraseñas, PDF, alertas y tickets
└── resources/fxml/   # Vistas organizadas por módulo
```

El flujo habitual es: **vista FXML → controlador → DAO → MySQL**. Los modelos transportan los datos entre las capas y las utilidades concentran funciones reutilizables. Hay más detalles en [la documentación de arquitectura](docs/ARQUITECTURA.md).

## Requisitos

- JDK 17 o posterior. Recomiendo JDK 17 por ser la versión objetivo del proyecto.
- MySQL Server 8.0 o posterior.
- Git.
- Tesseract OCR y el paquete de idioma español `spa` para utilizar el módulo OCR.
- `mysql` y `mysqldump` disponibles en `PATH` para restaurar y crear respaldos.

No es necesario instalar Maven globalmente: el repositorio incluye Maven Wrapper.

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/FabiRamiro/PuntoVentaPrismaLS.git
cd PuntoVentaPrismaLS
```

### 2. Crear la base de datos

Desde una terminal con acceso a MySQL:

```bash
mysql -u root -p < database/punto_venta.sql
```

El script crea la base `punto_venta`, todas las tablas y datos mínimos de demostración.

### 3. Configurar la conexión

La aplicación lee la conexión desde variables de entorno. Los valores disponibles están documentados en [.env.example](.env.example).

En PowerShell:

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="punto_venta"
$env:DB_USER="root"
$env:DB_PASSWORD="tu_password_local"
$env:TESSDATA_PREFIX="C:\Program Files\Tesseract-OCR\tessdata"
```

En Linux o macOS:

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=punto_venta
export DB_USER=root
export DB_PASSWORD=tu_password_local
export TESSDATA_PREFIX=/usr/share/tesseract-ocr/5/tessdata
```

Si no defines las variables `DB_*`, la aplicación intentará conectarse a `localhost:3306/punto_venta` con el usuario `root` y contraseña vacía.

### 4. Ejecutar

Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

Linux o macOS:

```bash
./mvnw clean javafx:run
```

Credenciales iniciales de demostración:

```text
Usuario: admin
Contraseña: admin123
```

La contraseña es temporal. Debe cambiarse desde el sistema después del primer inicio de sesión.

## Compilación y pruebas

Para verificar que el proyecto compila y ejecutar las pruebas:

```powershell
.\mvnw.cmd clean test
```

Para generar el JAR:

```powershell
.\mvnw.cmd clean package
```

> JavaFX utiliza componentes nativos según el sistema operativo. Durante desarrollo, `javafx:run` es la forma recomendada de iniciar la aplicación.

## Configuración segura

No guardo credenciales reales dentro del código. Las variables `DB_PASSWORD`, `DB_USER` y demás valores de conexión se mantienen fuera del repositorio. El archivo `.env.example` solo sirve como referencia y no contiene secretos.

Si se detecta una credencial publicada accidentalmente, debe revocarse y reemplazarse; borrarla únicamente del último commit no elimina las copias existentes en el historial.

## Estado y mejoras futuras

La aplicación implementa el flujo principal de un punto de venta y fue desarrollada como proyecto académico. Las siguientes mejoras que tengo contempladas son:

- ampliar la cobertura de pruebas unitarias e integración;
- crear instaladores nativos para Windows y Linux;
- agregar migraciones versionadas de base de datos;
- reducir mensajes de depuración y adoptar un sistema de logging estructurado;
- mejorar la portabilidad de compresión y respaldos entre sistemas operativos;
- añadir capturas y un video corto de demostración.

## Licencia

Este proyecto se distribuye bajo la [licencia MIT](LICENSE).

## Autor

Desarrollado por **Fabián Ramiro** como parte de mi formación en Ingeniería en Tecnologías de la Información e Innovación Digital.
