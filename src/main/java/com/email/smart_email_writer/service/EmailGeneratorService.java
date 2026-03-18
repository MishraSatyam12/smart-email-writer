package com.email.smart_email_writer.service;

import com.email.smart_email_writer.model.EmailRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class EmailGeneratorService {

    private final WebClient webClient = WebClient.builder().build();



    @Value("${gemini.api.url}")
    private String geminiApiUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;





    public String generateEmailReply(EmailRequest emailRequest){
        String prompt=buildPrompt(emailRequest);
       Map<String,Object> requestBody=Map.of(
               "contents",new Object[]{
                       Map.of("parts",new Object[]{
                               Map.of("text",prompt)
                       })
               }
       );

        String response = webClient.post()
                .uri(geminiApiUrl)
                .header("X-goog-api-key",geminiApiKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return extractResponseContent(response);
    }
    private String extractResponseContent(String response){
        try{
            ObjectMapper objectMapper=new ObjectMapper();
            JsonNode rootNode= objectMapper.readTree(response);
            return rootNode.path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text").asString();

        }catch (Exception e){
            return "ERROR processing request: "+e.getMessage();
        }
    }

    public String buildPrompt(EmailRequest emailRequest){
        StringBuilder prompt=new StringBuilder();
        prompt.append("Generate a professional email reply for the following email.Please don't generate a subject line ");
        if(emailRequest.getTone()!=null&&!emailRequest.getTone().isEmpty()){
            prompt.append("Use a ").append(emailRequest.getTone()).append(" tone.");
        }
        prompt.append("\n Original email: \n").append(emailRequest.getContent());
        return prompt.toString();
    }


}
