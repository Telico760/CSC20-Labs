"""CSC 20 Assignment 2: Python addition HTTP server and browser GUI using Gemini."""
import json
import base64
import binascii
import threading
import wave
import io
import os
import re
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit
# Resolve static assets relative to the application, not the directory from which it is started.
WEB = Path(__file__).resolve().parent / 'web'
MODEL = os.environ.get('GEMINI_MODEL', 'gemini-3.5-flash-lite')
KEY_FILE = Path(__file__).resolve().parent / 'gemini_api_key.txt'
GEMINI_URL = 'https://generativelanguage.googleapis.com/v1beta/models/'
KEY_LOCK = threading.Lock()
LANGUAGES = {'en': 'English', 'es': 'Spanish', 'fr': 'French', 'de': 'German',
             'it': 'Italian', 'pt': 'Portuguese', 'hi': 'Hindi', 'th': 'Thai'}
ONES = ('zero one two three four five six seven eight nine ten eleven twelve '
        'thirteen fourteen fifteen sixteen seventeen eighteen nineteen').split()
TENS = ('zero ten twenty thirty forty fifty sixty seventy eighty ninety').split()


def under_thousand(n: int) -> str:
    """Convert integers in 0..999 into English words."""
    parts = []
    if n >= 100:
        parts.append(ONES[n // 100] + ' hundred')
        n %= 100
    if n >= 20:
        word = TENS[n // 10]
        if n % 10:
            word += '-' + ONES[n % 10]
        parts.append(word)
    elif n:
        parts.append(ONES[n])
    return ' '.join(parts)


def number_words(n: int) -> str:
    """Convert any integer in the application's supported sum range into words."""
    if n == 0:
        return 'zero'
    if n < 0:
        return 'minus ' + number_words(-n)
    result = []
    for factor, label in ((1_000_000_000, 'billion'), (1_000_000, 'million'),
                          (1000, 'thousand'), (1, '')):
        group, n = divmod(n, factor)
        if group:
            result.append(under_thousand(group) + (' ' + label if label else ''))
    return ' '.join(result)


def parse_int(value):
    """Validate JSON or URL input without silently rounding decimal numbers."""
    if isinstance(value, bool) or value is None:
        raise ValueError('Both inputs must be whole numbers.')
    text = str(value).strip()
    if not re.fullmatch(r'[+-]?\d{1,10}', text):
        raise ValueError('Enter whole numbers using digits or English number words.')
    result = int(text)
    if not -999_999_999 <= result <= 999_999_999:
        raise ValueError('Each number must be between -999999999 and 999999999.')
    return result


def api_key() -> str:
    """Read the user's local key; do not send it to the browser."""
    return os.environ.get('GEMINI_API_KEY', '').strip() or (KEY_FILE.read_text().strip() if KEY_FILE.exists() else '')


def gemini_request(url: str, payload: dict, timeout: int = 35) -> dict:
    """Send JSON to Gemini over HTTPS; key never appears in a URL."""
    key = api_key()
    if not key:
        raise ValueError('Enter your own Gemini API key under Google Gemini setup first.')
    req = Request(url, data=json.dumps(payload, ensure_ascii=False).encode('utf-8'),
                  headers={'Content-Type': 'application/json', 'x-goog-api-key': key}, method='POST')
    try:
        with urlopen(req, timeout=timeout) as response:
            return json.load(response)
    except HTTPError as err:
        # Don't echo secrets or full remote responses to the browser.
        raise ValueError(f'Gemini API returned HTTP {err.code}. Check model access, quota, or API key.') from err
    except (OSError, URLError) as err:
        raise ValueError('Unable to connect to Gemini. Check internet access.') from err


def generate_text(prompt: str) -> str:
    payload = {'contents': [{'parts': [{'text': prompt}]}],
               'generationConfig': {'temperature': 0, 'maxOutputTokens': 300}}
    result = gemini_request(GEMINI_URL + MODEL + ':generateContent', payload)
    candidates = result.get('candidates', [])
    if not candidates:
        raise ValueError('Gemini returned no text. Check safety settings or quota.')
    parts = candidates[0].get('content', {}).get('parts', [])
    return ''.join(p.get('text', '') for p in parts).strip().strip('"\'` ')


def verbalize(correct_english: str, language: str):
    """The sum is locally verified. Gemini only translates the already-correct words."""
    if language == 'en':
        return correct_english, 'local', ''
    if not api_key():
        return correct_english, 'local', 'Gemini key not configured. Translation was NOT completed; English is shown.'
    try:
        prompt = (f'Translate the English cardinal number words below into {LANGUAGES[language]}. '
                  'Return ONLY the number written as words in the requested language, no digits, '
                  'no explanations, and no punctuation except hyphens. English input: ' + correct_english)
        answer = generate_text(prompt)
        if not answer or len(answer) > 300 or re.search(r'\d', answer) or '\n' in answer:
            raise ValueError('Gemini did not return a suitable words-only translation.')
        return answer, 'gemini', ''
    except ValueError as err:
        return correct_english, 'local', f'Translation unavailable: {err} English is shown.'


def transcribe_audio(payload):
    """Gemini STT: browser records microphone audio and sends it to this local endpoint."""
    mime = str(payload.get('mimeType', '')).split(';')[0]
    if mime not in ('audio/webm', 'audio/ogg', 'audio/wav'):
        raise ValueError('Unsupported audio format. Use Chromium on localhost.')
    raw = payload.get('audio', '')
    if not isinstance(raw, str) or len(raw) > 2_800_000:
        raise ValueError('Audio exceeds the 2 MB limit.')
    try:
        decoded = base64.b64decode(raw, validate=True)
    except (ValueError, binascii.Error):
        raise ValueError('Audio data was invalid.')
    if not decoded or len(decoded) > 2_000_000:
        raise ValueError('Audio must contain at most 2 MB.')
    prompt = ('Listen to this recording of ONE spoken whole number in any language. '
              'Return exactly two lines: line 1 a transcription of the spoken number in words; '
              'line 2 the integer using decimal digits ONLY, within -999999999 to 999999999. '
              'No headings, no code blocks, no equations. If speech is unclear, return UNKNOWN on line 2.')
    body = {'contents': [{'parts': [{'text': prompt},
                 {'inlineData': {'mimeType': mime, 'data': raw}}]}],
            'generationConfig': {'temperature': 0, 'maxOutputTokens': 150}}
    result = gemini_request(GEMINI_URL + MODEL + ':generateContent', body)
    parts = result.get('candidates', [{}])[0].get('content', {}).get('parts', [])
    output = ''.join(x.get('text', '') for x in parts).strip().splitlines()
    if len(output) != 2 or not re.fullmatch(r'-?\d{1,9}', output[1].strip()):
        raise ValueError('Gemini did not recognize one valid whole number. Try speaking clearly.')
    return {'transcript': output[0].strip()[:200], 'number': parse_int(output[1].strip())}


def speak_text(payload):
    """Request Gemini's 2.5 Flash preview TTS and package its PCM as playable WAV."""
    text = str(payload.get('text', '')).strip()
    if not text or len(text) > 320:
        raise ValueError('No valid answer to speak.')
    body = {
        'contents': [{'parts': [{'text': 'Read this answer aloud clearly: ' + text}]}],
        'generationConfig': {'responseModalities': ['AUDIO'],
              'speechConfig': {'voiceConfig': {'prebuiltVoiceConfig': {'voiceName': 'Kore'}}}}
    }
    result = gemini_request(GEMINI_URL + 'gemini-2.5-flash-preview-tts:generateContent', body, timeout=50)
    parts = result.get('candidates', [{}])[0].get('content', {}).get('parts', [])
    audio = next((x.get('inlineData', {}) for x in parts if x.get('inlineData', {}).get('data')), None)
    if not audio:
        raise ValueError('Gemini TTS returned no audio. Check key access and quota.')
    pcm = base64.b64decode(audio['data'], validate=True)
    if not pcm or len(pcm) > 5_000_000:
        raise ValueError('Gemini TTS returned invalid audio.')
    if pcm.startswith(b'RIFF'):
        return {'audio': base64.b64encode(pcm).decode('ascii')}
    # Gemini 2.5 Flash TTS returns 24 kHz, mono, signed 16-bit little-endian PCM.
    dest = io.BytesIO()
    with wave.open(dest, 'wb') as writer:
        writer.setnchannels(1)
        writer.setsampwidth(2)
        writer.setframerate(24000)
        writer.writeframes(pcm)
    return {'audio': base64.b64encode(dest.getvalue()).decode('ascii')}


def addition_response(payload):
    """Accept a flat query/JSON map and return the result and HTTP status."""
    try:
        first = parse_int(payload.get('firstNumber'))
        second = parse_int(payload.get('secondNumber'))
        language = payload.get('language', 'en')
        if language not in LANGUAGES:
            raise ValueError('Unsupported language selection.')
        comment = str(payload.get('comment', ''))[:120]
    except ValueError as exc:
        return {'error': str(exc)}, 400

    total = first + second  # Exact arithmetic stays in ordinary Python code.
    english = number_words(total)
    words, provider, warning = verbalize(english, language)
    return {'firstNumber': first, 'secondNumber': second,
            'sum': total, 'resultWords': words, 'language': language,
            'comment': comment, 'provider': provider, 'warning': warning}, 200


# The HTTP handler maps browser paths to static assets and JSON routes.
# All requests remain bound to 127.0.0.1 (see main at the bottom).
class Handler(BaseHTTPRequestHandler):
    """Dependency-free equivalent of the professor's Flask GET/POST endpoints."""

    def json_result(self, obj, status=200):
        """Serialize a Python dictionary into an HTTP JSON response."""

        data = json.dumps(obj, ensure_ascii=False).encode('utf-8')
        self.send_response(status)
        self.send_header('Content-Type', 'application/json; charset=utf-8')
        self.send_header('Content-Length', str(len(data)))
        self.send_header('Cache-Control', 'no-store')
        self.end_headers()
        self.wfile.write(data)

    def serve_asset(self, asset, mime):
        """Return only a known static GUI file from the local web/ folder."""

        # Fixed allowed filenames ensure users cannot access other disk files.
        data = (WEB / asset).read_bytes()
        self.send_response(200)
        self.send_header('Content-Type', mime)
        self.send_header('Content-Length', str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def do_GET(self):
        """Serve the GUI, status endpoint, and query-string addition."""

        url = urlsplit(self.path)
        if url.path in ('/', '/index.html'):
            return self.serve_asset('index.html', 'text/html; charset=utf-8')
        if url.path == '/app.js':
            return self.serve_asset('app.js', 'application/javascript; charset=utf-8')
        if url.path == '/style.css':
            return self.serve_asset('style.css', 'text/css; charset=utf-8')
        if url.path == '/api/status':
            return self.json_result({'geminiConfigured': bool(api_key()), 'model': MODEL})
        if url.path == '/add':
            payload = {k: v[0] for k, v in parse_qs(url.query, keep_blank_values=True).items()}
            result, status = addition_response(payload)
            return self.json_result(result, status)
        return self.json_result({'error': 'Not found'}, 404)

    def do_POST(self):
        """Validate and dispatch JSON addition, key saving, speech-to-text, and TTS."""

        if urlsplit(self.path).path not in ('/add', '/api/config', '/api/transcribe', '/api/speak'):
            return self.json_result({'error': 'Not found'}, 404)
        if not self.headers.get('Content-Type', '').lower().startswith('application/json'):
            return self.json_result({'error': 'POST requires application/json'}, 415)
        try:
            length = int(self.headers.get('Content-Length', '0'))
        except ValueError:
            return self.json_result({'error': 'Invalid Content-Length'}, 400)
        max_size = 2_900_000 if self.path == '/api/transcribe' else 4096
        if length <= 0 or length > max_size:
            return self.json_result({'error': 'Invalid request size'}, 413)
        try:
            payload = json.loads(self.rfile.read(length))
        except (UnicodeDecodeError, json.JSONDecodeError):
            return self.json_result({'error': 'Send valid JSON'}, 400)
        if not isinstance(payload, dict):
            return self.json_result({'error': 'Send a JSON object'}, 400)
        route = urlsplit(self.path).path
        try:
            if route == '/api/config':
                key = payload.get('apiKey', '')
                if not isinstance(key, str) or not (10 <= len(key.strip()) <= 512):
                    raise ValueError('Please provide a valid API key.')
                with KEY_LOCK:
                    fd = os.open(KEY_FILE, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
                    with os.fdopen(fd, 'w') as f:
                        f.write(key.strip())
                    os.chmod(KEY_FILE, 0o600)
                return self.json_result({'saved': True})
            if route == '/api/transcribe':
                return self.json_result(transcribe_audio(payload))
            if route == '/api/speak':
                return self.json_result(speak_text(payload))
            result, status = addition_response(payload)
            return self.json_result(result, status)
        except ValueError as err:
            return self.json_result({'error': str(err)}, 400)


if __name__ == '__main__':
    port = int(os.environ.get('PORT', '3001'))
    with ThreadingHTTPServer(('127.0.0.1', port), Handler) as server:
        print(f'Python addition app: http://127.0.0.1:{port}', flush=True)
        print('Press Ctrl+C to stop. Gemini model: ' + MODEL, flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass
