# CSC 20 — Python Flask Addition Microservice

This project follows the CSC 20 assignment **Create an Application that Add two numbers with Python and Flask Webservices API-JSON -Microservice**. It is a small local REST-style API that adds two numbers using HTTP GET or POST and returns JSON. The application has no graphical user interface; test the endpoints from a browser or terminal.

## Requirements

- Python 3.10 or newer (recommended)
- Internet access once to install Flask
- A terminal (Konsole, Terminal, or PowerShell)

## 1. Download and prepare

Download the project ZIP and extract it to a folder. Open a terminal in the extracted `CSC20-Flask-Addition-Microservice` folder.

On **Linux/macOS**:

```bash
python3 --version
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

On **Windows PowerShell**:

```powershell
py --version
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
```

If Windows blocks activation, you can avoid changing PowerShell policy and use `.\.venv\Scripts\python.exe -m pip install -r requirements.txt` and `.\.venv\Scripts\python.exe app.py` instead.

If Python or `venv` is unavailable, install Python from https://www.python.org/downloads/ or use your OS package manager. On Windows, enable **Add Python to PATH** when installing (if offered).

## 2. Run the application

```bash
python app.py
```

You should see Flask running on `http://127.0.0.1:5000` (your terminal may also print development-server and debugger warnings). **Keep this terminal running** while you test the API. Press `Ctrl+C` to stop the server. This is intended only for local development.

## 3. Test in a web browser

Open each URL on the **same computer** where Flask runs:

| URL | Expected response |
| --- | --- |
| http://127.0.0.1:5000/ | `Flask Microservice is Running Successfully!` |
| http://127.0.0.1:5000/test | `API Test Successful! Flask is Ready.` |
| http://127.0.0.1:5000/add?num1=10&num2=20 | JSON containing `num1`, `num2`, and `result` |

For the last URL, the JSON response is:

```json
{"num1":10.0,"num2":20.0,"result":30.0}
```

## 4. Test HTTP POST

A browser address bar normally sends GET requests. Open a **second terminal** while the Flask server keeps running.

Linux/macOS/Windows (if `curl` is installed):

```bash
curl -X POST http://127.0.0.1:5000/add -H 'Content-Type: application/json' -d '{"num1":10,"num2":20}'
```

Windows PowerShell also supports:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:5000/add' -ContentType 'application/json' -Body '{"num1":10,"num2":20}'
```

Expected JSON values are `num1: 10.0`, `num2: 20.0`, and `result: 30.0`.

## 5. Run automated tests

With the virtual environment active and Flask installed, run:

```bash
python -m unittest -v
```

The tests check `/`, `/test`, GET and POST addition, negative numbers, and invalid input. They use Flask's built-in test client; no running server is required.

## How it works

1. `app = Flask(__name__)` creates the web application.
2. `@app.route` maps an HTTP method and URL path to a Python function.
3. GET `/add` reads `num1` and `num2` from the query string using `request.args`.
4. POST `/add` reads those values from a JSON request body using `request.get_json()`.
5. `float()` converts the input into numbers; the service adds them together.
6. `jsonify()` sends a JSON response. Missing or invalid values generate HTTP **400** with `{"error":"Please provide valid num1 and num2."}`.

## Files

- `app.py`: Flask server and endpoints (the assignment's main source file)
- `requirements.txt`: Flask dependency
- `test_app.py`: optional automated tests
- `.gitignore`: excludes local environments, cache files, and secrets from Git

## Troubleshooting

- **`ModuleNotFoundError: No module named flask`**: Activate your `.venv` and run `python -m pip install -r requirements.txt`.
- **Port 5000 is in use**: Shut down the other process using port 5000; don't change the required port for this assignment unless your instructor allows it.
- **Connection refused**: Run `python app.py` and keep its terminal open before visiting the URL.
- **400 error from `/add`**: Provide valid numeric `num1` and `num2` parameters or JSON fields.
- **GET works but POST doesn't**: POST requires the `Content-Type: application/json` header and a JSON body.

## Security

The app listens only on `127.0.0.1` (your computer). Flask debug mode is enabled **only for local development**, as in the provided classroom example. Do not expose the debug server to the public internet. No API keys, credentials, virtual environments, or generated logs should be committed.
