# Seguridad

## Reporte de vulnerabilidades

Si encuentras una vulnerabilidad, evita publicar credenciales, datos personales o instrucciones de explotación en un issue público. Repórtala de forma privada al propietario del repositorio mediante la opción **Security advisories** de GitHub.

Incluye una descripción del problema, los pasos mínimos para reproducirlo, el impacto esperado y, si es posible, una propuesta de corrección.

## Manejo de secretos

Este proyecto obtiene la configuración de MySQL desde variables de entorno. Nunca deben incluirse contraseñas reales, respaldos de producción ni archivos `.env` en un commit. `.env.example` contiene únicamente nombres de variables y valores ilustrativos.
