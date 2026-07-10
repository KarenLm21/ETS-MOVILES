# ETS-MOVILES
### Sistema de búsqueda y transmisión de videos mediante Bluetooth

## Descripción

ETS-MOVILES es una aplicación Android desarrollada en Kotlin que permite buscar un video en YouTube desde un dispositivo cliente, descargarlo automáticamente en un dispositivo servidor y transmitirlo mediante Bluetooth para su reproducción.

El proyecto fue desarrollado con fines académicos para demostrar la integración de diferentes tecnologías móviles como Bluetooth Classic, consumo de información desde Internet y reproducción multimedia.

---

#  Características

-  Búsqueda de videos en YouTube.
-  Descarga automática del video seleccionado.
-  Comunicación mediante Bluetooth Classic.
-  Envío de archivos MP4 entre dispositivos.
-  Reproducción del video con ExoPlayer.
-  Historial de búsquedas.
-  Lista de favoritos.
-  Funciona completamente entre dispositivos Android.

---

#  Arquitectura

La aplicación está desarrollada siguiendo una arquitectura por capas. Cada paquete tiene una responsabilidad específica para mantener el código organizado y facilitar el mantenimiento

```
com.anakaren.bluetoothvideoplayer

├── bluetooth
├── model
├── network
├── repository
├── ui
├── utils
└── MainActivity
```

## bluetooth

Esta capa se encarga completamente de la comunicación Bluetooth entre los dispositivos. Contiene toda la lógica relacionada con Bluetooth.

<details>
<summary><strong>BluetoothController</strong></summary>

Es el administrador de Bluetooth dentro de la aplicación.

Se encarga de:

- Verificar si el dispositivo cuenta con Bluetooth.
- Comprobar si Bluetooth está habilitado.
- Solicitar y validar los permisos necesarios.
- Obtener el `BluetoothAdapter`.
- Servir como punto de acceso para el resto de las clases relacionadas con Bluetooth.

</details>

<details>
<summary><strong>BluetoothServer</strong></summary>

Representa el dispositivo que actuará como servidor.

Funciones principales:

- Crear un `BluetoothServerSocket`.
- Esperar conexiones entrantes mediante `accept()`.
- Permanecer escuchando hasta que un cliente solicite conectarse.
- Entregar el `BluetoothSocket` cuando la conexión se establece correctamente.

</details>

<details>
<summary><strong>BluetoothClient</strong></summary>

Representa el dispositivo cliente.

Funciones principales:

- Conectarse a un dispositivo servidor utilizando su dirección MAC.
- Crear un `BluetoothSocket`.
- Establecer la conexión con el servidor.
- Iniciar la comunicación una vez que la conexión es exitosa.

</details>

<details>
<summary><strong>BluetoothConnection</strong></summary>

Es la clase principal de comunicación.

Se encarga de:

- Enviar mensajes entre dispositivos.
- Recibir mensajes.
- Enviar archivos de video.
- Recibir archivos.
- Mantener abiertos los flujos de entrada y salida (`InputStream` y `OutputStream`).
- Gestionar la comunicación durante toda la sesión Bluetooth.

</details>

<details>
<summary><strong>Protocol</strong></summary>

Define el protocolo de comunicación utilizado entre ambos dispositivos.

Actualmente utiliza las siguientes etiquetas:

- `SEARCH` → Solicita la búsqueda de un video.
- `FILE` → Indica que se enviará un archivo.
- `MSG` → Envía mensajes de texto.
- `ERROR` → Notifica errores durante la comunicación.

Gracias a estas constantes, tanto el cliente como el servidor interpretan correctamente la información intercambiada.

</details>

## network

Esta capa se encarga de la comunicación con Internet. Permite buscar videos en YouTube, obtener su información y descargarlos para posteriormente enviarlos mediante Bluetooth.

<details>
<summary><strong>YouTubeProvider</strong></summary>

Es la clase principal para la obtención de videos desde YouTube.

Funciones principales:

- Realizar búsquedas utilizando palabras clave.
- Obtener los resultados de búsqueda.
- Seleccionar el video que será descargado.
- Obtener la URL directa del contenido multimedia.
- Descargar el archivo MP4.
- Guardar temporalmente el video para enviarlo mediante Bluetooth.

</details>

<details>
<summary><strong>NewPipeDownloader</strong></summary>

Implementa el descargador utilizado por la librería NewPipe Extractor.

Se encarga de:

- Realizar las solicitudes HTTP.
- Descargar la información requerida por NewPipe.
- Servir como intermediario entre la aplicación y los servicios de YouTube.

</details>

<details>
<summary><strong>ApiClient</strong></summary>

Centraliza la configuración del cliente HTTP.

Funciones:

- Configurar OkHttp.
- Establecer tiempos de espera.
- Administrar las conexiones HTTP utilizadas por la aplicación.

