#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
PORT=3030
notify_error() { if command -v kdialog >/dev/null; then kdialog --error "$1"; elif command -v zenity >/dev/null; then zenity --error --text="$1"; else printf '%s\n' "$1" >&2; fi; }
# Choose Java 21 first, then fall back to installed java/javac 17+.
JDK=''
for d in /usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-25-openjdk /usr/lib/jvm/java-17-openjdk; do
 if [[ -x "$d/bin/javac" && -x "$d/bin/java" ]]; then JDK="$d/bin";break;fi
done
if [[ -z "$JDK" ]]; then JDK="$(dirname "$(command -v javac || echo /nonexistent/javac)")";fi
if ! "$JDK/javac" -version 2>&1 | grep -Eq 'javac (17|18|19|2[0-9])'; then
 notify_error 'Install Java 17 or 21 JDK (on Arch: sudo pacman -S jdk21-openjdk). Your older labs can still use Java 8.'; exit 1
fi
mkdir -p out
if ! "$JDK/javac" --release 17 --add-modules jdk.httpserver -d out src/AddWordsServer.java >compile.log 2>&1; then
 notify_error "Java compilation failed. Read: $(pwd)/compile.log";exit 1
fi
if ! curl -fsS "http://127.0.0.1:$PORT/api/status" >/dev/null 2>&1; then
 PORT=$PORT nohup "$JDK/java" --add-modules jdk.httpserver -cp out AddWordsServer >server.log 2>&1 </dev/null &
 echo $! > .server.pid
 for i in $(seq 1 45); do
  if curl -fsS "http://127.0.0.1:$PORT/api/status" >/dev/null 2>&1;then break;fi
  sleep 0.2
 done
fi
if ! curl -fsS "http://127.0.0.1:$PORT/api/status" >/dev/null 2>&1;then
 notify_error "Could not start Java server. Read: $(pwd)/server.log";exit 1
fi
xdg-open "http://127.0.0.1:$PORT/" >/dev/null 2>&1 || notify_error "Open http://127.0.0.1:$PORT/ in your browser."
