package com.northwest.seamless.configurations;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.RequiredArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Configuration
@RequiredArgsConstructor
public class GraphAuthService {

    private final WebClient webClient = WebClient.builder().build();

    @Value("${azure.tenant-id}")
    private String tenantId;

    @Value("${azure.client-id}")
    private String clientId;

    @Value("${azure.client-secret}")
    private String clientSecret;

    @Value("${azure.scope}")
    private String scope;

    public String getAccessToken() {

        String url = "https://login.microsoftonline.com/"
                + tenantId + "/oauth2/v2.0/token";

        GraphTokenResponse response = webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("client_id", clientId)
                        .with("scope", scope)
                        .with("grant_type", "client_credentials")
                        .with("client_secret", clientSecret))
                .retrieve()
                .bodyToMono(GraphTokenResponse.class)
                .block();

        if (response == null || response.getAccessToken() == null) {
            throw new IllegalStateException(
                    "Unable to obtain Microsoft Graph access token");
        }

        return response.getAccessToken();
    }

    @Getter
    @Setter
    public static class GraphTokenResponse {
        private String token_type;
        private Integer expires_in;

        @JsonProperty("access_token")
        private String accessToken;
    }
}