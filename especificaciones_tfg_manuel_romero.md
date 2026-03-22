# Especificaciones y Requerimientos del Proyecto
## Aplicación Android de Gestión de Alimentos con IA Generativa

**Autor:** Manuel Romero Martínez  
**Tipo:** Proyecto de Fin de Grado  
**Plataforma:** Android (nativa)  
**Versión del documento:** 1.0  

---

## 1. Descripción General

El proyecto consiste en el desarrollo de una aplicación móvil nativa para Android orientada a la gestión inteligente de alimentos. La aplicación permite al usuario mantener un inventario actualizado de los productos disponibles en su nevera y despensa y, mediante inteligencia artificial generativa, sugerir recetas personalizadas basadas en los ingredientes disponibles. La autenticación de usuarios y el almacenamiento de datos se gestionarán a través de **Supabase**, plataforma backend que provee base de datos PostgreSQL en la nube, autenticación y API REST/Realtime de forma integrada.

---

## 2. Objetivos del Proyecto

### 2.1 Objetivos Principales

| ID | Objetivo | Descripción |
|----|----------|-------------|
| OBJ-01 | Gestión de inventario | Permitir al usuario añadir, editar y eliminar productos (CRUD) de su despensa virtual. |
| OBJ-02 | Integración de IA | Conectar la aplicación con un modelo de lenguaje (Gemini o GPT-4) para la generación de recetas personalizadas. |
| OBJ-03 | Interfaz de usuario | Crear una interfaz moderna, intuitiva y funcional con una experiencia de usuario agradable. |
| OBJ-04 | Autenticación y backend | Implementar un sistema de registro e inicio de sesión seguro mediante Supabase Auth, con datos sincronizados en la nube. |

---

## 3. Requisitos Funcionales

### 3.1 Módulo de Inventario

**RF-01 — Registro de alimentos**
- El usuario podrá añadir nuevos alimentos al inventario.
- Cada alimento tendrá como atributos: nombre, cantidad, categoría y fecha de caducidad.

**RF-02 — Edición de alimentos**
- El usuario podrá modificar los datos de cualquier alimento registrado.

**RF-03 — Eliminación de alimentos**
- El usuario podrá eliminar alimentos individualmente del inventario.

**RF-04 — Categorización de alimentos**
- Los alimentos se organizarán por categorías (lácteos, carnes, frutas, verduras, cereales, etc.).

**RF-05 — Persistencia de datos**
- Los datos del inventario se almacenarán en la base de datos PostgreSQL de **Supabase**, sincronizándose en la nube y siendo accesibles desde cualquier dispositivo del usuario.
- Se podrá implementar una caché local ligera para mejorar la experiencia en condiciones de conectividad limitada.

---

### 3.2 Módulo de Recetas con IA

**RF-06 — Generación de recetas**
- La aplicación enviará la lista de ingredientes disponibles al modelo de IA y recibirá una o varias recetas personalizadas como resultado.

**RF-07 — Filtros de búsqueda**
- El usuario podrá filtrar las recetas sugeridas según:
  - Tipo de dieta (vegetariana, vegana, sin gluten, etc.)
  - Tiempo estimado de preparación.

**RF-08 — Recetas favoritas**
- El usuario podrá guardar recetas en una sección de favoritos para consultarlas posteriormente.

---

### 3.3 Funcionalidades Extra (Opcionales / Valor Añadido)

**RF-09 — Escaneo de alimentos por foto**
- El usuario podrá fotografiar sus alimentos y, mediante visión por computador con IA, la aplicación identificará y categorizará automáticamente cada producto, añadiéndolo al inventario.

**RF-10 — Descuento automático de stock**
- Una vez seleccionada una receta para cocinar, la aplicación eliminará automáticamente del inventario los ingredientes utilizados en dicha receta.

**RF-11 — Información nutricional**
- Junto con cada receta, la IA proporcionará una estimación de las calorías y macronutrientes (proteínas, hidratos de carbono y grasas).

**RF-12 — Lectura de pasos en voz alta**
- La aplicación incluirá un botón para leer los pasos de la receta en voz alta, facilitando su uso mientras se cocina sin necesidad de tocar el dispositivo.

