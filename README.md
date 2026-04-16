# 🧊 SmartFridge - Tu Asistente Inteligente de Cocina 🍳

SmartFridge es una aplicación nativa para Android (Kotlin) diseñada para revolucionar la forma en la que gestionas los alimentos de tu nevera. Combina la potencia del almacenamiento en la nube con la Inteligencia Artificial Generativa para evitar el desperdicio de comida y sugerirte recetas creativas basadas en lo que tienes en casa.

---

## ✨ Características Principales

### 🔋 Gestión de Inventario Inteligente
*   **Inventario en Tiempo Real**: Añade, edita y elimina alimentos de tu nevera sincronizados en la nube con Supabase.
*   **Avisos de Caducidad**: El sistema detecta automáticamente los alimentos **Caducados** y los marca visualmente en rojo para alertarte.
*   **Control de Unidades**: Selector desplegable para unidades precisas (Kg, g, L, ml, uds.).

### 🤖 Escáner de Alimentos con IA (Gemini Vision)
*   **Detección Automática**: Haz una foto a tu nevera o ticket de compra y la IA identificará los productos, cantidades y categorías por ti.
*   **Ahorro de Tiempo**: Evita introducir manualmente cada producto; deja que Gemini haga el trabajo sucio.

### 👨‍🍳 Chef Virtual Personalizado
*   **Generación de Recetas**: Recetas únicas basadas **exclusivamente** en los ingredientes que tienes (y que no estén caducados).
*   **Filtros Inteligentes**: Elige el tipo de dieta (Vegana, Mediterránea, etc.) y el tiempo máximo de preparación (15, 30, 60 min).
*   **Deducción Automática**: Al pulsar el botón **"¡A cocinar!"**, la aplicación descuenta automáticamente del inventario las cantidades reales utilizadas en la receta.

### 🌓 Experiencia de Usuario Premium
*   **Modo Oscuro/Claro**: Adaptado totalmente a las preferencias del sistema operativo.
*   **Lectura por Voz (TTS)**: La aplicación puede leerte los pasos de la receta mientras cocinas para que no tengas que tocar la pantalla.
*   **Favoritos**: Guarda tus mejores descubrimientos culinarios para repetirlos cuando quieras.

---

## 🛠️ Stack Tecnológico

*   **Lenguaje**: [Kotlin](https://kotlinlang.org/) (Android Nativo)
*   **Arquitectura**: [MVVM](https://developer.android.com/topic/libraries/architecture/viewmodel) (Model-View-ViewModel) + LiveData.
*   **UI**: XML, ConstraintLayout, Material Design 3.
*   **Backend**: [Supabase](https://supabase.com/) (Auth & PostgreSQL).
*   **IA**: [Google Gemini API](https://ai.google.dev/) (Cerebro de la aplicación).
*   **Networking**: Ktor Client & HttpURLConnection.
*   **Serialización**: Kotlinx Serialization.

---

## 🚀 Instalación y Configuración

1.  **Clonar el repositorio**:
    ```bash
    git clone https://github.com/tu-usuario/SmartFridge.git
    ```
2.  **Configurar claves API**:
    Edita el archivo `local.properties` en la raíz del proyecto y añade tus credenciales:
    ```properties
    SUPABASE_URL=tu_url_de_supabase
    SUPABASE_ANON_KEY=tu_clave_anon_de_supabase
    GEMINI_API_KEY=tu_clave_api_de_google_ai_studio
    ```
3.  **Abrir en Android Studio**:
    Importa el proyecto, deja que Gradle se sincronice y ejecuta en tu dispositivo o emulador.

---

## 📝 Autor
Proyecto desarrollado por **Manuel Romero** como Trabajo de Fin de Grado (TFG) en la UAX.

---

## ⚖️ Licencia
Este proyecto se distribuye bajo la licencia MIT. Consulta el archivo `LICENSE` para más detalles.
