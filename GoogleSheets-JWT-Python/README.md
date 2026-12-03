# Google Sheets JWT Reader (Python)

A beginner-friendly, command-line Python application that securely reads cells from a Google Sheet. It demonstrates how to **create a signed JSON Web Token (JWT)** using a Google service account, **exchange the JWT for a Google OAuth 2.0 access token**, and **send an authenticated HTTP request to the Google Sheets API**.

Works with **Windows, macOS, and Linux**, provided Python, an internet connection, Google Cloud credentials, and spreadsheet access are configured. It does **not** require a graphical interface or a running web server. The authentication steps are explicit in `main.py` for learning purposes.

> **Security:** The ZIP does not contain a service-account private key. Every person running the app must create/use their own Google Cloud service account, authorize it to access a Google Sheet, and supply their own credential JSON file. Never share that file, a signed JWT, or an OAuth access token.

## 1. Files in the project

| File | Purpose |
|---|---|
| `main.py` | Reads credentials, signs the JWT, gets an OAuth access token, and reads spreadsheet cells. |
| `requirements.txt` | Lists Python packages to install. |
| `README.md` | This setup and usage guide. |
| `.gitignore` | Prevents common credential files and local Python environments from being accidentally added to Git. |

You will create `service-account.json` locally. It is intentionally **not included** in the downloadable project.

## 2. Prerequisites

1. A computer running Windows, macOS, or Linux.
2. **Python 3.10 or later** and its package manager `pip`. Download Python from <https://www.python.org/downloads/> if needed. On Windows, the installer may offer an **Add Python to PATH** option; enable it if shown. Some platforms use `python3` instead of `python`.
3. An internet connection for Google Cloud, the Google Sheets API, and the initial Python package installation.
4. A Google account authorized to create a Cloud project and a service account. Organization policies may prevent downloading a JSON key.
5. A Google Sheet you can share with the service account.

**Cost note:** Using the Sheets API for a small classroom demonstration typically fits within published no-additional-charge usage limits. Other Google Cloud services may charge fees. You do **not** need to activate a general-purpose paid trial just to follow these steps where the console allows project/API setup without billing. Check current Google Cloud pricing and billing prompts before enabling additional services.

### Verify Python

Open a terminal (instructions in section 5) and run:

```sh
python --version
```

On macOS or some Linux distributions, use `python3 --version` instead. On Windows, `py --version` also often works. Ensure the reported version is 3.10 or newer.

## 3. Create Google Cloud credentials (one-time setup)

1. Go to <https://console.cloud.google.com/> and sign in.
2. Use the **project selector** near the top of the page, then **New Project**. Give it a name such as `CSC20-GoogleSheets-JWT` and create it. Select the newly created project from the same menu.
3. Go to **APIs & Services → Library**, search for **Google Sheets API**, and click **Enable**.
4. Go to **IAM & Admin → Service Accounts → Create service account**.
5. Name it something like `csc20-sheets-reader`, select **Create and continue**, and leave the optional project-wide IAM role and optional user-access sections blank. Finish creation. The sheet itself will grant read-only access later.
6. Select your new service account and open its **Keys** tab. If permitted, choose **Add key → Create new key → JSON**, then download the key. Google may warn you to protect it. If key creation is blocked by an organization policy, do not bypass the policy; ask your administrator about an approved authentication method.
7. Make a *copy* of the downloaded JSON, rename that copy **`service-account.json`**, and place it in the extracted project folder alongside `main.py`.

The JSON contains a **private key**. Never paste it into a chat, publish it on GitHub, attach it to an assignment, or give it to another user. You can set a different file location using the `GOOGLE_APPLICATION_CREDENTIALS` environment variable if desired.

### What is a JWT?

A JSON key file **is not itself a JWT**. `main.py` reads its service-account identity and private key, creates a JWT with the `iss`, `scope`, `aud`, `iat`, and `exp` claims, signs it with **RS256**, and sends the signed assertion to Google's OAuth endpoint. Google returns a **short-lived OAuth access token**, which is what the app uses to request spreadsheet data. It never displays either token.

