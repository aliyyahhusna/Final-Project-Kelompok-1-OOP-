
package com.kelompok13.doodlequest.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class ApiScoreService {

    private static final String BASE_URL =
            "http://localhost:8080/api/scores";

    private final HttpClient client =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();


    // SAVE SCORE
    public CompletableFuture<String> saveScore(
            int score,
            String token
    ) {

        String json = "{\"score\":" + score + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return client.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenApply(response -> {

            if (response.statusCode() == 201) {
                return "Score berhasil disimpan!";
            }

            throw new RuntimeException(
                    "Gagal menyimpan score. HTTP "
                            + response.statusCode()
                            + ": " + response.body()
            );
        });
    }


    // GET PERSONAL BEST
    public CompletableFuture<Integer> getMyHighScore(
            String token
    ) {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/high-score"))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        return client.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenApply(response -> {

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Gagal mengambil Personal Best. HTTP "
                                + response.statusCode()
                                + ": " + response.body()
                );
            }

            try {
                return Integer.parseInt(response.body().trim());
            } catch (NumberFormatException e) {
                throw new RuntimeException(
                        "Format respons Personal Best tidak valid",
                        e
                );
            }
        });
    }
}
