package agent;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class OpenAI {
    private static final String DEFAULT_BASE_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String DEFAULT_MODEL = "openai/gpt-4o";

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final OkHttpClient client;
    private final ObjectMapper objectMapper;

    /**
     * Create client using env: OPENROUTER_API_KEY (or OPENAI_API_KEY), optional OPENROUTER_BASE_URL, optional OPENROUTER_MODEL.
     */
    public OpenAI() {
        this(
            System.getenv().getOrDefault("OPENROUTER_API_KEY", System.getenv("OPENAI_API_KEY")),
            System.getenv().getOrDefault("OPENROUTER_BASE_URL", DEFAULT_BASE_URL),
            System.getenv().getOrDefault("OPENROUTER_MODEL", DEFAULT_MODEL)
        );
    }

    /**
     * Create client with explicit config (e.g. for tests or custom endpoints).
     */
    public OpenAI(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey != null ? apiKey : "";
        this.baseUrl = baseUrl != null ? baseUrl : DEFAULT_BASE_URL;
        this.model = model != null ? model : DEFAULT_MODEL;
        this.client = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public String call(List<Message> messages) throws IOException {
        System.out.println("Calling OpenAI with messages " + messages);
        
        // Build request body
        ChatRequest request = new ChatRequest(
            model,
            messages.stream()
                .map(m -> new ChatMessage(m.role().getValue(), m.content()))
                .collect(Collectors.toList())
        );
        
        String requestBody = objectMapper.writeValueAsString(request);
        
        RequestBody body = RequestBody.create(
            requestBody,
            MediaType.get("application/json; charset=utf-8")
        );
        
        Request httpRequest = new Request.Builder()
            .url(baseUrl)
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .post(body)
            .build();
        
        try (Response response = client.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            
            String responseBody = response.body().string();
            ChatResponse chatResponse = objectMapper.readValue(responseBody, ChatResponse.class);
            
            String responseContent = chatResponse.choices().get(0).message().content();
            System.out.println("Response content " + responseContent);
            return responseContent != null ? responseContent : "";
        }
    }

    public enum Role {
        USER("user"),
        ASSISTANT("assistant"),
        SYSTEM("system");

        private final String value;

        Role(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    public record Message(Role role, String content) {}

    private record ChatRequest(
        String model,
        @JsonProperty("messages") List<ChatMessage> messages
    ) {}

    private record ChatMessage(String role, String content) {}

    private record ChatResponse(
        List<Choice> choices
    ) {}

    private record Choice(MessageContent message) {}

    private record MessageContent(String content) {}
}