**RF-13 — Alertas de caducidad**
- La aplicación notificará al usuario sobre los alimentos próximos a caducar y podrá sugerir recetas que prioricen el uso de dichos ingredientes.

---

### 3.4 Módulo de Autenticación (Supabase Auth)

**RF-14 — Registro de usuario**
- El usuario podrá crear una cuenta nueva mediante correo electrónico y contraseña a través de Supabase Auth.

**RF-15 — Inicio de sesión**
- El usuario podrá iniciar sesión con sus credenciales. Se gestionará la sesión mediante tokens JWT emitidos por Supabase.

**RF-16 — Cierre de sesión**
- El usuario podrá cerrar sesión desde la aplicación, invalidando el token de sesión activo.

**RF-17 — Recuperación de contraseña**
- Supabase Auth gestionará el flujo de recuperación de contraseña mediante correo electrónico.

**RF-18 — Datos vinculados al usuario**
- Todo el inventario y las recetas favoritas estarán asociados al `user_id` de Supabase, garantizando el aislamiento de datos entre usuarios.

---

| ID | Categoría | Descripción |
|----|-----------|-------------|
| RNF-01 | Usabilidad | La interfaz deberá ser intuitiva y seguir las directrices de Material Design de Android. |
| RNF-02 | Rendimiento | La aplicación deberá responder en menos de 3 segundos en operaciones de lectura/escritura contra Supabase con buena conectividad. |
| RNF-03 | Seguridad | Las credenciales de Supabase (URL y anon key) no se almacenarán en texto plano en el código; se gestionarán mediante variables de entorno o ficheros de configuración excluidos del control de versiones. |
| RNF-04 | Seguridad de datos | Se aplicarán políticas de Row Level Security (RLS) en Supabase para garantizar que cada usuario solo acceda a sus propios datos. |
| RNF-05 | Escalabilidad | La arquitectura debe permitir incorporar nuevas funcionalidades de IA en el futuro. |
| RNF-06 | Compatibilidad | La aplicación será compatible con Android API nivel 26 (Android 8.0) o superior. |
| RNF-07 | Mantenibilidad | El código seguirá el patrón de arquitectura MVVM para facilitar su mantenimiento y testabilidad. |

---

## 5. Stack Tecnológico

| Componente | Tecnología |
|------------|------------|
| Entorno de desarrollo | Android Studio |
| Lenguaje de programación | Kotlin |
| Base de datos | Supabase (PostgreSQL en la nube) |
| Autenticación | Supabase Auth (email/password + JWT) |
| Cliente Supabase Android | supabase-kt (cliente oficial de Supabase para Kotlin) |
| Diseño de interfaz | ConstraintLayout |
| Gestión de imágenes | Glide o Coil |
| Integración con IA (texto) | API de OpenAI (GPT-4) o Google AI SDK (Gemini) |
| Integración con IA (visión) | Google ML Kit o API multimodal de Gemini Vision |
| Text-to-Speech | Android TTS (TextToSpeech API nativa) |

---

## 6. Arquitectura de la Aplicación

Se propone una arquitectura **MVVM (Model-View-ViewModel)** con los siguientes componentes:

```
app/
├── data/
│   ├── supabase/      # Cliente Supabase, repositorios de BD y Auth
│   └── remote/        # Clientes de API (OpenAI / Gemini)
├── domain/
│   ├── model/         # Modelos de dominio (Alimento, Receta, Usuario, etc.)
│   └── repository/    # Interfaces de repositorio
├── ui/
│   ├── auth/          # Pantallas de login, registro y recuperación de contraseña
│   ├── inventory/     # Pantallas y ViewModel de inventario
│   ├── recipes/       # Pantallas y ViewModel de recetas
│   └── favorites/     # Pantallas y ViewModel de favoritos
└── utils/             # Helpers, extensiones, constantes
```

---

## 7. Modelo de Datos Principal

### Entidad: `Alimento`

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | UUID (PK) | Identificador único generado por Supabase |
| `user_id` | UUID (FK) | Referencia al usuario propietario (Supabase Auth) |
| `nombre` | String | Nombre del producto |
| `cantidad` | Float | Cantidad disponible |
| `unidad` | String | Unidad de medida (g, ml, uds.) |
| `categoria` | String | Categoría del alimento |
| `fechaCaducidad` | Date? | Fecha de caducidad (opcional) |
| `imagenUrl` | String? | URL de imagen almacenada en Supabase Storage (opcional) |

