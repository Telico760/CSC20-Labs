#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
PORT=3031
notify_error() { if command -v kdialog >/dev/null; then kdialog --error "$1"; elif command -v zenity >/dev/null; then zenity --error --text="$1"; else printf '%s\n' "$1" >&2; fi; }
if ! command -v python3 >/dev/null 2>&1;then notify_error 'Python 3 is required.';exit 1;fi
if ! curl -fsS "http://127.0.0.1:$PORT/api/status" >/dev/null 2>&1;then
 PORT=$PORT nohup python3 app.py >server.log 2>&1 </dev/null &
 echo $! > .server.pid
 for i in $(seq 1 45); do
  if curl -fsS "http://127.0.0.1:$PORT/api/status" >/dev/null 2>&1;then break;fi
  sleep 0.2
 done
fi
if ! curl -fsS "http://127.0.0.1:$PORT/api/status" >/dev/null 2>&1;then notify_error "Could not start Python server. Read: $(pwd)/server.log";exit 1;fi
xdg-open "http://127.0.0.1:$PORT/" >/dev/null 2>&1 || notify_error "Open http://127.0.0.1:$PORT/ in your browser."
