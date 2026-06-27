package com.kftc.login.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kftc.login.dto.NaverUser;

@Service
public class NaverLoginService {

    @Value("${naver.client-id}")
    private String clientId;

    @Value("${naver.client-secret}")
    private String clientSecret;

    @Value("${naver.redirect-uri}")
    private String redirectUri;

    @Value("${naver.authorize-url}")
    private String authorizeUrl;

    @Value("${naver.token-url}")
    private String tokenUrl;

    @Value("${naver.profile-url}")
    private String profileUrl;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public NaverLoginService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public String createAuthorizationUrl(String state) {

        return authorizeUrl
            + "?response_type=code"
            + "&client_id=" + encode(clientId)
            + "&redirect_uri=" + encode(redirectUri)
            + "&state=" + encode(state);
    }

    public String requestAccessToken(
            String code,
            String state
    ) throws IOException, InterruptedException {

        String requestUrl =
            tokenUrl
            + "?grant_type=authorization_code"
            + "&client_id=" + encode(clientId)
            + "&client_secret=" + encode(clientSecret)
            + "&code=" + encode(code)
            + "&state=" + encode(state);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(requestUrl))
            .GET()
            .build();

        HttpResponse<String> response =
            httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                "네이버 Access Token 요청 실패: "
                + response.statusCode()
                + " / "
                + response.body()
            );
        }

        JsonNode root =
            objectMapper.readTree(response.body());

        String accessToken =
            root.path("access_token").asText();

        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException(
                "Access Token이 없습니다: "
                + response.body()
            );
        }

        return accessToken;
    }

    public NaverUser requestUserProfile(
            String accessToken
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(profileUrl))
            .header(
                "Authorization",
                "Bearer " + accessToken
            )
            .GET()
            .build();

        HttpResponse<String> response =
            httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                "네이버 프로필 요청 실패: "
                + response.statusCode()
                + " / "
                + response.body()
            );
        }

        JsonNode root =
            objectMapper.readTree(response.body());

        JsonNode profile =
            root.path("response");

        return new NaverUser(
            profile.path("id").asText(),
            profile.path("name").asText(),
            profile.path("email").asText()
        );
    }

    private String encode(String value) {
        return URLEncoder.encode(
            value,
            StandardCharsets.UTF_8
        );
    }
}