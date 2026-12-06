# Darija Translator Service (Jakarta EE / JAX-RS + Gemini + Expo / React Native)

A full-stack application consisting of a RESTful web service built with **Java / Jakarta EE (JAX-RS)** deployed on **WildFly**, connected to the **Gemini API** for translation into **Moroccan Darija**, secured with **Basic Authentication** and **CORS**, and consumed by an **Expo (React Native / Expo Router)** mobile/web application.

---

## Project Architecture

* **Backend (Jakarta EE / JAX-RS on WildFly):**
  * Main endpoint: `POST /darija-translator/api/translate`
  * Authentication: `BasicAuthFilter` (`Authorization: Basic ...`)
  * CORS & Preflight handling: `CorsFilter` (`@PreMatching` + `ContainerRequestFilter` + `ContainerResponseFilter` responding `200 OK` to `OPTIONS` requests to avoid `405` / `CORS` errors)
  * AI integration: calls the Gemini API to generate the Moroccan Darija translation.
* **Mobile / Web Client (Expo / React Native / Expo Router):**
  * Main screen in `src/app/index.tsx` with the **Login (`Connexion`) -> Translator (`Darija Translator`) -> Logout (`Déconnexion`)** flow.

---

## Prerequisites

* **JDK** (Java 21) & **Maven**
* **WildFly** (default HTTP port `8080`)
* **Gemini API key** configured on the server side
* **Node.js & npm / Expo Go** (for testing on a physical phone or browser)

---

## Backend Configuration & Startup (WildFly)

1. **Configure the Gemini API key** in the environment or WildFly server configuration before starting.
2. **Build the WAR project** with Maven:
   ```bash
   mvn clean package
   ```
3. **Deploy the WAR** to WildFly and start the server bound to all network interfaces (`0.0.0.0`) so a phone on the same Wi-Fi network can reach it:
   ```bat
   standalone.bat -b 0.0.0.0
   ```
   *(On Linux/macOS: `./standalone.sh -b 0.0.0.0`)*

---

## Expo Client Configuration & Startup (Expo Go / Web)

1. **Check the PC local IPv4 address** (on Windows):
   ```powershell
   ipconfig
   ```
   Example used: `192.168.11.209`.
2. **Check `API_URL` in `src/app/index.tsx`:**
   * On **Expo Go (physical phone)**: `http://192.168.11.209:8080/darija-translator/api/translate`
   * On **Web**: `http://localhost:8080/darija-translator/api/translate`
   *(Adjust the port only if WildFly is configured on a different HTTP port.)*
3. **Start the Expo server:**
   ```bash
   npx expo start --clear
   ```
4. **Open the application:**
   * Scan the QR code with **Expo Go** on your phone (same Wi-Fi network as the PC), or open the Web URL shown in the terminal.

---

## End-to-End Test Flow

1. **Login:** enter credentials (`darijaUser` / `darijaPass123`) and click **Se connecter**.
   * Valid credentials: navigates to the **Darija Translator** screen.
   * Invalid credentials: returns `401 Unauthorized` and displays an error message.
2. **Translation:** enter source text (e.g., `"Where is the nearest bus stop?"`) and click **Traduire en Darija** to display `translatedText`.
3. **Logout:** click **Déconnexion** to return to the login screen and reset state.

---

## Quick Troubleshooting

* **`405 Method Not Allowed` error on `OPTIONS` (Web):** verify that `CorsFilter` is annotated with `@PreMatching` and implements `ContainerRequestFilter` to return `200 OK` on preflight `OPTIONS` requests.
* **Unable to reach the server from Expo Go:** verify that the phone and PC are on the same Wi-Fi network, WildFly is started with `-b 0.0.0.0`, and the firewall allows WildFly's HTTP port (`8080`).