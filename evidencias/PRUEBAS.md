# PRUEBAS FUNCIONALES — SecureMotion Alarm IoT

Este documento describe los casos de prueba ejecutados para la aplicación SecureMotion, junto con sus capturas de pantalla correspondientes en esta carpeta `evidencias/`.

## Estructura de capturas sugerida

| Archivo | Pantalla / Momento |
|---------|-------------------|
| `01_login.png` | LoginActivity — inicio de sesión con nombre de usuario |
| `02_alarma_desarmada.png` | MainActivity — estado inicial "ALARMA DESARMADA" |
| `03_alarma_armada.png` | MainActivity — tras pulsar "Armar alarma" |
| `04_simulacion_movimiento.png` | MainActivity — tras pulsar "Simular movimiento" |
| `05_historial.png` | HistorialActivity — lista de eventos con hora corregida |

---

## Caso de prueba 1 — Inicio de sesión (LoginActivity)

| Campo | Valor |
|-------|-------|
| ID del caso | PRU-01 |
| Pantalla | LoginActivity (`activity_login.xml`) |
| Entrada | Nombre de usuario en `etUsername`, pulsar `btnLogin` |
| Resultado esperado | Se guarda el usuario en `StorageManager`, se registra evento "Sesión iniciada", se navega a `MainActivity` pasando `EXTRA_USERNAME` |
| Resultado obtenido | ✅ Pendiente de capturar |
| Evidencia | `01_login.png` |

**Código relevante:**
- `LoginActivity.kt` líneas 35-55: valida que el nombre no esté vacío, guarda username, añade evento al historial y lanza `MainActivity` con el extra.

---

## Caso de prueba 2 — Estado inicial de la alarma (MainActivity)

| Campo | Valor |
|-------|-------|
| ID del caso | PRU-02 |
| Pantalla | MainActivity (`activity_main.xml`) |
| Entrada | Abrir la app después del login |
| Resultado esperado | `tvAlarmState` muestra "ALARMA DESARMADA", `tvAlarmSubtitle` muestra "El monitoreo está en pausa", `tvMockResponse` muestra "STATUS=DISARMED" |
| Resultado obtenido | ✅ Pendiente de capturar |
| Evidencia | `02_alarma_desarmada.png` |

**Código relevante:**
- `MainActivity.kt` líneas 50-52: lee estado persistido y renderiza.
- `renderAlarmState()` líneas 118-129: estado DISARMED.

---

## Caso de prueba 3 — Armar la alarma (MainActivity)

| Campo | Valor |
|-------|-------|
| ID del caso | PRU-03 |
| Pantalla | MainActivity (`activity_main.xml`) |
| Entrada | Pulsar botón `btnArm` |
| Resultado esperado | `transport.sendCommand("ARM", ...)` responde "STATUS=ARMED", estado cambia a ARMED, `tvAlarmState` → "ALARMA ARMADA", `tvAlarmSubtitle` → "Sensores activos en espera de movimiento", se agrega evento "Alarma armada" al historial |
| Resultado obtenido | ✅ Pendiente de capturar |
| Evidencia | `03_alarma_armada.png` |

**Código relevante:**
- `MainActivity.kt` líneas 54-70: listener de `btnArm`.

---

## Caso de prueba 4 — Simulación de movimiento (MainActivity)

| Campo | Valor |
|-------|-------|
| ID del caso | PRU-04 |
| Pantalla | MainActivity (`activity_main.xml`) |
| Entrada | Pulsar botón `btnSimulateMotion` |
| Resultado esperado | `transport.sendCommand("SIMULATE_MOTION", ...)` responde, `tvMockResponse` se actualiza, si es "ALERT=MOTION_DETECTED" se agrega evento "Movimiento detectado" al historial |
| Resultado obtenido | ✅ Pendiente de capturar |
| Evidencia | `04_simulacion_movimiento.png` |

**Código relevante:**
- `MainActivity.kt` líneas 90-111: listener de `btnSimulateMotion`.

---

## Caso de prueba 5 — Historial de eventos (HistorialActivity)

| Campo | Valor |
|-------|-------|
| ID del caso | PRU-05 |
| Pantalla | HistorialActivity (`activity_historial.xml`) |
| Entrada | Pulsar `btnHistory` desde MainActivity |
| Resultado esperado | Se muestra `RecyclerView` con todos los eventos almacenados (login, armado, desarmado, movimiento), cada uno con tipo, detalle y timestamp con formato corregido (`AlarmEvent.nowFormatted()`) |
| Resultado obtenido | ✅ Pendiente de capturar |
| Evidencia | `05_historial.png` |

**Código relevante:**
- `HistorialActivity.kt` líneas 37-47: lee eventos de `StorageManager` y los muestra en el adaptador.
- `AlarmEvent.nowFormatted()`: genera timestamp con formato legible.

---

## Caso de prueba 6 — Desarmar la alarma (MainActivity)

| Campo | Valor |
|-------|-------|
| ID del caso | PRU-06 |
| Pantalla | MainActivity (`activity_main.xml`) |
| Entrada | Pulsar botón `btnDisarm` (desde estado armado) |
| Resultado esperado | `transport.sendCommand("DISARM", ...)` responde "STATUS=DISARMED", estado vuelve a DISARMED, `tvAlarmState` → "ALARMA DESARMADA", `tvAlarmSubtitle` → "El monitoreo está en pausa", se agrega evento "Alarma desarmada" |
| Resultado obtenido | ✅ Pendiente de capturar |
| Evidencia | (opcional) |

**Código relevante:**
- `MainActivity.kt` líneas 72-88: listener de `btnDisarm`.

---

## Resumen de resultados

| Caso | Descripción | Estado | Evidencia |
|------|-------------|--------|-----------|
| PRU-01 | Inicio de sesión | Pendiente de evidenciar | `01_login.png` |
| PRU-02 | Estado inicial desarmada | Pendiente de evidenciar | `02_alarma_desarmada.png` |
| PRU-03 | Armar alarma | Pendiente de evidenciar | `03_alarma_armada.png` |
| PRU-04 | Simular movimiento | Pendiente de evidenciar | `04_simulacion_movimiento.png` |
| PRU-05 | Historial de eventos | Pendiente de evidenciar | `05_historial.png` |
| PRU-06 | Desarmar alarma | Pendiente de evidenciar | — |

---

> **Nota:** Las capturas de pantalla deben tomarse directamente desde el emulador o dispositivo físico con la app instalada y ejecutándose. Coloca las imágenes `.png` o `.jpg` dentro de esta carpeta `evidencias/` con los nombres indicados arriba.