
package com.orbic.backend.discovery;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Component
public class JobtechClient {

    private final RestClient client = RestClient.builder()
        .baseUrl("https://jobsearch.api.jobtechdev.se")
        .build();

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
}
