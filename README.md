# Darija Translator Service

A full-stack Moroccan Darija translation platform built around a **Jakarta EE (JAX-RS)** REST API deployed on **WildFly** and integrated with the **Google Gemini API**, secured with **HTTP Basic Authentication** and **CORS preflight/response filtering**, and consumed across multiple clients (**Expo / React Native**, **Python desktop client**, **PHP client**, and a **Chrome extension**).

---

## Key Features

* **RESTful Translation Endpoint (`POST /darija-translator/api/translate`):** Accepts source text in JSON format and returns the translated Moroccan Darija output.
* **HTTP Basic Authentication (`BasicAuthFilter`):** Protects API requests using `Authorization: Basic ...` credentials (`darijaUser` / `darijaPass123`) and returns `401 Unauthorized` when invalid or missing.
* **CORS & Preflight Handling (`CorsFilter`):** Annotated with `@PreMatching` and implements request/response filtering so `OPTIONS` preflight requests respond cleanly with `200 OK` and required CORS headers.
* **Gemini API Integration (`GeminiTranslationService`):** Builds a Darija translation prompt and calls the Gemini API to generate natural Moroccan Darija translations.
* **Multi-Client Ecosystem:**
  * **React Native / Expo Client (`Clients/react-native`):** Mobile and web interface (`src/app/index.tsx` / `App.js`) with Login, Translation, and Logout flow over Wi-Fi (`192.168.11.209:8080`) or `localhost:8080`.
  * **Python Client (`Clients/python/client.py`):** Desktop GUI client (`tkinter`) that encodes HTTP Basic Auth headers, verifies credentials via a lightweight ping request, and sends translation requests.
  * **PHP Client (`Clients/php/index.php`):** Web client integration for translating text against the backend API.
  * **Chrome Extension (`chrome-extension`):** Browser extension for quick Darija translation.
* **UML Documentation (`UML`):** Includes `Class Diagram.png`, `Deployment Diagram.png`, and `Sequence diagrams.png`.

---

## Project Structure

```text
darija-translator/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── example/
│                   └── darijatranslatorservice/
│                       ├── config/
│                       │   └── RestApplication.java
│                       ├── dto/
│                       │   ├── TranslationRequest.java
│                       │   └── TranslationResponse.java
│                       ├── resource/
│                       │   └── TranslatorResource.java
│                       ├── security/
│                       │   ├── BasicAuthFilter.java
│                       │   └── CorsFilter.java
│                       └── service/
│                           └── GeminiTranslationService.java
├── Clients/
│   ├── php/
│   │   └── index.php
│   ├── python/
│   │   └── client.py
│   └── react-native/
├── chrome-extension/
├── UML/
│   ├── Class Diagram.png
│   ├── Deployment Diagram.png
│   └── Sequence diagrams.png
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## Prerequisites

* **Java (JDK 21)** and **Maven** (or the included Maven Wrapper `./mvnw` / `mvnw.cmd`)
* **WildFly Application Server** (default HTTP port `8080`)
* **Google Gemini API Key** configured server-side
* **Node.js & npm / Expo Go** (for the React Native / Expo client)
* **Python 3** (for `Clients/python/client.py`)
* **PHP** & **Google Chrome** (for the PHP client and Chrome extension)

---

## Backend Setup & Deployment (WildFly)

1. **Configure the Gemini API Key** in your environment variables or WildFly server configuration before starting the server.
2. **Build the WAR artifact** using Maven:
   ```bash
   ./mvnw clean package
   ```
   *(On Windows: `mvnw.cmd clean package` or `mvn clean package`)*
3. **Deploy the generated WAR** to WildFly and start the server bound to `0.0.0.0` so devices on the same local Wi-Fi network can reach it:
   ```bat
   standalone.bat -b 0.0.0.0
   ```
   *(On Linux/macOS: `./standalone.sh -b 0.0.0.0`)*

---

## Client Configuration & Usage

### 1. React Native / Expo Client (`Clients/react-native`)
1. Find your PC's local IPv4 address (on Windows PowerShell/CMD):
   ```powershell
   ipconfig
   ```
   Example local IP used for Wi-Fi testing: `192.168.11.209`.
2. Set the API endpoint in the client code:
   * **Physical device via Expo Go (same Wi-Fi):** `http://192.168.11.209:8080/darija-translator/api/translate`
   * **Web browser on the host machine:** `http://localhost:8080/darija-translator/api/translate`
3. Start Expo:
   ```bash
   npx expo start --clear
   ```
4. Scan the QR code with **Expo Go** or open the web URL shown in the terminal.

### 2. Python Desktop Client (`Clients/python/client.py`)
1. Verify `API_URL`, `DEFAULT_USER` (`darijaUser`), and `DEFAULT_PASS` (`darijaPass123`) in `Clients/python/client.py`.
2. Run the script:
   ```bash
   python Clients/python/client.py
   ```

### 3. PHP Client (`Clients/php/index.php`) & Chrome Extension (`chrome-extension`)
* Serve `Clients/php/index.php` through your PHP environment and point requests to `/darija-translator/api/translate`.
* Load `chrome-extension` in Chrome via **Extensions -> Load unpacked** (with Developer mode enabled).

---

## API Usage Example

* **Endpoint:** `POST http://localhost:8080/darija-translator/api/translate`
* **Headers:**
  * `Content-Type: application/json`
  * `Authorization: Basic <base64(darijaUser:darijaPass123)>`

```bash
curl -X POST "http://localhost:8080/darija-translator/api/translate" \
  -H "Content-Type: application/json" \
  -u "darijaUser:darijaPass123" \
  -d '{"text": "Where is the nearest bus stop?"}'
```

---

## UML Diagrams

The `UML/` folder contains the visual diagrams for the system:
* `UML/Class Diagram.png` — Backend classes (`TranslatorResource`, `BasicAuthFilter`, `CorsFilter`, `GeminiTranslationService`, `TranslationRequest`, `TranslationResponse`).
* `UML/Sequence diagrams.png` — Request flow for authentication and Darija translation.
* `UML/Deployment Diagram.png` — Runtime deployment across client devices, WildFly (`0.0.0.0:8080`), and the Gemini API.

---

## Troubleshooting

* **`405 Method Not Allowed` on `OPTIONS` (Browser / CORS):** Ensure `CorsFilter` uses `@PreMatching` and handles `OPTIONS` preflight requests with `200 OK` and proper `Access-Control-*` headers.
* **`401 Unauthorized`:** Check that `Authorization: Basic ...` is sent with valid credentials (`darijaUser` / `darijaPass123`).
* **Cannot connect from Expo Go on a phone:** Confirm both devices are on the same Wi-Fi network, WildFly is running with `-b 0.0.0.0`, the IPv4 address matches `ipconfig`, and Windows Firewall allows inbound traffic on port `8080`.
* **Translation fails on backend:** Verify that the Gemini API key is configured and reachable over HTTPS from the WildFly host.