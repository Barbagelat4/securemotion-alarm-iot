# 📋 Mejoras Técnicas y Roadmap — SecureMotion Alarm IoT

Este documento analiza el estado actual de la aplicación SecureMotion, propone mejoras técnicas esenciales, describe su evolución hacia un caso de uso real (IoT + hardware + backend) y brinda recomendaciones de seguridad y arquitectura.

---

## 1. Estado Actual de la Aplicación

### Arquitectura actual
| Componente | Archivo | Responsabilidad |
|------------|---------|-----------------|
| Pantalla de login | LoginActivity.kt / activity_login.xml | Ingreso de usuario, persistencia de nombre, navegación a MainActivity |
| Pantalla principal | MainActivity.kt / activity_main.xml | Control de alarma (armar/desarmar), simulación de movimiento, respuesta mock |
| Historial | HistorialActivity.kt / activity_historial.xml / item_evento.xml | Visualización de eventos almacenados localmente |
| Modelo de datos | AlarmModels.kt | Enum AlarmState, data class AlarmEvent, interfaz AlarmTransport, MockDevice |
| Almacenamiento local | StorageManager.kt | SharedPreferences para usuario, estado de alarma y lista de eventos (JSON) |

### Funcionalidades implementadas
- ✅ Login con persistencia de nombre de usuario
- ✅ Armado/desarmado de alarma con estado persistido
- ✅ Simulación de movimiento (solo responde si está armada)
- ✅ Historial de eventos con timestamp
- ✅ Modo simulación (sin hardware real)

### Limitaciones actuales
- ❌ MockDevice simula respuestas con Handler.postDelayed (no hay comunicación real)
- ❌ Almacenamiento solo en SharedPreferences (sin límite de eventos, sin sincronización)
- ❌ Sin autenticación ni autorización de usuarios
- ❌ Sin cifrado de datos sensibles
- ❌ Sin notificaciones push
- ❌ Sin integración con sensores IoT reales
- ❌ Sin backend ni API REST
- ❌ Sin tests unitarios ni de instrumentación

---

## 2. Mejoras Técnicas Esenciales (Fase 1)

### 2.1. Reemplazar SharedPreferences por Room Database

**Problema:** SharedPreferences no es adecuado para listas estructuradas de eventos. Cada addEvent() lee, parsea, modifica y reescribe todo el JSON, lo cual es ineficiente y propenso a corrupción bajo concurrencia.

**Solución:** Migrar a Room con una entidad AlarmEventEntity.

```kotlin
@Entity(tableName = "alarm_events")
data class AlarmEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,
    val detail: String,
    val timestamp: String
)
```

**Beneficios:**
- Consultas SQL eficientes
- Transacciones atómicas
- Observables con LiveData/Flow
- Mejor integridad de datos

### 2.2. Inyectar dependencias con Hilt

**Problema:** StorageManager y MockDevice se instancian directamente en las Activities, acoplando la lógica de negocio a la UI.

