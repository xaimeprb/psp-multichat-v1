# PSP Swing LAN Multichat — v1

> Chat **cliente/servidor** para **red local (LAN)** en **Java 21**, con **Swing** y **sockets TCP**.  
> Versión **v1**: mensajería básica entre IPs con interfaz gráfica. Minimalista, estable y pensado para aprender PSP “de verdad”.

## 🎯 Objetivo
Demostrar, de forma clara y verificable, los fundamentos de **Programación de Servicios y Procesos**:
- Comunicación en red (TCP), **framing** de mensajes y codificación **UTF-8**.
- Concurrencia con **hilos** (acceptor + 1 hilo lector por cliente).
- Separación **UI (Swing)** ↔ **red** sin bloquear el **EDT**.
- Diseño de un **protocolo** simple, legible y depurable.

---

## 🧩 De qué va (en dos párrafos)
Hay un **servidor** escuchando en un puerto (por defecto, 5050). Cada **cliente** se conecta, opcionalmente anuncia su *nick*, y envía mensajes de texto. El servidor **re-emite** (broadcast) cada mensaje a **todos los clientes** conectados. El cliente muestra los mensajes en una ventana Swing, con área de chat y estado de conexión.

No hay salas ni archivos en v1: es deliberado. Esta versión es el “esqueleto” robusto que valida red, hilos y UI. Todo lo demás (salas, privados, transferencia de ficheros, descubrimiento UDP) encaja encima sin romper nada.

---

## 🏗️ Arquitectura (alto nivel)

[ Cliente Swing ] --TCP--> [ Servidor TCP ] --TCP--> [ Cliente Swing ]
UI (EDT) acceptor UI (EDT)
hilo lector 1 hilo/cliente hilo lector
ChatConnection broadcast() ChatConnection

markdown
Copiar código

- **Servidor (bloqueante, claro):**
  - Hilo **acceptor** con `ServerSocket.accept()`.
  - Por cada conexión: **1 hilo lector** (`ClientHandler`) que interpreta líneas.
  - Difusión con una colección **thread-safe** (p. ej., `CopyOnWriteArrayList`).
- **Cliente (Swing):**
  - UI en **EDT**.  
  - **Hilo de red** dedicado que lee `readLine()` y publica en la UI con `SwingUtilities.invokeLater(...)`.
  - Capa de red encapsulada en `ChatConnection`.

---

## 🔤 Protocolo de mensajería (legible a ojo)

**Transporte:** TCP • **Codificación:** UTF-8 • **Framing:** *una línea = un mensaje* (`\n`)

- **Cliente → Servidor**
  - `HELLO|<nick>` &nbsp;*(opcional; si no llega, el servidor usa la IP del socket)*  
  - `MSG|<texto>`
- **Servidor → Clientes**
  - `FROM|<remitente>|<texto>`  
  - `SYS|<ip>|joined`  
  - `SYS|<ip>|left`

> Ventaja: puedes depurar con `telnet`/`nc`. No hay estados mágicos ni binarios ocultos.

---

## 🖥️ Interfaz (cliente Swing)

- **Pantalla de conexión**: host/IP, puerto, nick (opcional), botón *Conectar*.  
- **Pantalla de chat**: área de mensajes, input de texto, *Enter* envía (botón por defecto), estado de conexión.
- Auto-scroll y mensajes de sistema (`joined/left`) para entender qué ocurre.

---

## 🔧 Decisiones técnicas (y por qué)

- **Line-based + UTF-8:** simple de implementar y **legible**.  
- **1 hilo por cliente (lectura):** solución clásica; costo razonable para docencia y LAN.  
- **Difusión controlada:** escritura sincronizada por cliente; evita mezclar líneas.  
- **Sin NIO ni JSON en v1:** menos ruido, más foco en **PSP base**. La evolución a NIO/JSON es natural en v2.

---

## 🔐 Seguridad y límites (realistas para v1)

- Sin TLS (complica certificados en clase).  
- **Saneado** de caracteres de control y **límite** de longitud por mensaje (anti-flood básico).  
- LAN de confianza: perfecto para entorno académico y pruebas domésticas.

---

## 🧪 Qué puedes probar (rápido)

1. Abrir servidor y dos clientes en la misma máquina (*localhost*) o en dos PCs de la misma red.  
2. Enviar mensajes y ver el **broadcast** en tiempo real.  
3. Cerrar un cliente y observar el `SYS|<ip>|left` en los demás.  
4. Opcional: conectarte con `telnet <ip> 5050`, escribir `MSG|hola` y ver cómo entra en el chat.

---

## 📚 Qué se aprende (PSP “bien hecho”)

- **Sockets** TCP: `ServerSocket`, `Socket`, `InputStreamReader`, `PrintWriter`.  
- **Concurrencia**: hilos dedicados, sincronización mínima, cierre ordenado.  
- **UI no bloqueante**: separación de responsabilidades; `invokeLater` hacia el **EDT**.  
- **Protocolo**: diseño, framing, robustez ante entradas mal formadas.

---

## 🗺️ Roadmap (v1.1+)

- **Descubrimiento LAN** por **UDP multicast** (autoencontrar servidor).  
- **Salas** (`/join`, `/leave`) y **mensajes privados** (`/dm`).  
- **Transferencia de archivos** (handshake + chunks + checksum).  
- **“Está escribiendo…”**, reconexión automática y métricas básicas.  
- (Opcional) **TLS** con keystore autofirmado.

---

## 🧩 Estructura del repo

psp-swing-lan-multichat-v1/
├─ psp-chat-server/ # servidor TCP (broadcast)
│ └─ src/main/java/psp/chat/...
└─ psp-chat-client/ # cliente Swing (UI + red)
└─ src/main/java/psp/chat/...