</details>

<details>
<summary><strong>PipedService</strong></summary>

Define los servicios utilizados para acceder a la información de videos.

Su objetivo es abstraer las operaciones de consulta y facilitar futuras modificaciones de la fuente de datos.

</details>

<details>
<summary><strong>PipedVideoRepository</strong></summary>

Centraliza el acceso a los datos relacionados con los videos.

Funciones:

- Obtener información del video.
- Organizar las respuestas recibidas.
- Separar la lógica de red de la lógica de la interfaz.

</details>

<details>
<summary><strong>PipedModels y SearchResponse</strong></summary>

Contienen los modelos utilizados para representar las respuestas obtenidas desde el servicio de búsqueda.

Permiten convertir la información recibida en objetos que pueden utilizarse dentro de la aplicación.

</details>

## model

Esta capa contiene los modelos de datos utilizados durante el funcionamiento de la aplicación.

<details>
<summary><strong>Message</strong></summary>

Representa un mensaje enviado entre los dispositivos mediante Bluetooth.

Se utiliza para transportar información como comandos o cadenas de texto durante la comunicación.

</details>

<details>
<summary><strong>Video</strong></summary>

Representa la información relacionada con un video.

Puede almacenar datos como:

- Nombre del video.
- Ruta del archivo.
- Identificador.
- Información utilizada durante la reproducción.

</details>

## repository

Esta capa centraliza el acceso a la información utilizada por la aplicación.

Su objetivo es desacoplar la lógica de negocio de la obtención de datos.

Actualmente permite:

- Acceder a la información de videos.
- Facilitar futuras integraciones con otras fuentes de datos.
- Mantener organizada la arquitectura del proyecto.


## utils

Esta carpeta contiene clases auxiliares que apoyan el funcionamiento general de la aplicación.

<details>
<summary><strong>FavoritesManager</strong></summary>

Administra la lista de videos favoritos.

Funciones:

- Guardar favoritos.
- Recuperar favoritos.
- Eliminar favoritos.
- Almacenar la información utilizando SharedPreferences.

</details>

<details>
<summary><strong>HistoryManager</strong></summary>

Administra el historial de búsquedas realizadas por el usuario.

Permite:

- Registrar cada búsqueda.
- Consultar el historial.
- Mantener la información almacenada localmente mediante SharedPreferences.

## ui

Esta capa corresponde a la interfaz gráfica de la aplicación.

Actualmente la interfaz principal se encuentra implementada en **MainActivity**, donde se coordinan todos los componentes visuales y las acciones del usuario.

Funciones principales:

- Mostrar el estado de la conexión Bluetooth.
- Listar los dispositivos vinculados.
- Permitir seleccionar el modo Servidor o Cliente.
- Capturar la búsqueda del video.
- Mostrar el reproductor multimedia.
- Visualizar el historial y los favoritos.

## MainActivity

Es la actividad principal de la aplicación y actúa como el punto de integración de todos los componentes.

Se encarga de:

- Inicializar la interfaz gráfica.
- Configurar Bluetooth.
- Administrar el modo Cliente y Servidor.
- Enviar solicitudes de búsqueda.
- Recibir respuestas del servidor.
- Controlar la reproducción mediante ExoPlayer.
- Coordinar la interacción entre las capas de Bluetooth, Network, Repository y Utils.

Aunque concentra la interacción de la aplicación, la lógica específica de cada funcionalidad se encuentra distribuida en las diferentes capas, siguiendo el principio de separación de responsabilidades.


</details>
---

# Flujo de funcionamiento

```text
Cliente

↓

Escribe el nombre del video

↓

Bluetooth

↓

Servidor

↓

Búsqueda en YouTube

↓

Descarga del video

↓

Bluetooth

↓

Cliente

↓

Reproducción
```

---

# Tecnologías utilizadas

- Kotlin
- Android Studio
- Bluetooth Classic
- Media3 ExoPlayer
- OkHttp
- NewPipe Extractor
- SharedPreferences
- Material Design

---

#  Estructura principal

```
app/
 ├── bluetooth/
 ├── model/
 ├── network/
 ├── repository/
 ├── ui/
 ├── utils/
 └── MainActivity.kt
```

---

# Proceso de Instalación

1. Clonar el repositorio.

```
git clone https://github.com/KarenLm21/ETS-MOVILES.git
```

2. Abrir el proyecto en Android Studio.

3. Sincronizar Gradle.

4. Ejecutar la aplicación en dos dispositivos Android con Bluetooth habilitado.

---

# Requisitos

- Android 10 o superior
- Bluetooth habilitado
- Conexión a Internet en el dispositivo servidor
- Android Studio Hedgehog o superior



# Autor

**Ana Karen León Martínez**

Escuela Superior de Cómputo (ESCOM)

Instituto Politécnico Nacional



