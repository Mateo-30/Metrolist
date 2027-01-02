<div align="center">

# Bloodlist

**Reproductor moderno de YouTube Music para Android (`arm64-v8a`), potenciado por un núcleo nativo en [Blood](https://blood-lang.org) `0.0.30`, letras palabra por palabra estilo Instagram y estilo visual Liquid Glass en AGSL.**

[![Blood](https://img.shields.io/badge/Blood-0.0.30%20pre--alpha-b91c1c?style=for-the-badge)](https://blood-lang.org)
[![Android](https://img.shields.io/badge/Android-arm64--v8a%20%7C%20API%2024+-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Mateo-30/Bloodlist)
[![Kotlin](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge)](LICENSE)

> **Rama activa:** `bloodlist` · **Fork de:** [MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist) · **Inspirado en la arquitectura nativa de:** [BloodyTube](https://github.com/harshabuddala/bloodytube)

</div>

---

## ⚠️ Aviso importante sobre Blood

Blood está en etapa **early pre-alpha** (`0.0.30`). Por seguridad:
- **No se usa `crypto` ni `tls` de Blood** (sin auditar) para las sesiones ni el tráfico de red de tu cuenta.
- Blood se ejecuta exclusivamente en **lógica pura compilada a `android-arm64` (`libblood_core.a`)**, enlazada mediante C/JNI con alineación de página de `16 KB` (`-Wl,-z,max-page-size=16384`).

---

## ✨ Características principales

- **Núcleo nativo en Blood (`blood_core/`):** cálculos de letras, tiempos, similitud de texto, búsqueda difusa, duración de playlists y manipulación de JSON ejecutándose en código nativo AArch64 sin recolector de basura.
- **Letras sincronizadas estilo Instagram + pestaña `mateop_30`:** controles independientes para desenfoque de portada y video (ajustables de `1%` en `1%`, incluyendo `0%` nítido) y animaciones palabra por palabra.
- **Efecto Liquid Glass nativo en AGSL (`RuntimeShader`):** refracción en tiempo real, dispersión cromática RGB en bordes squircle, luz especular y brillo al pulsar en barras flotantes, mini reproductor, botones del reproductor, menús, chips, hojas inferiores y diálogos.
- **Optimizado para `arm64-v8a` (POCO X4 Pro 5G):** APK `fossRelease` compilado con R8, sin Sentry ni rastreadores, con una librería nativa compacta (`libbloodlist_core.so`).

---

## 🏗️ Arquitectura híbrida (Blood + C/JNI + Kotlin)

```mermaid
flowchart LR
    subgraph Android["Android APK · arm64-v8a"]
        UI["Jetpack Compose UI\n(mateop_30, Liquid Glass AGSL,\nInstagram Lyrics)"]
        SVC["Servicios Android\n(Media3 ExoPlayer, Descargas,\nNotificaciones, Red TLS)"]
        KT["BloodCore.kt\n(expect / actual JNI)"]
        JNI["bloodlist_bridge.c\n(CMake · 16 KB aligned)"]
        BLOOD["blood_core/\n(Blood 0.0.30 · staticlib\nlibblood_core.a + blood_core.h)"]
    end

    UI --> KT
    SVC --> KT
    KT --> JNI
    JNI --> BLOOD
```

### ¿Qué vive en Blood (`blood_core/`)?

| Módulo Blood | Funciones exportadas (`@export`) | Qué reemplaza en Kotlin |
| --- | --- | --- |
| `string_metrics.blood` | `bl_levenshtein_distance`, `bl_levenshtein_similarity`, `bl_jaro_winkler`, `bl_fuzzy_token_score`, `bl_fuzzy_rank_indices` | Bucles duplicados de Levenshtein en `MusicVideoMatcher`, `MusicVideoLyricsRetimer` y `PaxsenixLyricsProvider`; `jaroWinkler` y `fuzzyScore` en `VoiceSearchMatcher`. |
| `lyrics_timing.blood` | `bl_lrc_offset_ms`, `bl_parse_timestamp_ms`, `bl_combined_lyrics_offset_ms`, `bl_shift_timestamp_ms`, `bl_find_current_line_index`, `bl_compute_line_end_time`, `bl_word_progress_ratio`, `bl_assign_line_alignments` | Regex y cálculos de desplazamiento en `LrcTiming.kt`, búsqueda de línea activa, cálculo de fin de línea seguro contra overflow y alineación de agentes en `LyricsUtils.kt`. |
| `collection_ops.blood` | `bl_playlist_total_duration` | Reemplaza y elimina por completo `shared/.../model/PlaylistDuration.kt`. |
| `json_ops.blood` | `bl_validate_json`, `bl_strip_json_array_item`, `bl_extract_json_string` | Reemplaza el parseo DOM (`Json.parseToJsonElement`) al limpiar encabezados intro en `LyprioIntroHeader.kt`. |

### ¿Qué permanece en Kotlin / Android?

- **Interfaz y animaciones:** Jetpack Compose, tema Liquid Glass (AGSL), pestaña `mateop_30` y animaciones palabra por palabra (`FlowRow`, `derivedStateOf`, `graphicsLayer`).
- **Ciclo de vida y multimedia:** `Activity`, servicios de audio en segundo plano, notificaciones multimedia, ExoPlayer/Media3 y descargas locales.
- **Red y criptografía:** OkHttp/Ktor y sesiones TLS de YouTube Music (mientras `crypto`/`tls` de Blood sigan sin auditar).

---

## 🛠️ Compilación en Linux x86-64

> Blood en `0.x` solo recomienda **Linux x86-64 / arm64** o **macOS arm64** para compilar (el binario de Windows es experimental).

### Requisitos

- **JDK 25** (Eclipse Temurin)
- **Android SDK `37.2`**, `build-tools 37.0.0`, **Android NDK `27+` / `30.0.16248370`** (Clang 18+ requerido por Blood `0.0.30` para AArch64) y **CMake `3.22+` / `4.1.2`**
- **Blood `0.0.30`**

### 1. Instalar Blood

```bash
curl -fsSL https://blood-lang.org/install.sh | sh
export PATH="$HOME/.blood/bin:$PATH"
blood --version
```

### 2. Clonar el repositorio (rama `bloodlist`)

```bash
git clone --recurse-submodules -b bloodlist https://github.com/Mateo-30/Bloodlist.git
cd Bloodlist
```

### 3. Probar y compilar el núcleo en Blood (`blood_core/`)

```bash
cd blood_core
blood check
blood test
cd ..
./blood_core/build_android.sh
```

Esto genera `androidApp/build/blood_core/libblood_core.a` y `androidApp/build/blood_core/blood_core.h` (con `--rt-prefix bloodlist_rt`).

### 4. Compilar el APK release (`arm64-v8a`)

```bash
./gradlew :androidApp:assembleFossRelease -x :androidApp:lintVitalFossRelease --no-daemon
```

El APK final queda listo en:

```text
androidApp/build/outputs/bloodlist/Bloodlist-mateop_30.apk
```

También incluye un workflow automatizado en [`.github/workflows/bloodlist-android.yml`](.github/workflows/bloodlist-android.yml) que ejecuta `blood check`, `blood test`, compila `libblood_core.a` y genera `Bloodlist-mateop_30.apk` como artefacto.

---

## 📁 Estructura relevante

```text
Bloodlist/
├── blood_core/                         # Núcleo nativo en Blood 0.0.30
│   ├── package.blood                   # Manifiesto y lista ffi.symbols
│   ├── string_metrics.blood            # Levenshtein, Jaro-Winkler, fuzzy search
│   ├── lyrics_timing.blood             # Offsets LRC, timestamps, alineación
│   ├── collection_ops.blood            # Duración total de playlists
│   ├── json_ops.blood                  # Validación y recorte JSON puro
│   ├── ffi_exports.blood               # Puntos de entrada C ABI (@export)
│   ├── blood_core_tests.blood          # Suite de pruebas nativas (blood test)
│   └── build_android.sh                # Script para android-arm64 staticlib
├── androidApp/
│   ├── src/main/cpp/
│   │   ├── bloodlist_bridge.c          # Puente C/JNI seguro hacia blood_core.h
│   │   └── CMakeLists.txt              # Enlace estático con página de 16 KB
│   └── build.gradle.kts                # Variant foss (com.bloodlist.music, arm64-v8a)
├── shared/src/
│   ├── commonMain/.../blood/BloodCore.kt
│   ├── androidMain/.../blood/BloodCore.android.kt
│   └── skikoMain/.../blood/BloodCore.skiko.kt
└── .github/workflows/
    └── bloodlist-android.yml           # CI Linux x86-64 para Bloodlist APK
```

---

## 🙏 Créditos y licencia

- **Proyecto base:** [MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist) (licencia GPL-3.0).
- **Lenguaje nativo:** [anomalyco/blood](https://github.com/anomalyco/blood) ([blood-lang.org](https://blood-lang.org)).
- **Referencia Android + Blood:** [harshabuddala/bloodytube](https://github.com/harshabuddala/bloodytube).
- **Óptica Liquid Glass (MIT):** [bilalgursen/liquid-glass](https://github.com/bilalgursen/liquid-glass) y [unzoid/liquid-glass](https://github.com/unzoid/liquid-glass).
- **Licencia:** Este proyecto se distribuye bajo los términos de **GPL-3.0** — consulta [`LICENSE`](LICENSE).
