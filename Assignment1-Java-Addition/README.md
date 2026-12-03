# CSC 20 — Assignment 1: Java Voice Addition

**Author:** Brian Bracamontes  
**Course:** CSC 20 — Programming Concepts and Methodology II  
**Project:** Local Java web service with a browser GUI, JSON GET/POST, and optional Google Gemini features.

## 1. What this application does

- Adds two **whole numbers** accurately in local Java code. The language model does **not** perform the arithmetic.
- Shows the sum in **English words**, even without a Gemini key or Internet connection (for example, `1000 + 250` → `one thousand two hundred fifty`). A numeric total is also shown for verification.
- Supports English, Spanish, French, German, Italian, Portuguese, Hindi, and Thai **answer translations** through Google Gemini (requires Internet, an API key, and available model quota).
- Uses a browser microphone to record a short utterance for **speech-to-text**; the local server sends the recording to Gemini, which transcribes a spoken whole number in supported languages and fills the relevant input field. This feature requires a microphone, browser recording support, network access, and quota.
- **Speak answer** requests Gemini-generated audio and attempts browser speech synthesis if Gemini TTS fails. Playback and voice availability are not guaranteed on every browser/OS, and the fallback may be silent if no appropriate system/browser voice is installed.
- Provides a local browser GUI and a JSON HTTP web service with both GET and POST for the addition operation, inspired by the professor's web services exercise.

This is a classroom demonstration on **localhost**, not a public production service. Only the computer hosting the server can reach it using `127.0.0.1` unless you intentionally change server configuration. **No Ollama installation is needed.**

## 2. Prerequisites

**Java 17 or newer JDK** (Java 21 LTS recommended), a modern browser, and on Linux/KDE: Bash, curl, and xdg-open. No Maven/Gradle or external Java dependencies. Java 8 is not sufficient for this app; older Java 8 labs can remain installed and can use their own JDK in Eclipse.

For **Gemini-dependent features**, the user also needs a Google account, a *personal* Gemini API key, Internet access, and an API project with available model quotas. The free tier is **not unlimited** and may not provide every speech model. Billing may apply if an account or project is configured for paid use. See Section 5.

## 3. Launch on Arch Linux / KDE Plasma (without opening a terminal)

1. **Extract** this ZIP completely into a regular folder (do not launch from a ZIP preview). Keep `web/` next to the source code and scripts.
2. Open the extracted folder in Dolphin.
3. Double-click **`Open Java Addition.desktop`**. If KDE asks, choose **Allow Launching** or mark the file executable in *Properties → Permissions* (only after inspecting/trusting the source).
4. The launcher starts a local background web server and opens your browser. If it does not open automatically, manually visit **http://127.0.0.1:3030/**.
5. When done, double-click **`Stop Java Addition.desktop`** to stop this project's background server.

**The provided `.desktop` launcher and Bash scripts target Linux/KDE, not Windows or macOS.** The Java source code and browser GUI are portable, but another OS needs its own launcher and installed runtime (see below). The ZIP is not a fully self-contained executable bundled with a JVM/Python interpreter.

### Terminal fallback / other operating systems

- Linux: in this project directory run `bash launch.sh`; or `bash run.sh` to start a foreground server (you must open the browser yourself).
- Windows PowerShell (with `java` and `javac` on PATH), from the extracted project directory:

  ```powershell
  New-Item -ItemType Directory -Force out | Out-Null
  javac --release 17 --add-modules jdk.httpserver -d out src/AddWordsServer.java
  java --add-modules jdk.httpserver -cp out AddWordsServer
  ```

- macOS Terminal (with JDK 17+), from this project directory:

  ```bash
  mkdir -p out
  javac --release 17 --add-modules jdk.httpserver -d out src/AddWordsServer.java
  java --add-modules jdk.httpserver -cp out AddWordsServer
  ```

Open the browser URL above while the foreground server remains running. Press Ctrl+C to stop. These commands are alternatives to the included Linux desktop launcher.

**Port:** 3030. Both projects can run at the same time because they use different ports. If the page does not load, check `server.log` and whether that port is already in use.

## 4. How to use the GUI

1. Enter two whole numbers as digits (e.g., `1000`, `250`) or *English* number words (e.g., `one thousand`, `two hundred fifty`). Each value must be within **-999,999,999 to 999,999,999**. Decimals are not accepted.
2. Choose the **result language**. English works locally; other languages require a successful Gemini request.
3. Select **GET** (values in URL query parameters) or **POST** (JSON request body), and optionally enter a comment.
4. Click **Add numbers**. The computed sum is shown in words and as a verification number.
5. For spoken input, click **Speak first number** or **Speak second number**, grant microphone access, and say one number. Recording lasts about four seconds. The input field updates if Gemini recognizes the number; click **Add numbers** again to recalculate.
6. Click **Speak answer** to request TTS. If Gemini speech is unavailable (for example, HTTP 429), the app attempts the browser's own voice, if available.

**Example:** `200` + `500` → **seven hundred**. Speech-to-text and text-to-speech are separate: granting microphone access does not install a browser voice or lift Gemini TTS quotas.

## 5. Create your OWN Google Gemini API key (required for AI functions)

