
package com.orbic.backend.discovery;

import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RemotiveClient {

    private final RestClient restClient = RestClient.create();

    public JsonNode fetchJobs() {
        return restClient.get()
            .uri("https://remotive.com/api/remote-jobs?category=software-dev&limit=100")
            .retrieve()
            .body(JsonNode.class);
    }
}
