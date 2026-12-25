[English](README.md) | Español

# Ariadna

Ariadna es un asistente accesible de guía sensorial para personas ciegas, con baja visión o usuarias de línea braille. Inspirada en el hilo de Ariadna y en la piedra Larimar de Barahona, República Dominicana, guía la cámara de tu teléfono con sonido, vibración y voz para que leas códigos, documentos y envases con autonomía.

[Documentación](docs/README.es.md) | [Hoja de ruta](docs/roadmap.md) | [Contribuir](CONTRIBUTING.md)

> Derivada de SenseScan (Licencia Apache 2.0) de Martín Baldassarre; consulta [NOTICE](NOTICE) y [LICENSE](LICENSE).

## Qué hace hoy

Ariadna convierte el enfoque de la cámara y la lectura de códigos en señales claras de audio, vibración y texto visible que funcionan con o sin vista.

| Capacidad | Comportamiento |
| --- | --- |
| Guía sensorial en vivo | Paneo estéreo, tono y pulsos hápticos orientan tu cámara hacia códigos de barras y QR. |
| Imágenes, archivos y portapapeles | Lee códigos desde la galería, archivos compartidos (PDF, Word, Excel, PowerPoint, LibreOffice) o el portapapeles. |
| Anuncios claros | Lee enlaces con dominio registrable y alertas de phishing, Wi-Fi, contactos, eventos, pagos (SEPA, suizo, Pix, UPI, pagoPA, cripto), facturas ARCA y AEAT, documentos, 2FA, QR de passkeys y códigos GS1 DataMatrix o DataBar. |
| Texto de envases y etiquetas personales | Lee texto y fechas de vencimiento en el dispositivo y guarda etiquetas personales locales para productos y medicamentos. |
| Confirmar antes de actuar | Espera un toque explícito y la confirmación del sistema antes de abrir enlaces, llamar, conectar o iniciar pagos. |

## Seguridad y privacidad por defecto

Ariadna funciona de forma local, sin cuentas, sin anuncios y sin seguimiento. La búsqueda opcional de productos permanece apagada hasta que la actives en ajustes y los valores escaneados no se guardan en registros de diagnóstico. Cada indicación hablada aparece también como texto visible para líneas braille.

## En camino

Los próximos hitos están en [docs/roadmap.md](docs/roadmap.md) y en los [issues de GitHub](https://github.com/Row0902/SenseScan/issues):

- Sistema de diseño Larimar con temas claro y oscuro de alto contraste y controles translúcidos sobre la cámara en vivo.
- Ruta nativa de voz para TalkBack, Jieshuo y VoiceOver junto con voz interna opcional o solo sonido y vibración.
- Reconocimiento local de billetes priorizando DOP, USD y EUR.
- Interfaz translúcida moderna en iOS con respaldo sólido de alto contraste.

## Licencia y atribución

Ariadna se distribuye bajo la Licencia Apache 2.0 ([LICENSE](LICENSE)) y parte de SenseScan (Copyright 2026 Martín Baldassarre). Consulta [NOTICE](NOTICE) para ver la atribución completa y los avisos de terceros.
