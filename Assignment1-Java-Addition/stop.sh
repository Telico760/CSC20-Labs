#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 1
if [[ -f .server.pid ]]; then
 pid=$(cat .server.pid)
 if [[ "$pid" =~ ^[0-9]+$ ]] && kill -0 "$pid" 2>/dev/null; then kill "$pid" 2>/dev/null || true; fi
 rm -f .server.pid
fi
