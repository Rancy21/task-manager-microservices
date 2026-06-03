package com.todo.task.service;

import java.util.HashMap;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationClient {
    private final RestTemplate restTemplate;

    public void sendNotfications(String message, String jwtToken) {
        String url = "http://notification-service:8083/api/notifications";

        var headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + jwtToken);

        var body = new HashMap<String, String>();
        body.put("message", message);

        var entity = new HttpEntity<>(body, headers);
        var response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        if (response.getStatusCode().isError()) {

            log.error("Error while sending notfication: {}", response.getStatusCode().toString());
            throw new RuntimeException("Error while sending notfication: " + response.getStatusCode().toString());
        }
    }
}
