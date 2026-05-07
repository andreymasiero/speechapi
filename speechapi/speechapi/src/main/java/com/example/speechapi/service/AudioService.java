package com.example.speechapi.service;

import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class AudioService {

    @Value("${groq.api.key}")
    private String apiKey;

    public String transcreverAudio(String caminhoAudio) {

        try {

            OkHttpClient client = new OkHttpClient();

            File audio = new File(caminhoAudio);

            RequestBody requestBody =
                    new MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart(
                                    "file",
                                    audio.getName(),
                                    RequestBody.create(
                                            audio,
                                            MediaType.parse("audio/mpeg")
                                    )
                            )
                            .addFormDataPart("model", "whisper-large-v3")
                            .build();

            Request request = new Request.Builder()
                    .url("https://api.groq.com/openai/v1/audio/transcriptions")
                    .post(requestBody)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .build();

            Response response = client.newCall(request).execute();

            return response.body().string();

        } catch (IOException e) {
            return e.getMessage();
        }
    }
}
