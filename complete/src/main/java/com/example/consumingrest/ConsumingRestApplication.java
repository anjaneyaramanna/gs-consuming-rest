package com.example.consumingrest;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@SpringBootApplication
public class ConsumingRestApplication {

  private static final Logger log = LoggerFactory.getLogger(ConsumingRestApplication.class);

  public static void main(String[] args) {
    SpringApplication.run(ConsumingRestApplication.class, args);
  }

  @Bean
  @Profile("!test")
  public ApplicationRunner run(RestClient.Builder builder,
      @Value("${readiness.github.base-url}") String baseUrl) {
    var requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(Duration.ofSeconds(3));
    requestFactory.setReadTimeout(Duration.ofSeconds(3));
    var lookup = new GitHubRepositoryClient(builder.baseUrl(baseUrl).requestFactory(requestFactory).build());
    return args -> {
      try {
        var repository = lookup.fetch();
        log.info("GitHub repository: {} (default branch: {})", repository.name(), repository.defaultBranch());
      } catch (RestClientException error) {
        log.warn("GitHub repository metadata unavailable: {}", error.getClass().getSimpleName());
      }
    };
  }
}
