package com.smartta.service;

import com.smartta.dao.DataPaths;
import com.smartta.model.Job;
import com.smartta.model.MatchResult;
import com.smartta.model.TAProfile;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Thin wrapper around the DeepSeek Chat Completions API.
 * Handles key persistence, JSON assembly, HTTP calls and response parsing.
 */
public class LLMService {

    private static final String API_URL = "https://api.deepseek.com/chat/completions";
    private static final String MODEL = "deepseek-v4-flash";

    /** Built-in fallback key — used when no llm.properties file is present. */
    private static final String FALLBACK_API_KEY = "sk-1c45e55464ea4ab7bd55c78a1c8ab462";

    private static final String SYSTEM_PROMPT = "You are a TA recruitment assistant. Given a TA profile and a job posting, "
            +
            "evaluate how well the TA matches the job. Consider: skill overlap (most important; " +
            "use semantic matching, e.g. 'PyTorch' implies 'Python'), relevant module grades, " +
            "prior TA experience, availability vs estimated hours, and preferred modules. " +
            "Respond ONLY with a JSON object containing exactly these keys: " +
            "\"score\" (integer 0-100), " +
            "\"level\" (string: Low | Medium | High | Excellent), " +
            "\"strengths\" (array of short strings), " +
            "\"concerns\"  (array of short strings), " +
            "\"summary\"   (one concise sentence).";

    private final String apiKey;

    public LLMService(String apiKey) {
        this.apiKey = apiKey;
    }

    // ── Static key management ─────────────────────────────────────────────────

    private static Path configFilePath() {
        return DataPaths.dataDirectory().resolve("llm.properties");
    }

    /** Returns true if an API key is available (file or built-in fallback). */
    public static boolean isConfigured() {
        if (!FALLBACK_API_KEY.isEmpty())
            return true;
        try {
            Path p = configFilePath();
            if (!Files.exists(p))
                return false;
            return !readKeyFromFile(p).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Loads the saved API key.
     *
     * @throws IOException if the config file is missing or the key is empty
     */
    public static String loadKey() throws IOException {
        Path p = configFilePath();
        if (Files.exists(p)) {
            String key = readKeyFromFile(p);
            if (!key.isEmpty())
                return key;
        }
        if (!FALLBACK_API_KEY.isEmpty())
            return FALLBACK_API_KEY;
        throw new IOException("LLM API key not configured. Enter your key when prompted.");
    }

    /** Persists the API key to {@code <dataDir>/llm.properties}. */
    public static void saveKey(String key) throws IOException {
        Path p = configFilePath();
        Files.createDirectories(p.getParent());
        Properties props = new Properties();
        props.setProperty("api.key", key.trim());
        try (OutputStream out = Files.newOutputStream(p)) {
            props.store(out, "SmartTA LLM Configuration — do not share this file");
        }
    }

    private static String readKeyFromFile(Path p) throws IOException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(p)) {
            props.load(in);
        }
        return props.getProperty("api.key", "").trim();
    }

    // ── Core evaluation ───────────────────────────────────────────────────────

    /**
     * Calls the LLM to evaluate how well {@code ta} fits {@code job}.
     *
     * @return a populated {@link MatchResult} (never null)
     * @throws IOException          on HTTP or key error
     * @throws InterruptedException if the thread is interrupted
     */
    public MatchResult evaluateTAJobMatch(TAProfile ta, Job job)
            throws IOException, InterruptedException {

        JSONObject payload = new JSONObject();
        payload.put("ta_profile", buildTAJson(ta));
        payload.put("job", buildJobJson(job));

        String raw = callApi(SYSTEM_PROMPT, payload.toString());
        MatchResult r = parseMatchResult(raw);
        r.setJobId(job.getJobID());
        r.setModuleName(job.getModuleName());
        r.setEstimatedHours(job.getEstimatedHours());
        r.setStudentId(ta.getStudentID());
        return r;
    }

    // ── JSON builders ─────────────────────────────────────────────────────────

    private JSONObject buildTAJson(TAProfile ta) {
        JSONObject obj = new JSONObject();
        obj.put("student_id", ta.getStudentID());
        obj.put("name", ta.getName());
        obj.put("skills", ta.getSkills() != null ? ta.getSkills() : "");
        obj.put("availability_hours_per_week", ta.getAvailability());
        obj.put("preferred_modules",
                ta.getPreferredModules() != null ? ta.getPreferredModules() : "");

        String cvPath = ta.getCvFilePath();
        if (cvPath != null && cvPath.toLowerCase().endsWith(".txt")) {
            try {
                Path full = DataPaths.dataDirectory().resolve(cvPath);
                if (Files.exists(full)) {
                    String text = Files.readString(full, StandardCharsets.UTF_8);
                    if (text.length() > 2500)
                        text = text.substring(0, 2500) + "...";
                    obj.put("cv_text", text);
                }
            } catch (IOException ignored) {
            }
        }
        return obj;
    }

    private static JSONObject buildJobJson(Job job) {
        JSONObject obj = new JSONObject();
        obj.put("job_id", job.getJobID());
        obj.put("module_name", job.getModuleName());
        obj.put("required_skills", job.getRequiredSkills());
        obj.put("estimated_hours_per_week", job.getEstimatedHours());
        return obj;
    }

    // ── HTTP call ─────────────────────────────────────────────────────────────

    private String callApi(String systemPrompt, String userContent)
            throws IOException, InterruptedException {

        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("response_format", new JSONObject().put("type", "json_object"));

        JSONArray messages = new JSONArray();
        messages.put(new JSONObject().put("role", "system").put("content", systemPrompt));
        messages.put(new JSONObject().put("role", "user").put("content", userContent));
        body.put("messages", messages);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json; charset=utf-8")
                .timeout(Duration.ofSeconds(90))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() != 200) {
            String detail = resp.body();
            try {
                detail = new JSONObject(detail).optString("error", detail);
            } catch (Exception ignored) {
            }
            throw new IOException("DeepSeek API error " + resp.statusCode() + ": " + detail);
        }

        return new JSONObject(resp.body())
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
    }

    // ── Response parsing ──────────────────────────────────────────────────────

    private static MatchResult parseMatchResult(String json) {
        MatchResult r = new MatchResult();
        try {
            JSONObject obj = new JSONObject(json);
            r.setScore(obj.optInt("score", 0));
            r.setLevel(obj.optString("level", "Unknown"));
            r.setSummary(obj.optString("summary", ""));

            List<String> strengths = new ArrayList<>();
            JSONArray sa = obj.optJSONArray("strengths");
            if (sa != null)
                for (int i = 0; i < sa.length(); i++)
                    strengths.add(sa.getString(i));
            r.setStrengths(strengths);

            List<String> concerns = new ArrayList<>();
            JSONArray ca = obj.optJSONArray("concerns");
            if (ca != null)
                for (int i = 0; i < ca.length(); i++)
                    concerns.add(ca.getString(i));
            r.setConcerns(concerns);

        } catch (Exception e) {
            r.setScore(0);
            r.setLevel("Unknown");
            r.setSummary("Failed to parse AI response: " + e.getMessage());
        }
        return r;
    }
}