**Solución:** Usar Hilt para inyectar repositorios y casos de uso.

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideStorageManager(context: Context): StorageManager = StorageManager(context)
}
```

**Beneficios:**
- Desacoplamiento de componentes
- Facilidad para testing (mocks simples)
- Ciclo de vida controlado

### 2.3. Arquitectura MVVM + Repository

**Problema:** Las Activities contienen lógica de negocio (listeners de botones, llamadas a transport.sendCommand).

**Solución:** Separar en capas:
- **UI:** Activities/Compose (solo observan estado y envían eventos)
- **ViewModel:** Maneja estado de la UI y llama a UseCases
- **Repository:** Orquesta entre datos locales y remotos
- **Data Source:** Room, SharedPreferences, Retrofit (API)

### 2.4. Tests Unitarios e Instrumentados

**Problema:** No existen tests automatizados.

**Solución:** Agregar cobertura con JUnit, Mockito, Espresso y Robolectric.
- Test de StorageManager (guardado/recuperación de eventos)
- Test de MockDevice (respuestas ARM/DISARM/MOTION)
- Test de UI: login, armado, navegación a historial

---

## 3. Implementación en Caso Real (Fase 2 — IoT + Hardware)

Para pasar de simulación a un sistema real de alarma IoT, se requieren los siguientes cambios:

### 3.1. Reemplazar MockDevice por comunicación real

MockDevice debe ser sustituido por una implementación que se comunique con hardware físico o con un backend:

```kotlin
class RealAlarmTransport(private val api: AlarmApi) : AlarmTransport {
    override fun sendCommand(command: String, state: AlarmState, callback: (String) -> Unit) {
        // Llamada HTTP a backend o MQTT a dispositivo IoT
        api.sendCommand(command).enqueue(object : Callback<String> { ... })
    }
}
```

**Opciones de conectividad:**

| Tecnología | Uso ideal | Ventaja |
|------------|-----------|---------|
| MQTT (Mosquitto, EMQX) | Sensores/actuadores IoT | Ligero, publish/subscribe, bajo consumo |
| REST API (Retrofit) | Backend centralizado | Fácil de depurar, estándar HTTP |
| WebSocket | Tiempo real (alertas instantáneas) | Bidireccional, baja latencia |
| BLE | Dispositivos cercanos (sensores Bluetooth) | Sin internet, bajo energía |

### 3.2. Notificaciones Push (Firebase Cloud Messaging)

Cuando se detecta movimiento real, el dispositivo debe enviar una notificación al usuario aunque la app esté cerrada.

```kotlin
FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
    val token = task.result // Enviar este token al backend para asociar al usuario
}
```

### 3.3. Persistencia de sesión y autenticación

- Reemplazar el simple guardado de nombre por login con credenciales (email/password o OAuth2)
- Usar Firebase Authentication o Auth0 para gestión de usuarios
- Almacenar token JWT de forma segura en EncryptedSharedPreferences

### 3.4. Servicios en primer plano (Foreground Service)

Para mantener la alarma activa incluso cuando la app está en segundo plano, se necesita un ForegroundService con notificación persistente (requerido en Android 10+).

---

## 4. Arquitectura Propuesta (Caso Real)

```
┌─────────────────────────────────────────────────────────┐
│                      CAPA UI                            │
│  LoginActivity ──┐                                      │
│  MainActivity    ├──▶ ViewModel ──▶ UseCase ──▶ Repository│
│  HistorialActivity┘                                      │
└─────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────▼─────────────────────────────┐
│                    CAPA DE DATOS                          │
│  Room DB (eventos locales)  ◄──▶  SharedPreferences       │
│  Retrofit (API REST)        ◄──▶  MQTT Client             │
│  Firebase (push, auth)                                               │
└─────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────▼─────────────────────────────┐
│                  BACKEND / IOT HARDWARE                   │
│  API REST (Node.js/Python/Java)                         │
│  MQTT Broker (sensores, alarmas físicas)                │
│  Base de datos PostgreSQL/MongoDB                       │
│  Firebase Cloud Messaging                               │
└─────────────────────────────────────────────────────────┘
```

---

## 5. Recomendaciones de Seguridad

| Riesgo | Mitigación |
|--------|------------|
| Datos en texto plano (SharedPreferences) | Usar EncryptedSharedPreferences o Room con cifrado |
| Sin autenticación | Integrar Firebase Auth o Auth0 |
| API sin protección | JWT con expiración, HTTPS obligatorio, API keys |
| No hay validación de entrada | Validar todos los inputs (nombre, comandos) |
| Almacenamiento ilimitado de eventos | Límite de eventos en Room, purgado automático |
| Sin ofuscación | Habilitar R8/ProGuard en build.gradle |
| Sin verificación de integridad del APK | Firmar con clave de producción, Play App Signing |

---

## 6. Roadmap de Implementación

| Fase | Objetivo | Tareas principales | Tiempo estimado |
|------|----------|-------------------|-----------------|
| Fase 1 | Estabilizar base actual | Room, Hilt, MVVM, Tests, R8 | 2-3 semanas |
| Fase 2 | Conectividad real | Retrofit/MQTT, Backend API, FCM | 3-4 semanas |
| Fase 3 | Autenticación y usuarios | Firebase Auth, JWT, EncryptedPrefs | 1-2 semanas |
| Fase 4 | Hardware IoT | Sensores PIR, actuadores, placas ESP32/Arduino | 2-3 semanas |
| Fase 5 | Producción | Play Store, firma de APK, monitoreo (Crashlytics) | 1 semana |

---

## 7. Dependencias sugeridas (build.gradle)

```gradle
dependencies {
    // Arquitectura
    implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0"
    implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.7.0"

    // DI
    implementation "com.google.dagger:hilt-android:2.50"
    kapt "com.google.dagger:hilt-compiler:2.50"

    // Base de datos
    implementation "androidx.room:room-runtime:2.6.1"
    kapt "androidx.room:room-compiler:2.6.1"
    implementation "androidx.room:room-ktx:2.6.1"

    // Red
    implementation "com.squareup.retrofit2:retrofit:2.9.0"
    implementation "com.squareup.retrofit2:converter-gson:2.9.0"

    // Firebase
    implementation platform("com.google.firebase:firebase-bom:33.0.0")
    implementation "com.google.firebase:firebase-auth-ktx"
    implementation "com.google.firebase:firebase-messaging-ktx"

    // Testing
    testImplementation "junit:junit:4.13.2"
    testImplementation "org.mockito:mockito-inline:5.10.0"
    androidTestImplementation "androidx.test.ext:junit:1.1.5"
    androidTestImplementation "androidx.test.espresso:espresso-core:3.5.1"
}
```

---

## 8. Conclusión

SecureMotion es una base funcional sólida para una app de alarma en modo simulación. Para llevarla a un entorno de producción con hardware IoT real, es imprescindible:

1. Refactorizar la arquitectura (MVVM + Repository + Hilt)
2. Reemplazar SharedPreferences por Room
3. Conectar a un backend real mediante REST/MQTT
4. Agregar autenticación y notificaciones push
5. Implementar pruebas automatizadas

Con estas mejoras, la app podrá evolucionar de un prototipo académico a un producto viable de seguridad IoT.

---

*Documento generado basado en el código fuente de SecureMotion (app/src/main/java/com/example/securemotion/)*