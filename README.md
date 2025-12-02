📱 ApuntesAPP — Gestor Inteligente de Notas en Android

Versión Final — rama version_final

ApuntesAPP es una aplicación móvil desarrollada en Java + Android Studio, que permite gestionar notas de texto, notas de voz y fotografías, integrando funcionalidades modernas como:

Grabación de audio

Transcripción automática (SpeechRecognizer de Google)

Traducción a inglés mediante API REST

Exportación a Word (.docx)

Apertura automática del archivo Word

Edición de notas

Agregado de fotografías mediante cámara

Autenticación biométrica (huella digital / rostro)

Base de datos local (SQLite)

Es un proyecto creado por Leonardo Pérez Ruz, estudiante de Ingeniería en Informática, como parte de su aprendizaje en desarrollo Android profesional.

🚀 Características Principales
🎙️ 1. Grabación y Transcripción de Audio

Graba audio en formato .3gp

Transcribe automáticamente lo grabado a texto

Muestra la transcripción en pantalla

Guarda audio + texto como nota completa

🌐 2. Traducción de Notas (API REST)

Traduce la transcripción o contenido de la nota de Español → Inglés

Uso de API MyMemory Translate mediante Retrofit

Manejo de errores en red y validaciones

📝 3. Exportación a Word + Descarga Automática

Genera archivo .docx con Apache POI

Incluye título, contenido y transcripción

Guarda el archivo en:

/storage/emulated/0/Documents/ApuntesAPP/


El archivo se abre automáticamente con Word, WPS u otra app compatible

Compatible con Android 10 a 14

📸 4. Cámara Integrada

Toma fotografías directamente desde la app

Guarda la imagen vinculada a la nota

Compatible con FileProvider

✏️ 5. Edición Completa de Notas

Editar título

Editar contenido

Guardar cambios en SQLite

🔐 6. Autenticación Biométrica

Inicio de sesión por huella digital o rostro

Uso de BiometricPrompt

Compatible con sensores modernos Android

💾 7. Base de Datos Local (SQLite)

Cada nota contiene:

Título

Texto

Transcripción

Ruta de imagen

Ruta de audio

Fechas de creación / modificación

Todo almacenado de forma local, rápida y segura.

🧱 Tecnologías Utilizadas
Componente	Tecnología
Lenguaje	Java 17
Entorno	Android Studio Narwhal
Base de datos	SQLite
API REST	Retrofit + MyMemory Translate
Word Export	Apache POI
UI	ConstraintLayout + ViewBinding
Biometría	BiometricPrompt
Compatibilidad	Android 8.0 – Android 14
Control de versiones	Git + GitHub
📂 Estructura del Proyecto
app/
 ├── java/com.example.apuntesapp/
 │     ├── Actividades
 │     │     ├── InicioSesionActivity
 │     │     ├── BiometriaActivity
 │     │     ├── PrincipalActivity
 │     │     ├── GrabadoraVozActivity
 │     │     ├── DetalleNotaActivity
 │     │     ├── EditarNotaActivity
 │     │     ├── NotasGuardadasActivity
 │     │     └── NuevaNotaActivity
 │     │
 │     ├── Adaptadores
 │     ├── Base de datos (RepositorioNotas)
 │     ├── Modelos (ModeloNota)
 │     ├── Utilidades (PermisosUtil, RetrofitClient)
 │     ├── AyudanteExportarWord.java
 │
 ├── res/layout/
 │     ├── activity_grabadora_voz.xml
 │     ├── activity_detalle_nota.xml
 │     ├── activity_editar_nota.xml
 │     ├── activity_inicio_sesion.xml
 │     ├── activity_principal.xml
 │
 └── AndroidManifest.xml

📦 Instalación y Ejecución
🔧 Requisitos

Android Studio 2024.1.2 o superior

Java 17

Gradle 8

Emulador Android o dispositivo real

▶️ Ejecutar el proyecto

Clonar repositorio:

git clone https://github.com/AlumnoLeonardo/ApuntesAPP.git


Abrir en Android Studio

Sincronizar Gradle

Ejecutar en dispositivo/emulador

🛡️ Permisos Utilizados

CAMERA

RECORD_AUDIO

READ_EXTERNAL_STORAGE

WRITE_EXTERNAL_STORAGE (solo hasta Android 10)

Biometría (huella / rostro)

🙋‍♂️ Autor

Leonardo Pérez Ruz
Estudiante de Ingeniería en Informática
Universidad Santo Tomás – Iquique
Desarrollador de Aplicaciones Android

⭐ Estado del Proyecto

Rama principal: version_final
Estado: 100% funcional

Si deseas continuar el desarrollo, puedes agregar:

Modo oscuro

Compartir notas por WhatsApp / Gmail

Sincronización en la nube

Respaldos automáticos

Reconocimiento de texto (OCR)
