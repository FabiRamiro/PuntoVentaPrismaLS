# Arquitectura de PuntoVentaOCR

## Objetivo

Diseñé esta aplicación como un sistema de escritorio dividido por responsabilidades. La separación me permite cambiar una vista sin reescribir las consultas SQL y reutilizar la lógica de acceso a datos desde distintos módulos.

## Flujo general

```mermaid
flowchart LR
    U[Usuario] --> V[Vistas JavaFX / FXML]
    V --> C[Controladores]
    C --> M[Modelos y reglas]
    C --> D[Objetos DAO]
    D --> J[JDBC]
    J --> B[(MySQL)]
    C --> X[Utilidades: sesión, PDF, tickets]
    M --> O[Tess4J / Tesseract]
```

## Responsabilidad de cada capa

### Vistas

Los archivos `src/main/resources/fxml` definen los controles y la distribución visual. Están agrupados por ventas, productos, OCR, reportes, administración y sistema.

### Controladores

Las clases de `controllers` reciben eventos de JavaFX, validan los datos capturados, coordinan las operaciones y actualizan la interfaz. Un controlador no debería contener credenciales ni construir directamente la configuración de conexión.

### Modelos

Las clases de `models` representan entidades como producto, venta, usuario y comprobante. `MotorOCR` encapsula el procesamiento con Tesseract y la extracción de campos bancarios.

### Acceso a datos

Las clases de `dao` contienen las consultas SQL y convierten filas de MySQL en objetos Java. `DatabaseConnection` centraliza la apertura de la conexión y obtiene su configuración desde el entorno.

### Utilidades

`utils` reúne responsabilidades transversales: administración de sesión, hashing BCrypt, alertas, tickets y exportación a PDF.

## Modelo de datos simplificado

```mermaid
erDiagram
    ROLES ||--o{ USUARIOS : asigna
    USUARIOS ||--o{ VENTAS : registra
    CLIENTES o|--o{ VENTAS : realiza
    VENTAS ||--|{ DETALLE_VENTAS : contiene
    PRODUCTOS ||--o{ DETALLE_VENTAS : aparece
    CATEGORIAS o|--o{ PRODUCTOS : clasifica
    VENTAS ||--o{ COMPROBANTES_OCR : valida
    VENTAS ||--o{ DEVOLUCIONES : origina
    USUARIOS ||--o{ BITACORA_ACCIONES : genera
```

## Decisiones relevantes

- Uso FXML para separar el diseño visual del código de eventos.
- Uso DAO para concentrar SQL y evitar consultas dispersas en la interfaz.
- Uso `BigDecimal` en importes para no introducir errores de precisión de `double`.
- Almaceno contraseñas como hashes BCrypt, nunca como texto plano.
- Obtengo credenciales mediante variables de entorno para mantener los secretos fuera de Git.
- Mantengo un esquema SQL limpio con datos ficticios y reproducibles.

## Deuda técnica identificada

El proyecto todavía puede mejorar en pruebas automatizadas, manejo de transacciones, inyección de dependencias, logging y empaquetado multiplataforma. Documento estas limitaciones porque reconocerlas y priorizarlas también forma parte del desarrollo profesional.
