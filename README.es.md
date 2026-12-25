[English](README.md) | Español

# Ariadna

**Asistente accesible de guía sensorial para personas ciegas, con baja visión o usuarias de línea braille.** Inspirada en el *hilo de Ariadna* y diseñada con la paleta de la piedra **Larimar** de Barahona, República Dominicana, Ariadna guía la cámara mediante sonido, vibración y voz para que leas códigos, documentos, envases y próximamente billetes con autonomía.

> Derivada de **SenseScan** (Licencia Apache 2.0) de Martín Baldassarre; consulta [NOTICE](NOTICE) y [LICENSE](LICENSE).

---

## Qué hace Ariadna

| Capacidad | Hoy |
| :--- | :--- |
| **Guía sensorial en vivo** | Paneo estéreo, tono y pulsos hápticos orientan la cámara hacia códigos de barras y QR sin necesidad de ver la pantalla. |
| **Imágenes, documentos y portapapeles** | Lee códigos desde la galería, archivos compartidos (PDF, Word, Excel, PowerPoint, LibreOffice) o el portapapeles (alternativa WCAG 2.5.4). |
| **Significado real, no texto crudo** | Anuncia enlaces (con dominio real y alertas de phishing), Wi-Fi, contactos, eventos, pagos SEPA/suizo/Pix/UPI/pagoPA/cripto, facturas ARCA/AEAT, documentos, 2FA, QR de claves de acceso (passkeys) y códigos GS1 DataMatrix/DataBar. |
| **Anunciar primero, nunca actuar solo** | Nada se abre, llama, conecta ni paga sin un toque explícito y la confirmación del propio sistema. |
| **Texto de envases y etiquetas** | OCR en el dispositivo para envases y vencimientos, más etiquetas personales guardadas localmente. |

### Hacia dónde va Ariadna

Sigue el avance en [docs/roadmap.md](docs/roadmap.md) y en los [Issues de GitHub](https://github.com/Row0902/SenseScan/issues):

- **Design System Larimar y Jetpack Compose** — módulo agnóstico `:design-system` con contraste WCAG 2.2 AA/AAA, visor de cámara real en vivo, interfaz delicada con pocos botones y superficies Liquid Glass / vidrio esmerilado con respaldo sólido.
- **Modo nativo de lector de pantalla** — elige entre delegar los anuncios a tu lector activo (TalkBack, Jieshuo, VoiceOver con `LiveRegionMode` / `AccessibilityNotification.Announcement`), voz interna TTS o solo sonido y vibración.
- **Reconocimiento de billetes sin conexión** — motor LiteRT en el dispositivo al estilo Cash Reader, priorizando **DOP**, **USD** y **EUR**.
- **Paridad iOS con Liquid Glass** — interfaz SwiftUI moderna para iOS 26+ con respaldo limpio en iOS 16–25.

---

## Inicio rápido

### Ejecutar la suite determinista de reglas (Node 24+, sin instalaciones)

```bash
node tools/contract/check-contract.mjs
node --test tools/contract/check-contract.test.mjs
```

### Compilar y probar Android (requiere JDK 17 y Android SDK)

```bash
./gradlew checkContract
./gradlew :guidance-core:jvmTest
./gradlew :scanner-android:testDebugUnitTest :feedback-android:testDebugUnitTest :ui-android:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :ui-android:lintDebug :app:lintDebug
```

> En Windows, configura `GRADLE_USER_HOME` en una ruta sin acentos para evitar fallos en los workers de pruebas.

---

## Arquitectura y estándares de ingeniería

Ariadna aplica **Arquitectura Limpia / Hexagonal orientada a objetos**, **descomposición en Fachada**, **Diseño Atómico** y separación estricta **KMP**:

| Documento | Contenido |
| :--- | :--- |
| [CONTRACT.md](CONTRACT.md) | Contrato exigible y reglas deterministas `R01`–`R16` (ratchets + gates de CI) |
| [docs/architecture.md](docs/architecture.md) | Capas, política de Fachada, validación polimórfica y flujo UDF asíncrono |
| [docs/design-system.md](docs/design-system.md) | Tokens Larimar de Barahona (WCAG 2.2 verificado), Liquid Glass, gestos y catálogo atómico |
| [docs/roadmap.md](docs/roadmap.md) | Hoja de ruta progresiva en 6 fases mapeada a issues |
| [docs/INTEGRATION.es.md](docs/INTEGRATION.es.md) | Cómo incorporar los módulos de Android en una app anfitriona |

### Módulos

| Módulo | Función |
| :--- | :--- |
| `:guidance-core` | Núcleo Kotlin Multiplatform puro: geometría, máquina de estados, parsers, seguridad de enlaces y textos bilingües |
| `:scanner-android` | Adaptadores CameraX, ML Kit y ZXing para escaneo en vivo, imágenes y documentos |
| `:feedback-android` | Tonos espaciales, háptica y motor TTS opcional |
| `:ui-android` | Pantallas listas para usar y contratos (`ScanContract`, `ScanOutcomeContract`) |
| `:app` | Aplicación Android Ariadna (`io.github.row0902.ariadna`) |
| `ios/SenseScan` | App SwiftUI para iPhone usando `SenseScanCore.xcframework` |

---

## Accesibilidad y privacidad

- **Alto contraste por contrato**: cada par Larimar claro/oscuro cumple WCAG 2.2 (`>= 4.5:1` texto, `>= 3.0:1` controles/foco) verificado por `R08`.
- **Interacción pensada para lectores de pantalla**: encabezados semánticos, `Role.Button` frente a `Role.Link`, sin etiquetas en mayúsculas (`R07`), `customActions` con equivalentes simples WCAG 2.5.1 y texto visible para línea braille.
- **Privada y sin conexión por defecto**: sin analíticas ni seguimiento; los valores escaneados se redactan en `ScanResult.toString()` (`R09`) y nunca se registran; la búsqueda opcional de productos permanece desactivada hasta que la actives.

---

## Contribuir y seguridad

- Lee [CONTRIBUTING.md](CONTRIBUTING.md) y [SECURITY.md](SECURITY.md) antes de abrir issues o PRs.
- Todo issue y PR responde **What**, **Why** y **Where** con evidencia verificable (`R02`) y debe pasar `R01`–`R16` en CI.
- Nunca adjuntes documentos reales, facturas, códigos de pago, contraseñas Wi-Fi, passkeys ni billetes reales.

---

## Licencia y atribución

Distribuida bajo la **Licencia Apache 2.0** ([LICENSE](LICENSE)). Ariadna se construye sobre **SenseScan** (Copyright 2026 Martín Baldassarre); consulta [NOTICE](NOTICE) para la atribución completa y licencias de terceros (ML Kit, AndroidX/CameraX, ZXing, Public Suffix List MPL 2.0, Open Food Facts ODbL).
