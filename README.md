English | [Español](README.es.md)

# Ariadna

Ariadna is an accessible sensory-guidance assistant for blind, low-vision, and braille users. Named after the thread of Ariadne and styled with the Larimar stone palette of Barahona, Dominican Republic, it guides your phone camera with sound, vibration, and voice so you can read codes, documents, and packaging on your own.

[Documentation](docs/README.md) | [Roadmap](docs/roadmap.md) | [Contributing](CONTRIBUTING.md)

> Derived from SenseScan (Apache License 2.0) by Martín Baldassarre; see [NOTICE](NOTICE) and [LICENSE](LICENSE).

## What it does today

Ariadna turns camera aiming and code reading into clear audio, haptic, and visible cues that work with or without sight.

| Capability | Behavior |
| --- | --- |
| Live sensory guidance | Stereo panning, pitch, and haptic pulses guide your camera toward barcodes and QR codes. |
| Images, files, and clipboard | Reads codes from gallery images, shared files (PDF, Word, Excel, PowerPoint, LibreOffice), or the clipboard. |
| Readable announcements | Speaks links with registrable domain and phishing checks, Wi-Fi, contacts, events, payments (SEPA, Swiss, Pix, UPI, pagoPA, crypto), ARCA and AEAT invoices, IDs, 2FA setup, passkey QRs, and GS1 DataMatrix or DataBar codes. |
| Package text and personal labels | Reads packaging text and expiry dates on your device and stores local personal labels for products and medicines. |
| Confirm before acting | Waits for an explicit tap and the system confirmation dialog before opening links, dialing, connecting, or starting payments. |

## Safety and privacy by default

Ariadna runs locally with no accounts, no ads, and no tracking. Optional product lookup stays turned off until you enable it in settings, and scanned values stay out of diagnostic logs. Every spoken hint also appears as visible text so braille displays can read it.

## Planned work

Upcoming milestones live in [docs/roadmap.md](docs/roadmap.md) and the [issue tracker](https://github.com/Row0902/SenseScan/issues):

- Larimar design system with adaptive high-contrast light and dark themes and live translucent camera controls.
- Native screen-reader speech routing for TalkBack, Jieshuo, and VoiceOver alongside optional internal voice or sound and haptics only.
- On-device banknote recognition prioritizing DOP, USD, and EUR.
- Modern iOS translucent interface with solid high-contrast fallback.

## License and attribution

Ariadna is licensed under the Apache License 2.0 ([LICENSE](LICENSE)) and builds upon SenseScan (Copyright 2026 Martín Baldassarre). See [NOTICE](NOTICE) for full attribution and third-party notices.
