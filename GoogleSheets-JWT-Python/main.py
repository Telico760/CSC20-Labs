"""CSC 20 — Authenticate to Google Sheets with a signed service-account JWT.

The JWT is NOT sent directly to Sheets. Google first exchanges it for an OAuth
access token; that token authorizes a read-only Sheets API request.
"""

import json
import os
import sys
import time
from pathlib import Path
from urllib.parse import quote

import jwt  # PyJWT: signs JSON Web Tokens using RS256
import requests  # Sends HTTPS requests to Google

SCOPE = "https://www.googleapis.com/auth/spreadsheets.readonly"
TOKEN_URL = "https://oauth2.googleapis.com/token"


def load_service_account(path: Path) -> dict:
    """Load the locally stored private service-account credentials."""
    with path.open("r", encoding="utf-8") as file:
        credentials = json.load(file)
    required = ("client_email", "private_key", "private_key_id")
    missing = [field for field in required if not credentials.get(field)]
    if missing:
        raise ValueError(f"Service account JSON is missing: {', '.join(missing)}")
    return credentials


def create_signed_jwt(credentials: dict) -> str:
    """Sign a one-hour JWT assertion with the service account's private key."""
    now = int(time.time())
    claims = {
        "iss": credentials["client_email"],  # Service-account identity
        "scope": SCOPE,                      # Read-only Sheets access
        "aud": TOKEN_URL,                    # Intended recipient: Google OAuth
        "iat": now,                          # Issued at: current Unix timestamp
        "exp": now + 3600,                   # Expiration: one hour later
    }
    return jwt.encode(
        claims,
        credentials["private_key"],
        algorithm="RS256",  # RSA digital signature with SHA-256
        headers={"kid": credentials["private_key_id"]},
    )


def exchange_jwt_for_access_token(signed_jwt: str) -> str:
    """Exchange the signed assertion for a short-lived Google OAuth token."""
    response = requests.post(
        TOKEN_URL,
        data={
            "grant_type": "urn:ietf:params:oauth:grant-type:jwt-bearer",
            "assertion": signed_jwt,
        },
        timeout=20,
    )
    response.raise_for_status()
    body = response.json()
    if "access_token" not in body:
        raise ValueError("Google did not return an OAuth access token.")
    return body["access_token"]


def read_sheet(access_token: str, spreadsheet_id: str, cell_range: str) -> list:
    """Read a range of values with Google's Sheets API."""
    encoded_range = quote(cell_range, safe="")
    url = (
        "https://sheets.googleapis.com/v4/spreadsheets/"
        f"{quote(spreadsheet_id, safe='')}/values/{encoded_range}"
    )
    response = requests.get(
        url,
        headers={"Authorization": f"Bearer {access_token}"},
        timeout=20,
    )
    response.raise_for_status()
    return response.json().get("values", [])


def main() -> None:
    """Run the complete JWT → OAuth → Sheets workflow."""
    credentials_path = Path(
        os.environ.get("GOOGLE_APPLICATION_CREDENTIALS", "service-account.json")
    )
    spreadsheet_id = os.environ.get("SPREADSHEET_ID", "").strip()
    cell_range = os.environ.get("SHEET_RANGE", "Sheet1!A1:D10").strip()

    if not spreadsheet_id:
        raise ValueError("Set SPREADSHEET_ID to the ID from your Google Sheet URL.")

    credentials = load_service_account(credentials_path)
    print("Step 1: Loaded service-account credentials.")
    assertion = create_signed_jwt(credentials)
    print("Step 2: Created a signed RS256 JWT assertion (not displaying secret token).")
    access_token = exchange_jwt_for_access_token(assertion)
    print("Step 3: Exchanged the JWT for a Google OAuth access token.")
    rows = read_sheet(access_token, spreadsheet_id, cell_range)
    print(f"Step 4: Read {len(rows)} row(s) from {cell_range}.\n")
    if not rows:
        print("No values found in the requested range.")
        return
    for index, row in enumerate(rows, start=1):
        print(f"Row {index}: " + " | ".join(str(value) for value in row))


if __name__ == "__main__":
    try:
        main()
    except FileNotFoundError:
        print("ERROR: service-account.json not found. See README.md.", file=sys.stderr)
        sys.exit(1)
    except requests.exceptions.HTTPError as error:
        code = error.response.status_code if error.response is not None else "unknown"
        print(f"Google API returned HTTP {code}. Check the API, sharing, and credentials.", file=sys.stderr)
        sys.exit(1)
    except (ValueError, json.JSONDecodeError, requests.exceptions.RequestException, jwt.PyJWTError) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        sys.exit(1)
