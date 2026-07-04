# Carpeta evidence/

Esta carpeta debe contener, antes de la entrega:

1. `postman_collection.json` (ya incluida) — colección exportada con los 8 requests:
   - Espacios disponibles (público, 200)
   - Entrada exitosa (201)
   - Entrada sin token (401)
   - Entrada con espacio inexistente (404)
   - Entrada con espacio ya ocupado (409 — validación de negocio adicional)
   - Salida exitosa (200)
   - Salida sin token (401)
   - Salida con ticket inexistente (404)

2. **Capturas de pantalla** de Postman ejecutando cada uno de los 8 requests
   de arriba, mostrando body de la respuesta y el código de estado HTTP.
   Nombra los archivos de forma clara, por ejemplo:
   - `01-espacios-disponibles-200.png`
   - `02-entrada-201.png`
   - `03-entrada-401.png`
   - `04-entrada-404.png`
   - `05-entrada-409.png`
   - `06-salida-200.png`
   - `07-salida-401.png`
   - `08-salida-404.png`

3. **Captura del reporte de cobertura** (Run with Coverage de IntelliJ) mostrando
   `ParkingService` en 100% Line y 100% Branch:
   - `09-coverage-parkingservice-100.png`

## Cómo obtener un token JWT válido de Cognito para probar en Postman

Con el User Pool del curso puedes usar el flujo "Authorization Code" del Hosted UI:

1. Abre en el navegador:
   `https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com/login?client_id=<TU_CLIENT_ID>&response_type=token&scope=openid&redirect_uri=<TU_REDIRECT_URI>`
2. Inicia sesión con un usuario del pool.
3. Cognito redirige a tu `redirect_uri` con el `access_token` (o `id_token`) en el fragmento de la URL (`#access_token=...`).
4. Copia ese token y pégalo en la variable de entorno `token` de la colección de Postman.

(Pide a tu profesor el `client_id` y el `redirect_uri` configurados si no los tienes.)
