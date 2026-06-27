# AgroGuardian

Plataforma integral para el acompañamiento agrícola: diagnóstico de cultivos, planificación de rotaciones, clima, comunidad y asistencia con IA — disponible en **Android** y respaldada por un **API REST** en Django.

```
AgroGuardian/
├── androidApp/     # App móvil (Kotlin · Jetpack Compose)
├── backend/        # API REST (Django · DRF · JWT)
├── .gitmodules     # Submodule llama.cpp (inferencia local en Android)
└── README.md
```

---

## Módulos principales

| Módulo | Plataforma | Descripción |
|--------|------------|-------------|
| **CropGuardian** | Android | Diagnóstico de enfermedades con visión por computadora (TFLite) |
| **AgriBrain** | Android | Planificación de cultivos, rotaciones y proyecciones (TOPSIS) |
| **Clima y riego** | Android | Pronóstico y recomendaciones de agua |
| **Comunidad** | Android + Backend | Foro de preguntas y respuestas |
| **Auth** | Android + Backend | Registro, login y tokens JWT |
| **Chat IA** | Android | Asistente con modelos Groq y Llama local (JNI) |

---

## Requisitos

| Componente | Herramientas |
|------------|--------------|
| **Android** | Android Studio · JDK 17 · Android SDK · NDK (para llama.cpp) |
| **Backend** | Python 3.10+ · pip · virtualenv |

---

## Inicio rápido

### 1. Clonar el repositorio

```bash
git clone <url-del-repo> AgroGuardian
cd AgroGuardian

# Inicializar submodule de inferencia local (llama.cpp)
git submodule update --init --recursive
```

### 2. Backend (Django)

```bash
cd backend
python -m venv env
source env/bin/activate        # Windows: env\Scripts\activate
pip install -r requirements.txt
python manage.py migrate
python manage.py runserver
```

La API queda disponible en `http://127.0.0.1:8000/`.

| Endpoint | Ruta |
|----------|------|
| Admin | `/admin/` |
| Autenticación | `/auth/` |
| Foro | `/forum/` |

### 3. App Android

Abrir la carpeta `androidApp/` en Android Studio y ejecutar el módulo `:app`.

> **Nota:** la compilación nativa requiere que el submodule `llama.cpp` esté inicializado (ver paso 1).

---

## Submodule: llama.cpp

El proyecto Android incluye un **submodule de Git** apuntando a [llama.cpp](https://github.com/ggml-org/llama.cpp):

```
androidApp/app/src/main/cpp/third_party/llama.cpp
```

**¿Para qué sirve?** Es la biblioteca C/C++ que permite ejecutar modelos de lenguaje (LLM) **directamente en el dispositivo**, sin depender de internet. La app la consume vía JNI (`llama_jni`) desde `LlamaBridge.kt` para inferencia local en AgriBrain/Chat.

Comandos útiles:

```bash
# Clonar / actualizar el submodule
git submodule update --init --recursive

# Actualizar a la última versión rastreada por la rama del submodule
git submodule update --remote androidApp/app/src/main/cpp/third_party/llama.cpp
```

---

## Estructura del monorepo

```
androidApp/
├── app/                    # Módulo principal de la app
│   ├── src/main/java/      # UI (Compose), ViewModels, repositorios
│   ├── src/main/assets/    # Modelo TFLite y labels
│   └── src/main/cpp/       # JNI + llama.cpp (submodule)
├── gradle/
└── settings.gradle.kts

backend/
├── auth_app/               # Registro, login, JWT
├── forum/                  # Preguntas y respuestas
├── core/                   # Settings, URLs, WSGI/ASGI
├── manage.py
└── requirements.txt
```

---

## `.gitignore` por responsabilidad

| Archivo | Alcance |
|---------|---------|
| `.gitignore` (raíz) | OS, secretos (`.env`), IDE global, venvs en cualquier nivel |
| `androidApp/.gitignore` | Gradle, build, `.idea`, `.kotlin`, NDK |
| `androidApp/app/.gitignore` | Build del módulo `:app` |
| `backend/.gitignore` | Python, Django, SQLite, cachés, media/static local |

---

## Remotes de referencia

Este monorepo unifica dos proyectos originales:

- **Android:** `AgroGuardianAndroid`
- **Backend:** `AgroGuardianBackend`

---

## Licencia

Consultar los repositorios individuales y las licencias de dependencias de terceros (`llama.cpp`, modelos TFLite, etc.).
