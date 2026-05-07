package com.example.speechapi.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;

@RestController
public class AudioController {

    @Value("${groq.api.key}")
    private String apiKey;

    @GetMapping("/transcrever")
    public String transcrever() throws IOException {

        File audioFile = new File("C:/Users/joao/Music/Playlists/cade.mp3");

        if (!audioFile.exists()) {
            return "Arquivo não encontrado!";
        }

        OkHttpClient client = new OkHttpClient();

        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                        "file",
                        audioFile.getName(),
                        RequestBody.create(audioFile, MediaType.parse("audio/mpeg"))
                )
                .addFormDataPart("model", "whisper-large-v3")
                .build();

        Request request = new Request.Builder()
                .url("https://api.groq.com/openai/v1/audio/transcriptions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(requestBody)
                .build();

        Response response = client.newCall(request).execute();

        if (!response.isSuccessful()) {
            return "Erro: " + response.code() + " - " + response.body().string();
        }

        String json = response.body().string();

        ObjectMapper mapper = new ObjectMapper();

        JsonNode obj = mapper.readTree(json);

        return obj.get("text").asText();
    }
}