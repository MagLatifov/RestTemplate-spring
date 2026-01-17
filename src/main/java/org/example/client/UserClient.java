package org.example.client;

import lombok.RequiredArgsConstructor;
import org.example.model.User;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class UserClient {
    private final RestTemplate restTemplate;
    private static final String API_URL = "http://94.198.50.185:7081/api/users";

    public ResponseEntity<String> getAllUser() {
        return restTemplate.getForEntity(API_URL, String.class);
    }

    public ResponseEntity<User> getUser(Long id, HttpHeaders headers) {
        HttpEntity<Void> request = new HttpEntity<>(headers);
        return restTemplate.exchange(
                API_URL + "/" + id,
                HttpMethod.GET,
                request,
                User.class);
    }

    public String postUser(User user, HttpHeaders headers) {
        HttpEntity<User> request = new HttpEntity<>(user, headers);
        return restTemplate.postForObject(API_URL, request, String.class);
    }

    public String putUser(User user, HttpHeaders headers) {
        HttpEntity<User> request = new HttpEntity<>(user, headers);
        return restTemplate.exchange(API_URL, HttpMethod.PUT, request, String.class).getBody();
    }

    public  String deleteUser(Long id, HttpHeaders headers) {
        HttpEntity<Void> request = new HttpEntity<>(headers);
        return restTemplate.exchange(API_URL + "/" + id, HttpMethod.DELETE, request, String.class).getBody();
    }

}
