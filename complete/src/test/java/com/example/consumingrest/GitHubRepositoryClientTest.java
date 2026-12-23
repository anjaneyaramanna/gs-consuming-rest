package com.example.consumingrest;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GitHubRepositoryClientTest {
  private static final String URL = "https://api.github.com/repos/spring-guides/gs-rest-service";
  private MockRestServiceServer server;
  private GitHubRepositoryClient client;

  @BeforeEach
  void setUp() {
    var builder = RestClient.builder().baseUrl("https://api.github.com");
    server = MockRestServiceServer.bindTo(builder).build();
    client = new GitHubRepositoryClient(builder.build());
  }

  @Test
  void mapsNameAndDefaultBranch() {
    server.expect(requestTo(URL)).andRespond(withSuccess(
        "{\"name\":\"gs-rest-service\",\"default_branch\":\"main\",\"id\":123}", MediaType.APPLICATION_JSON));
    assertEquals(new GitHubRepositoryClient.Repository("gs-rest-service", "main"), client.fetch());
    server.verify();
  }

  @Test
  void reportsMissingRepository() {
    server.expect(requestTo(URL)).andRespond(withResourceNotFound());
    assertThrows(HttpClientErrorException.NotFound.class, client::fetch);
    server.verify();
  }

  @Test
  void reportsReadTimeout() {
    server.expect(requestTo(URL)).andRespond(withException(new SocketTimeoutException("test timeout")));
    assertThrows(ResourceAccessException.class, client::fetch);
    server.verify();
  }
}
