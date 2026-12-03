/*
 * Brian Bracamontes | CSC 20 | Assignment 1: Add Two Numbers (Java)
 * Self-hosted web GUI, JSON GET/POST, Google Gemini translation and speech.
 * Java 17+; no external libraries. Gemini provides transcription/TTS; browser supplies recording/playback and an optional speechSynthesis fallback.
 */
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Base64;
import java.util.Set;
import java.nio.file.attribute.PosixFilePermission;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddWordsServer {
    private static final String MODEL = System.getenv().getOrDefault("GEMINI_MODEL", "gemini-3.5-flash-lite");
    private static final String GEMINI = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final Path KEY_FILE = Path.of("gemini_api_key.txt");
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2)).build();
    private static final String[] ONES = {
            "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
            "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen",
            "eighteen", "nineteen"};
    private static final String[] TENS = {
            "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"};
    private static final Map<String, String> LANGUAGES = Map.of(
            "en", "English", "es", "Spanish", "fr", "French", "de", "German",
            "it", "Italian", "pt", "Portuguese", "hi", "Hindi", "th", "Thai");

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "3000"));
        // Localhost is deliberate: it protects the un-authenticated classroom demo.
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", AddWordsServer::handle);
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Java addition app: http://127.0.0.1:" + port);
        System.out.println("Press Ctrl+C to stop. Gemini model: " + MODEL);
    }

    // Dispatch incoming HTTP requests by route; static GUI files and JSON endpoints share this server.
    private static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            switch (path) {
                case "/", "/index.html" -> serveFile(exchange, "index.html", "text/html; charset=utf-8");
                case "/style.css" -> serveFile(exchange, "style.css", "text/css; charset=utf-8");
                case "/app.js" -> serveFile(exchange, "app.js", "application/javascript; charset=utf-8");
                case "/api/status" -> sendJson(exchange, 200,
                        "{\"geminiConfigured\":" + (!apiKey().isBlank()) + ",\"model\":\"" + escape(MODEL) + "\"}");
                case "/add" -> handleAddition(exchange);
                case "/api/config", "/api/transcribe", "/api/speak" -> handleGemini(exchange, path);
                default -> sendJson(exchange, 404, "{\"error\":\"Not found\"}");
            }
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
            System.err.println("Request error: " + e.getMessage());
        } finally {
            exchange.close();
        }
    }

    private static void serveFile(HttpExchange exchange, String name, String mime) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
            sendJson(exchange, 405, "{\"error\":\"GET required\"}");
            return;
        }
        // Only fixed whitelisted assets can be served; no path traversal.
        byte[] contents = Files.readAllBytes(Path.of("web", name));
        exchange.getResponseHeaders().set("Content-Type", mime);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, contents.length);
        exchange.getResponseBody().write(contents);
    }

    // Accept GET query parameters or a POST JSON body, validate numbers, and return the sum as JSON.
    private static void handleAddition(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        Map<String, String> data;
        if (method.equals("GET")) {
            data = parseQuery(exchange.getRequestURI());
        } else if (method.equals("POST")) {
            String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            if (contentType == null || !contentType.toLowerCase().startsWith("application/json")) {
                sendJson(exchange, 415, "{\"error\":\"POST requires application/json\"}");
                return;
            }
            byte[] requestBytes = exchange.getRequestBody().readNBytes(4097);
            if (requestBytes.length > 4096) {
                sendJson(exchange, 413, "{\"error\":\"Request too large\"}");
                return;
            }
            data = parseJsonFields(new String(requestBytes, StandardCharsets.UTF_8));
        } else {
            sendJson(exchange, 405, "{\"error\":\"Use GET or POST\"}");
            return;
        }
        try {
            long first = parseWholeNumber(data.get("firstNumber"));
            long second = parseWholeNumber(data.get("secondNumber"));
            String language = data.getOrDefault("language", "en");
            String comment = data.getOrDefault("comment", "");
            if (comment.length() > 120) comment = comment.substring(0, 120);
            if (!LANGUAGES.containsKey(language)) throw new IllegalArgumentException("Unsupported language.");
            long sum = first + second;
            String english = numberWords(sum);
            // Deterministic math is authoritative; the LLM only handles language.
            WordResult result = verbalize(english, language);
            String json = "{\"firstNumber\":" + first + ",\"secondNumber\":" + second
                    + ",\"sum\":" + sum + ",\"resultWords\":\"" + escape(result.words)
                    + "\",\"language\":\"" + language + "\",\"comment\":\"" + escape(comment) + "\",\"provider\":\"" + result.provider
                    + "\",\"warning\":\"" + escape(result.warning) + "\"}";
            sendJson(exchange, 200, json);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, "{\"error\":\"" + escape(ex.getMessage()) + "\"}");
        }
    }

    private static long parseWholeNumber(String value) {
        if (value == null || !value.trim().matches("[+-]?\\d{1,10}"))
            throw new IllegalArgumentException("Enter whole numbers using digits or English number words.");
        try {
            long number = Long.parseLong(value.trim());
            if (number < -999999999 || number > 999999999)
                throw new IllegalArgumentException("Each number must be between -999999999 and 999999999.");
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid or out-of-range integer.");
        }
    }

    // Convert the verified arithmetic result into English cardinal-number words without an AI call.
    private static String numberWords(long number) {
        if (number == 0) return "zero";
        if (number < 0) return "minus " + numberWords(-number);
        long[] factors = {1000000000L, 1000000L, 1000L, 1L};
        String[] labels = {"billion", "million", "thousand", ""};
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < factors.length; i++) {
            long group = number / factors[i];
            number %= factors[i];
            if (group > 0) {
                if (b.length() != 0) b.append(' ');
                b.append(underThousand((int) group));
                if (!labels[i].isEmpty()) b.append(' ').append(labels[i]);
            }
        }
        return b.toString();
    }

    private static String underThousand(int n) {
        StringBuilder sb = new StringBuilder();
        if (n >= 100) { sb.append(ONES[n / 100]).append(" hundred"); n %= 100; }
        if (n > 0 && sb.length() != 0) sb.append(' ');
        if (n >= 20) {
            sb.append(TENS[n / 10]);
            if (n % 10 != 0) sb.append('-').append(ONES[n % 10]);
        } else if (n > 0) sb.append(ONES[n]);
        return sb.toString();
    }

    // Translate ONLY already-calculated English words; if Gemini fails, warn and show English.
    private static WordResult verbalize(String english, String language) {
        if (language.equals("en")) return new WordResult(english, "local", "");
        if (apiKey().isBlank()) return new WordResult(english, "local",
                "Gemini key not configured. Translation was NOT completed; English is shown.");
        try {
            String prompt = "Translate the following English cardinal number words into " + LANGUAGES.get(language)
                    + ". Return ONLY the translation as number words. No digits, commentary, or extra lines: " + english;
            String answer = geminiText(prompt);
            if (answer.isBlank() || answer.length() > 300 || answer.matches("(?s).*\\d.*") || answer.contains("\n"))
                throw new IOException("Gemini returned unsuitable translation");
            return new WordResult(answer, "gemini", "");
        } catch (Exception e) {
            return new WordResult(english, "local", "Translation unavailable: " + safeError(e) + ". English is shown.");
        }
    }

    private record WordResult(String words, String provider, String warning) { }

    private static String apiKey() {
        String env = System.getenv("GEMINI_API_KEY");
        if (env != null && !env.isBlank()) return env.strip();
        try { return Files.exists(KEY_FILE) ? Files.readString(KEY_FILE).strip() : ""; }
        catch (IOException e) { return ""; }
    }

    private static String safeError(Exception e) {
        if (e.getMessage() == null) return "service error";
        String msg = e.getMessage();
        return msg.length() > 130 ? msg.substring(0, 130) : msg;
    }

    // Send authenticated JSON to Gemini. The API key stays on the server and is not exposed in URLs.
    private static String geminiCall(String endpoint, String payload) throws IOException {
        if (apiKey().isBlank()) throw new IOException("Save your Gemini API key first");
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(50))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8)).build();
            HttpResponse<String> response = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200)
                throw new IOException("Gemini returned HTTP " + response.statusCode() + " (check key, quota and model access)");
            return response.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Request was interrupted");
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid Gemini request");
        }
    }

    private static String geminiText(String prompt) throws IOException {
        String payload = "{\"contents\":[{\"parts\":[{\"text\":\"" + escape(prompt)
                + "\"}]}],\"generationConfig\":{\"temperature\":0,\"maxOutputTokens\":300}}";
        String response = geminiCall(GEMINI + MODEL + ":generateContent", payload);
        String result = jsonString(response, "text").strip().replaceAll("^[\\\"'` ]+|[\\\"'` ]+$", "");
        if (result.isBlank()) throw new IOException("Gemini returned no text");
        return result;
    }

    // Handle private localhost API-key configuration, speech transcription, and text-to-speech.
    private static void handleGemini(HttpExchange exchange, String path) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            sendJson(exchange, 405, "{\"error\":\"POST required\"}"); return;
        }
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.startsWith("application/json")) {
            sendJson(exchange, 415, "{\"error\":\"Expected JSON\"}"); return;
        }
        int max = path.equals("/api/transcribe") ? 2_900_000 : 4096;
        byte[] bytes = exchange.getRequestBody().readNBytes(max + 1);
        if (bytes.length > max) { sendJson(exchange, 413, "{\"error\":\"Request too large\"}"); return; }
        String input = new String(bytes, StandardCharsets.UTF_8);
        try {
            if (path.equals("/api/config")) {
                String key = jsonString(input, "apiKey").strip();
                if (key.length() < 10 || key.length() > 512) throw new IOException("Provide a valid API key");
                Files.writeString(KEY_FILE, key, StandardCharsets.UTF_8);
                try { Files.setPosixFilePermissions(KEY_FILE, Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE)); }
                catch (UnsupportedOperationException ignored) { }
                sendJson(exchange, 200, "{\"saved\":true}");
            } else if (path.equals("/api/transcribe")) {
                String mime = jsonString(input, "mimeType").split(";", 2)[0];
                if (!Set.of("audio/webm", "audio/ogg", "audio/wav").contains(mime))
                    throw new IOException("Unsupported microphone format: use Chromium");
                String audio = jsonString(input, "audio");
                if (audio.isBlank() || audio.length() > 2_800_000) throw new IOException("Audio must be under 2MB");
                byte[] audioBytes;
                try { audioBytes = Base64.getDecoder().decode(audio); }
                catch (IllegalArgumentException e) { throw new IOException("Invalid audio encoding"); }
                if (audioBytes.length > 2_000_000) throw new IOException("Audio too large");
                String prompt = "Listen to this recording of ONE spoken whole number in any language. "
                        + "Return exactly two lines: first line transcript using words, second line the integer in decimal digits ONLY (between -999999999 and 999999999). No headings.";
                String payload = "{\"contents\":[{\"parts\":[{\"text\":\"" + escape(prompt)
                        + "\"},{\"inlineData\":{\"mimeType\":\"" + mime + "\",\"data\":\"" + audio
                        + "\"}}]}],\"generationConfig\":{\"temperature\":0,\"maxOutputTokens\":150}}";
                String response = geminiCall(GEMINI + MODEL + ":generateContent", payload);
                String result = jsonString(response, "text").strip();
                String[] parts = result.split("\\R");
                if (parts.length != 2 || !parts[1].strip().matches("-?\\d{1,9}"))
                    throw new IOException("Could not recognize one whole number. Please try again.");
                long number = parseWholeNumber(parts[1].strip());
                sendJson(exchange, 200, "{\"transcript\":\"" + escape(parts[0].strip()) + "\",\"number\":" + number + "}");
            } else {
                String words = jsonString(input, "text").strip();
                if (words.isEmpty() || words.length() > 320) throw new IOException("Invalid speech text");
                String payload = "{\"contents\":[{\"parts\":[{\"text\":\"Read this answer aloud clearly: "
                        + escape(words) + "\"}]}],\"generationConfig\":{\"responseModalities\":[\"AUDIO\"],"
                        + "\"speechConfig\":{\"voiceConfig\":{\"prebuiltVoiceConfig\":{\"voiceName\":\"Kore\"}}}}}";
                String response = geminiCall(GEMINI + "gemini-2.5-flash-preview-tts:generateContent", payload);
                String audio = jsonString(response, "data");
                if (audio.isBlank()) throw new IOException("Gemini returned no speech audio (check key and quota)");
                byte[] pcm = Base64.getDecoder().decode(audio);
                if (pcm.length > 5_000_000) throw new IOException("Audio too long");
                byte[] wav = (pcm.length > 4 && pcm[0] == 'R' && pcm[1] == 'I' && pcm[2] == 'F' && pcm[3] == 'F')
                        ? pcm : wavFromPcm(pcm);
                sendJson(exchange, 200, "{\"audio\":\"" + Base64.getEncoder().encodeToString(wav) + "\"}");
            }
        } catch (IOException | IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":\"" + escape(safeError(e)) + "\"}");
        }
    }

    // Wrap 24 kHz mono 16-bit PCM from Gemini TTS in a standard WAV header.
    // Wrap Gemini raw 24 kHz PCM into a WAV container so a browser can play it.
    private static byte[] wavFromPcm(byte[] pcm) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream data = new DataOutputStream(bytes);
        data.writeBytes("RIFF"); writeLE(data, 36 + pcm.length);
        data.writeBytes("WAVEfmt "); writeLE(data, 16);
        writeLE16(data, 1); writeLE16(data, 1);
        writeLE(data, 24000); writeLE(data, 48000);
        writeLE16(data, 2); writeLE16(data, 16);
        data.writeBytes("data"); writeLE(data, pcm.length);
        data.write(pcm); data.flush(); return bytes.toByteArray();
    }
    private static void writeLE(DataOutputStream d, int value) throws IOException {
        d.writeByte(value & 255); d.writeByte((value >> 8) & 255);
        d.writeByte((value >> 16) & 255); d.writeByte((value >> 24) & 255);
    }
    private static void writeLE16(DataOutputStream d, int value) throws IOException {
        d.writeByte(value & 255); d.writeByte((value >> 8) & 255);
    }

    // Decode GET query parameters such as firstNumber, secondNumber, and language.
    private static Map<String, String> parseQuery(URI uri) {
        Map<String, String> params = new HashMap<>();
        if (uri.getRawQuery() == null) return params;
        for (String entry : uri.getRawQuery().split("&")) {
            String[] fields = entry.split("=", 2);
            if (fields.length == 2) params.put(URLDecoder.decode(fields[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(fields[1], StandardCharsets.UTF_8));
        }
        return params;
    }

    // Small flat-object decoder restricted to the fields this simple classroom API accepts.
    // For larger projects, use a proper library such as Jackson.
    private static Map<String, String> parseJsonFields(String json) {
        Map<String, String> values = new HashMap<>();
        for (String key : new String[]{"firstNumber", "secondNumber", "language", "comment"}) {
            String raw = jsonStringOrNumber(json, key);
            if (raw != null) values.put(key, raw);
        }
        return values;
    }

    private static String jsonStringOrNumber(String json, String key) {
        Pattern pattern = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(\\\"((?:\\\\.|[^\\\"\\\\])*)\\\"|(-?\\d+(?:\\.\\d+)?))");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) return null;
        return matcher.group(2) != null ? decodeJsonEscapes(matcher.group(2)) : matcher.group(3);
    }

    private static String jsonString(String json, String key) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"\\\\])*)\\\"");
        Matcher m = p.matcher(json);
        return m.find() ? decodeJsonEscapes(m.group(1)) : "";
    }

    private static String decodeJsonEscapes(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case 'n' -> out.append('\n'); case 'r' -> out.append('\r');
                    case 't' -> out.append('\t'); case '"' -> out.append('"');
                    case '\\' -> out.append('\\'); default -> out.append(next);
                }
            } else out.append(ch);
        }
        return out.toString();
    }

    private static String escape(String value) {
        StringBuilder b = new StringBuilder();
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\""); case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n"); case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t"); default -> b.append(c);
            }
        }
        return b.toString();
    }

    // Set JSON response headers/status and return a UTF-8 payload to the browser.
    private static void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
