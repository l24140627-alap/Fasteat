# FastEat

## 1. Título y Datos del Proyecto
- **Proyecto:** FastEat — Sistema de pedidos y gestión de cafetería universitaria en tiempo real.
- **Materia:** Tópicos Avanzados de Programación.
- **PRD seleccionado**: PRD 4: FastEat - Pedidos Anticipados para Cafetería
- **Periodo escolar**: Agosto-Diciembre 2026
- **Institución:** Instituto Tecnológico de Querétaro (ITQ).
- **Carrera:** Ingenieria en Sistemas Computacionales
- **Autor:** Alain Lopez Becerra 


## 2. Visión General y Roles
FastEat agiliza los pedidos dentro del campus evitando filas en horas pico.
- **Estudiante / Cliente:** Explora el menú en tiempo real, agrega platillos al carrito, valida su proximidad al campus (menos de 3 km), envía su pedido y recibe alertas cuando está listo.
- **Personal de Cafetería:** Consulta las órdenes y actualiza su estatus (`recibido` → `preparando` → `listo` → `entregado`).

## 3. Matriz de Requisitos Técnicos
| Módulo / Requisito | Tecnología / Implementación | Estado |
| :--- | :--- | :--- |
| Arquitectura | MVVM (`model`, `view`, `viewmodel`, `data`) | Implementado |
| Menú Dinámico y Órdenes | Firebase Cloud Firestore (`addSnapshotListener` y escrituras) | Implementado |
| Imágenes de Platillos y Splash | Recursos locales (`res/drawable`) + Glide | Implementado |
| Geofencing (< 3 km) | FusedLocationProviderClient + cálculo de distancia al campus | Implementado |
| Notificaciones Push | Firebase Cloud Messaging (`FirebaseMessagingService`) | Implementado |
| Pruebas | JUnit 4 (`src/test/`) y Espresso (`src/androidTest/`) | Implementado |

## 4. Demostración Visual
- *Menú y carrito:* Muestra los platillos disponibles con precio, disponibilidad, botón `+ Agregar`, total acumulado y botones para confirmar o avanzar estatus.
- *Validación GPS y FCM:* Valida la distancia al campus y notifica cambios en el estado de la orden.
 - <img width="1080" height="2308" alt="1000250787 (1)" src="https://github.com/user-attachments/assets/743a7e59-e10d-45a0-bd67-575a90ec81eb" />
 -<img width="1080" height="2163" alt="1000250790" src="https://github.com/user-attachments/assets/39e708e5-ee8b-4706-9e98-cd106ce000c5" />





## 5. Instrucciones de Compilación y Ejecución
1. Clona el repositorio público desde GitHub.
2. Abre el proyecto en **Android Studio** y espera la sincronización de Gradle.
3. Coloca tu archivo `google-services.json` actualizado de Firebase en `app/google-services.json`.
4. Conecta un dispositivo Android o inicia un emulador y presiona **Run**.
5. El APK compilado de referencia se encuentra en `apk/app-debug.apk`.

## 6. Ejecución de Pruebas
- **Pruebas unitarias (JUnit 4):** Ejecutar `OrderLogicTest` desde Android Studio o con `./gradlew test`.
- **Pruebas de interfaz (Espresso):** Ejecutar `MainActivityEspressoTest` con un dispositivo/emulador activo o con `./gradlew connectedDebugAndroidTest`.

## 7. Cuentas de Prueba (Demo Accounts)
- **Estudiante de prueba:** ID de demostración `alumno_demo_01` (con permisos de ubicación y notificaciones habilitados).
- **Personal de cafetería:** Gestión de órdenes sobre la colección `ordenes` en Firestore (`recibido`, `preparando`, `listo`, `entregado`).