## 4. Create and share a Google Sheet (one-time setup)

1. Open <https://sheets.google.com/> and create a **Blank spreadsheet**.
2. Name the spreadsheet, e.g. `CSC20 JWT Authentication Demo`.
3. Verify that the bottom sheet/tab is named **`Sheet1`**. You can rename it, but then the range specified later must use that exact tab name.
4. Enter this example starting in cell A1:

   | Student | Course | Assignment | Score |
   |---|---|---|---|
   | Student A | CSC 20 | Lab 1 | 25 |
   | Student B | CSC 20 | Lab 2 | 24 |
   | Student C | CSC 20 | Lab 3 | 25 |

5. In Google Cloud, find the service account's **email address** (also present as `client_email` in the JSON). It ends with `iam.gserviceaccount.com`.
6. In Google Sheets, click **Share**, enter that service-account email, and grant **Viewer** access. Save/share the permission. The service account is a separate identity; it cannot automatically read your personal sheets.
7. Copy the **spreadsheet ID**, which is only the characters between `/d/` and `/edit` in a URL shaped like:

   `https://docs.google.com/spreadsheets/d/SPREADSHEET_ID/edit`

   **Do not use the full URL as the spreadsheet ID.** A spreadsheet ID is not a secret by itself, but access still depends on the sharing permissions.

## 5. Extract, install, and run

Extract this ZIP using your normal file manager. Open the **`GoogleSheets-JWT-Python`** folder. It should contain `main.py`, `requirements.txt`, `README.md`, and `.gitignore` (which may be hidden by the file manager). Your private `service-account.json` should be placed here only on the computer you are configuring.

Use the instructions for **your** operating system below. The environment variables are temporary and must be set again in a new terminal session.

### Windows 10/11 — PowerShell

1. Open the extracted project folder in **File Explorer**.
2. Click the address bar, type `powershell`, and press Enter. This opens PowerShell in that folder.
3. Check Python: `py --version`. If `py` is unavailable, try `python --version`.
4. Create the environment and install libraries:

   ```powershell
   py -m venv .venv
   .\.venv\Scripts\python.exe -m pip install -r requirements.txt
   ```

   This uses the environment's Python directly, so you **do not need to change PowerShell's execution policy** or activate a script. If `py` is unavailable but `python` works, substitute `python -m venv .venv` in the first command.

5. Enter **your own** spreadsheet ID and range:

   ```powershell
   $env:SPREADSHEET_ID='PASTE_YOUR_SPREADSHEET_ID_HERE'
   $env:SHEET_RANGE='Sheet1!A1:D10'
   ```

6. Run the program:

   ```powershell
   .\.venv\Scripts\python.exe main.py
   ```

### macOS — Terminal

1. Extract the ZIP and open **Terminal** (Applications → Utilities → Terminal).
2. Type `cd ` (including the trailing space), drag the extracted `GoogleSheets-JWT-Python` folder into Terminal, and press Enter. This avoids typing the folder path manually.
3. Run:

   ```bash
   python3 --version
   python3 -m venv .venv
   .venv/bin/python -m pip install -r requirements.txt
   export SPREADSHEET_ID='PASTE_YOUR_SPREADSHEET_ID_HERE'
   export SHEET_RANGE='Sheet1!A1:D10'
   .venv/bin/python main.py
   ```

### Linux (including Arch Linux) — Terminal

1. Extract the ZIP and open a terminal in the extracted project folder (in KDE Dolphin, press **F4** to open a terminal panel or use **Open Terminal Here**).
2. Run:

   ```bash
   python3 --version
   python3 -m venv .venv
   .venv/bin/python -m pip install -r requirements.txt
   export SPREADSHEET_ID='PASTE_YOUR_SPREADSHEET_ID_HERE'
   export SHEET_RANGE='Sheet1!A1:D10'
   .venv/bin/python main.py
   ```

   **Arch Linux:** If Python or virtual environments are not available, install the distribution's Python package using your package manager. You do not need to install dependencies globally; keep them inside `.venv`.

