<div align="center">

<img src=".github/assets/logo.svg" alt="NEXORA Capture logo" width="112" height="112" />

# NEXORA Capture

**Local-only Android diagnostic for verified-device evidence.**

Reads device build, display and WebView signals with consent, then exports hashed JSON. No IMEI, no serial, no INTERNET permission. Test candidate 1.0.0.

[![Live](https://img.shields.io/badge/Live-GitHub-111111?style=for-the-badge&logo=vercel&logoColor=white)](https://github.com/SudiptoKumar/nexora-capture)
[![Android](https://img.shields.io/badge/Android-111111?style=for-the-badge)](#tech-stack)

**[Open NEXORA Capture](https://github.com/SudiptoKumar/nexora-capture)**

</div>

## Screenshots

<div align="center">

<img src=".github/assets/screenshot-desktop.png" alt="NEXORA Capture desktop screenshot" width="820" />

| Phone |
| :---: |
| <img src=".github/assets/screenshot-phone.png" alt="NEXORA Capture phone screenshot" width="300" /> |

</div>

Package: io.github.sudiptokumar.nexoracapture
Test candidate 1.0.0.

## Privacy and safety

- Test/diagnostic scope only; no production data.
- Secrets live in GitHub Actions secrets, never in the repository.

## Tech stack

| Layer | Technology |
| --- | --- |
| Platform | Android |
| Package | io.github.sudiptokumar.nexoracapture |
| Status | Test candidate 1.0.0 |

## Author

**Sudipto Kumar (Karn)**

[Portfolio](https://sudiptokumar.vercel.app) · [GitHub](https://github.com/SudiptoKumar) · [LinkedIn](https://www.linkedin.com/in/sudipto-kumar) · [Support](https://buymeacoffee.com/sudiptokumar)

## Features

| Feature | What it does |
| --- | --- |
| Reads | Build brand/model/device/product/fingerprint, security patch, density, SKU/CSC, WebView UA |
| Consent | Session nonce and explicit consent checkbox |
| Export | Hashed JSON evidence file |
| Privacy | No IMEI/serial, no INTERNET permission |

## How it works

See the detailed notes below — this repository is a test/diagnostic aid for NEXORA, not a public product.

## Project structure

```text
.github/   Workflows and README assets
README.md  This file
```
