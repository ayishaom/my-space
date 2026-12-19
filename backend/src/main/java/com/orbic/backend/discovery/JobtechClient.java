
package com.orbic.backend.discovery;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Component
public class JobtechClient {

    private final RestClient client = createClient();

    private static RestClient createClient() {
        var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        return RestClient.builder()
            .baseUrl("https://jobsearch.api.jobtechdev.se")
            .requestFactory(factory)
            .build();
    }

    public JsonNode search(String query, int limit) {
        return client.get()
            .uri(uriBuilder -> uriBuilder
                .path("/search")
                .queryParam("q", query)
                .queryParam("occupation-field", "apaJ_2ja_LuF")
                .queryParam("limit", limit)
                .build())
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(JsonNode.class);
    }

    public JsonNode fetchById(String id) {
        return client.get()
            .uri("/ad/{id}", id)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(JsonNode.class);
    }
}
