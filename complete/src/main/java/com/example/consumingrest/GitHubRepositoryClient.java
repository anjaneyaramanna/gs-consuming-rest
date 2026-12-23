package com.example.consumingrest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

record GitHubRepositoryClient(RestClient client) {
  Repository fetch() {
    Repository repository = client.get().uri("/repos/spring-guides/gs-rest-service")
        .header("Accept", "application/vnd.github+json")
        .header("User-Agent", "deployment-readiness-lab")
        .retrieve().body(Repository.class);
    if (repository == null) {
      throw new RestClientException("GitHub response did not contain repository metadata");
    }
    return repository;
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  record Repository(String name, @JsonProperty("default_branch") String defaultBranch) {}
}