### Entidad: `RecetaFavorita`

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | UUID (PK) | Identificador único generado por Supabase |
| `user_id` | UUID (FK) | Referencia al usuario propietario (Supabase Auth) |
| `titulo` | String | Nombre de la receta |
| `instrucciones` | String | Pasos de elaboración |
| `ingredientes` | JSONB | Lista de ingredientes |
| `calorias` | Float? | Estimación calórica (opcional) |
| `macros` | JSONB? | Macronutrientes (opcional) |
| `fechaGuardado` | Timestamp | Fecha en que se guardó |

---

## 8. Interfaces Principales (Pantallas)

| Pantalla | Descripción |
|----------|-------------|
| **Login / Registro** | Pantallas de autenticación mediante Supabase Auth (email y contraseña). |
| **Recuperar contraseña** | Flujo de recuperación de acceso gestionado por Supabase Auth. |
| **Inventario** | Lista de todos los alimentos registrados, con opciones de búsqueda y filtro por categoría. |
| **Añadir/Editar Alimento** | Formulario para crear o modificar un producto del inventario. |
| **Escanear Alimento** | Acceso a la cámara para identificar alimentos mediante IA (funcionalidad extra). |
| **Generador de Recetas** | Pantalla donde el usuario ajusta filtros y solicita recetas a la IA. |
| **Detalle de Receta** | Visualización completa de la receta con pasos, macros y botón de lectura por voz. |
| **Favoritos** | Listado de recetas guardadas por el usuario. |
| **Alertas de Caducidad** | Listado de alimentos próximos a caducar con sugerencias. |

---

## 9. Dependencias Externas

| Servicio | Uso | Observaciones |
|----------|-----|---------------|
| Supabase | Base de datos (PostgreSQL), autenticación y almacenamiento | Plan gratuito disponible. Requiere URL del proyecto y anon key. |
| OpenAI API (GPT-4) | Generación de recetas y nutrición | Requiere API Key. Coste por tokens. |
| Google AI SDK (Gemini) | Alternativa a OpenAI para texto y visión | Integración nativa en ecosistema Android. |
| Google ML Kit | Visión por computador (escaneo de alimentos) | SDK local, sin coste por llamada. |

---

## 10. Criterios de Aceptación

- El usuario puede registrarse, iniciar sesión y cerrar sesión correctamente mediante Supabase Auth.
- Los datos del inventario de un usuario no son accesibles por otros usuarios (RLS activo en Supabase).
- El usuario puede gestionar su inventario de forma completa (crear, leer, actualizar y eliminar alimentos), con los cambios reflejados en la base de datos de Supabase.
- La aplicación genera al menos una receta coherente basada en los ingredientes del inventario en un tiempo inferior a 10 segundos.
- El sistema de favoritos persiste las recetas guardadas entre sesiones y dispositivos.
- Los filtros de dieta y tiempo reducen correctamente el conjunto de recetas sugeridas.
- La interfaz supera una evaluación básica de usabilidad sin formación previa del usuario.

---

## 11. Posibles Riesgos

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|-------------|---------|------------|
| Latencia elevada en llamadas a la API de IA | Media | Alto | Implementar estados de carga y timeout configurables. |
| Latencia o caídas del servicio Supabase | Baja | Alto | Mostrar mensajes de error claros y reintentos automáticos. |
| Coste económico de la API de OpenAI | Media | Medio | Priorizar Gemini (mayor cuota gratuita) o limitar llamadas. |
| Exposición accidental de credenciales Supabase | Baja | Alto | Usar ficheros de configuración locales excluidos de git y RLS activo. |
| Precisión limitada del escaneo de alimentos | Alta | Medio | Permitir corrección manual tras el escaneo automático. |
| Cambios en las APIs externas | Baja | Alto | Abstraer las integraciones detrás de interfaces de repositorio. |

---

*Documento generado a partir de la propuesta original del proyecto de fin de grado.*