1. Visit **https://aistudio.google.com/apikey** and sign in with your own Google account.
2. Create or select an API project, and generate an API key for that project. Google may require account/project setup or display availability or billing notices.
3. Launch the app, find **Google Gemini setup**, paste your key into **Gemini API key**, and click **Save key on this computer**.
4. Verify the header shows **Gemini key configured**. This means a key was stored, **not** that it has working permissions or quota for every model.
5. Test translation first (for example, select Spanish and add 1000 + 250), then microphone transcription and TTS.

**Free-tier and quota warning:** Google Gemini free usage is subject to change and to limits such as requests per minute, requests per day, model availability, and geographic/project eligibility. **TTS can have a different (including zero) free quota from text translation or transcription**. An HTTP **429** error indicates a rate-limit/quota issue; trying the request repeatedly will not reliably fix it. Check your own Google AI Studio *rate limits* and *usage* dashboard and wait for the relevant reset or select an available model. Do not assume an unlimited free account. If you enable paid billing, API usage **may incur charges**; review Google's current pricing and quotas before doing so.

**API key safety:** Your key is stored on **your local computer** in `gemini_api_key.txt` after you save it. The app uses it server-side for Gemini requests, rather than embedding it in the browser's JavaScript. Treat this file like a password. **Never include it in a Canvas ZIP, GitHub commit, screenshot, support message, or shared project folder.** The supplied clean ZIP intentionally omits it; `.gitignore` also excludes it, but `.gitignore` does not protect files added manually to an archive. Every user should generate and configure their own key. The project is intended for a trusted local machine, not for exposing a key-saving endpoint to the Internet.

## 6. What works without Gemini?

| Feature | Gemini key needed? | Internet needed? |
|---|---|---|
| Run the server and browser GUI | No | No |
| Add two integers using GET or POST | No | No |
| Show English result in words | No | No |
| Translate to a non-English language | Yes | Yes |
| Record speech and transcribe a number with Gemini | Yes | Yes |
| Generate Gemini TTS audio | Yes | Yes (also depends on TTS quota) |
| Browser voice fallback | No Gemini key | Depends on the browser/OS voices |

**Important:** “Gemini key configured” and successful text translation do not guarantee that Gemini TTS is available. The app may show an HTTP 429 or “returned no audio” error. Such errors do not affect the local addition calculation.

## 7. JSON HTTP API (for the professor's GET/POST exercise)

Server base URL: `http://127.0.0.1:3030`

**GET:**

```text
/add?firstNumber=1000&secondNumber=250&language=en&comment=CSC20
```

**POST:** `POST /add` with header `Content-Type: application/json`

```json
{
  "firstNumber": 1000,
  "secondNumber": 250,
  "language": "en",
  "comment": "CSC20"
}
```

Both return a JSON object containing the original inputs, the exact numeric `sum`, `resultWords`, selected `language`, optional `comment`, a `provider` label, and any `warning`.

Other local routes used by the GUI: `GET /api/status` (whether a key is present, not the key itself), `POST /api/config` (save the key), `POST /api/transcribe` (Gemini speech-to-text), and `POST /api/speak` (Gemini TTS). This is **not** an authenticated public REST API.

## 8. Troubleshooting

| Problem | What to check |
|---|---|
| Can't launch by double-click | Extract the ZIP; on KDE allow/trust the `.desktop` launcher. Windows/macOS need OS-specific startup steps above. |
| Server won't start | Check prerequisites, port 3030, and `server.log`. |
| Java compiler fails | Use JDK 17+ (`java -version`, `javac -version`); Java 8 cannot compile this project. |
| Key shows configured, translations fail | Check Internet, key validity, selected API project, model availability, usage/rate limits. |
| Speech input fails | Browser microphone permission, supported recorder format (Chromium recommended), Internet and Gemini quota; speech recording lasts ~4 seconds. |
| TTS returns HTTP 429 | Check TTS model quota; successful translation is not proof of TTS entitlement. Browser fallback is best-effort. |
| No voice heard | Browser/tab volume, system output device, speaker/headset, and availability of installed voices for fallback. Microphone permissions affect input, **not** output. |
| Output stays in English for a non-English selection | Translation failed. Read the on-screen warning and check API key/limit. |

For platform-independent speech **without relying on installed OS voices**, a remote audio-generating service must be available; its availability and quota cannot be bundled or guaranteed with this ZIP.

## 9. Source code and maintenance

- `src/AddWordsServer.java`: Java HTTP server, local numeric calculation, JSON GET/POST, Gemini HTTP requests, and audio packaging.
- `web/index.html`: browser form structure; `web/style.css`: visual design; `web/app.js`: browser input handling, microphone recording, API calls and playback.
- `launch.sh`/`run.sh` and `Open Java Addition.desktop`: Linux launchers; `stop.sh` and `Stop Java Addition.desktop`: Linux stop controls.
- Generated `out/`, `compile.log`, `server.log`, and `.server.pid` are temporary local runtime files, not submission files.

### Programming concepts illustrated

- **Encapsulation and functions:** separate arithmetic, conversion, HTTP endpoints, Gemini calls, and GUI behavior.
- **Client-server communication:** the browser issues HTTP requests to a local backend server.
- **JSON:** structured exchange for POST input and returned results.
- **GET vs POST:** URL query parameters versus JSON request bodies.
- **Validation:** reject invalid/non-integer numbers before addition.
- **External services:** Google Gemini handles natural-language features; the program verifies arithmetic locally.
- **Error handling:** unavailable Gemini features are reported instead of falsely implying they succeeded.