**Why the single quotes?** In some shells, the `!` in the range `Sheet1!A1:D10` triggers history expansion when not properly quoted. Using single quotes avoids that error. Make sure both quote marks are present, or the terminal may display a `>` continuation prompt; press **Ctrl+C** to cancel and retype the command.

**Sheet names containing spaces:** Use A1 notation such as `'Class Data'!A1:D10` as the range value. For example on Linux/macOS: `export SHEET_RANGE="'Class Data'!A1:D10"` may be subject to shell history expansion in some configurations; the safer form is `export SHEET_RANGE='\''Class Data'\''!A1:D10'`, or rename the tab to `Sheet1` for the simplest beginner setup.

## 6. Expected output

For the example sheet, a successful execution looks like:

```text
Step 1: Loaded service-account credentials.
Step 2: Created a signed RS256 JWT assertion (not displaying secret token).
Step 3: Exchanged the JWT for a Google OAuth access token.
Step 4: Read 4 row(s) from Sheet1!A1:D10.

Row 1: Student | Course | Assignment | Score
Row 2: Student A | CSC 20 | Lab 1 | 25
Row 3: Student B | CSC 20 | Lab 2 | 24
Row 4: Student C | CSC 20 | Lab 3 | 25
```

Your rows will differ according to your Sheet. A result saying **No values found** means authentication may have succeeded but the specified range is empty.

## 7. Troubleshooting

| Symptom | What to check |
|---|---|
| `python` or `py` not found | Install Python 3.10+, reopen the terminal, and check the executable name (`python`, `python3`, or `py`). |
| `No module named jwt` or `requests` | Run the `-m pip install -r requirements.txt` command using the same `.venv` Python used to run the app. |
| `service-account.json` not found | Place the JSON key beside `main.py`, or set `GOOGLE_APPLICATION_CREDENTIALS` to its path. Check filename spelling. |
| `SPREADSHEET_ID` missing | Set the environment variable to **only** the ID between `/d/` and `/edit`, not the full URL. |
| `bash: !A1: event not found` | Use single quotes around the entire sheet range. |
| Terminal shows `>` and will not execute | A quotation mark is unclosed; press Ctrl+C and enter the complete command again. |
| HTTP `403` | Enable the Sheets API, give your service account **Viewer** access to the Sheet, and check project/permissions. |
| HTTP `404` | Check the spreadsheet ID and sharing permission; also confirm the exact sheet tab name and range. |
| `Unable to parse range` | Check the tab name (`Sheet1` vs your actual tab), spelling, and A1 range format. |
| OAuth `invalid_grant` | Check service account/key validity and your computer's clock. |
| HTTP `429` | Wait and check Google Sheets API usage quotas. |

For errors, the program prints a message to help identify the failing step. Avoid sharing credential files, tokens, or raw log output that might contain secrets.

## 8. Security and sharing

- Share only the project **source files** (`main.py`, `README.md`, `requirements.txt`, and `.gitignore`).
- **Never** include `service-account.json`, other service-account key JSON files, `.venv/`, tokens, or local environment configuration in a public ZIP or Git repository.
- The supplied `.gitignore` is a safety measure, **not** a substitute for checking what you upload.
- A service-account private key can be used to act as that account; protect it and revoke/delete the key in Google Cloud if it is exposed.
- This demo uses the read-only scope `https://www.googleapis.com/auth/spreadsheets.readonly`; it does not edit spreadsheet data.
- Production applications should prefer approved keyless workload identities over manually downloaded long-lived JSON keys where possible.

## 9. Further reading

- Google service-account JWT and OAuth flow: <https://developers.google.com/identity/protocols/oauth2/service-account>
- Google Sheets API reading cell values: <https://developers.google.com/workspace/sheets/api/guides/values>
- Python downloads and installation: <https://www.python.org/downloads/>

**Summary:** Set up your own Google Cloud service account and sheet sharing, create `service-account.json` privately on your machine, install the dependencies, set `SPREADSHEET_ID` and `SHEET_RANGE`, and run `main.py`. The application does not need to be modified for a different operating system.
