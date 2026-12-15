# FixFlow para Android · Expo

El frontend de FixFlow usa React Native con Expo y se conecta a la API de Express del repositorio. En Android aparece como **FixFlow Expo** (`com.aistudio.fixflow.mxkqwz.expo`).

## Ejecutar en un emulador Android

Requisitos: Node.js 22.13 o posterior (rama 22), JDK 17 y Android SDK con un emulador disponible.

Desde la raíz, inicia el backend en una terminal:

```sh
cd backend
npm ci
npm start
```

En otra terminal, desde la raíz del repositorio y con el emulador iniciado:

```sh
npm --prefix ./FixFlow-Expo ci
npm --prefix ./FixFlow-Expo run android
```

El comando instala y abre **FixFlow Expo**. Si ya tienes esa compilación instalada y solo quieres iniciar Metro y abrirla, ejecuta `npm --prefix ./FixFlow-Expo start -- --android` desde la raíz.

La compilación de desarrollo usa `http://10.0.2.2:3000/api` en el emulador si no se configura otra URL. Para cambiarla, copia `.env.example` a `.env.local`, ajusta `EXPO_PUBLIC_API_URL` y reinicia Metro. En una compilación de distribución, la URL debe estar configurada y usar HTTPS.

Para probar el flujo, crea una cuenta de prestador y publica un servicio. Cierra sesión, crea una cuenta de cliente y solicita ese servicio. Cambia entre las dos cuentas para avanzar la solicitud y registrar un pago de demostración; los datos se guardan en el backend.

La bandeja de notificaciones consulta el servidor. Puedes activar avisos del dispositivo desde la bandeja para recibir alertas locales mientras la app está en uso.

```sh
npm run typecheck
```
