package com.bizquery.aiclient;

import com.bizquery.model.ChatRequest;
import com.bizquery.model.Message;
import com.bizquery.properties.LLMProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.List;


@Data
public class OpenAICompatibleLLMClient implements LLMClient {
    private final HttpClient httpClient;
    private final LLMProperties properties;
    private final ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(OpenAICompatibleLLMClient.class);


    public OpenAICompatibleLLMClient(LLMProperties properties){
        this.httpClient = createHttpClient(properties);
        this.properties = properties;
        this.objectMapper = new ObjectMapper();
    }


    @Override
    public String chat(String prompt) {
        ChatRequest request = ChatRequest.builder()
                        .model(properties.getModel())
                        .messages(List.of(new Message("user", prompt)))
                        .temperature(properties.getTemperature())
                        .max_tokens(properties.getMaxTokens())
                        .build();

        String body;
        try {
            body = objectMapper.writeValueAsString(request);
        }catch(Exception e){
            throw new RuntimeException("Serialize request failed", e);
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(properties.getEndpoint() + "/v1/chat/completions"))
                .header("Content-Type", "application/json");

        if(properties.getApiKey()!=null && !properties.getApiKey().isBlank()){
            builder.header("Authorization", "Bearer " + properties.getApiKey());
        }

        HttpRequest httpRequest = builder
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

        try {
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            return parseResponse(response.body());
        }catch(Exception e){
            throw new RuntimeException("LLM request failed", e);
        }
    }

    private HttpClient createHttpClient(LLMProperties properties){
        HttpClient.Builder builder = HttpClient.newBuilder();

        if(!properties.isVerifySsl()){
            log.warn(
                    "SSL verification disabled for LLM endpoint: {}",
                    properties.getEndpoint()
            );
            try {
                SSLContext sslContext = SSLContext.getInstance("TLS");
                TrustManager[] trustAll = new TrustManager[]{
                    new X509TrustManager() {

                        @Override
                        public X509Certificate[] getAcceptedIssuers(){
                            return new X509Certificate[0];
                        }

                        @Override
                        public void checkClientTrusted(X509Certificate[] chain, String authType){

                        }

                        @Override
                        public void checkServerTrusted(X509Certificate[] chain, String authType){

                        }
                    }
                };

                sslContext.init(null, trustAll, new SecureRandom());
                builder.sslContext(sslContext);

            }catch(Exception e){
                throw new RuntimeException("Create insecure SSL context failed", e);
            }
        }

        return builder.build();
    }

    private String parseResponse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode content = root
                            .path("choices")
                            .get(0)
                            .path("message")
                            .path("content");

            if(content.isMissingNode()){
                throw new RuntimeException("LLM response content missing: " + json);
            }
            return content.asText();
        }catch(Exception e){
            throw new RuntimeException("Parse LLM response failed", e);
        }
    }
}
