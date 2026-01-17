package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.client.UserClient;
import org.example.model.User;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserClient userClient;
    private String sessionId;

    private void prepareHeaders() {
        try {
            ResponseEntity<String> response = userClient.getAllUser();
            List<String> cookies = response.getHeaders().get("Set-Cookie");
            if (!cookies.isEmpty() || Objects.nonNull(sessionId)) {
                this.sessionId = Objects.requireNonNull(
                                response.getHeaders().getFirst(HttpHeaders.SET_COOKIE), "\"Cookie не может по идеи быть null\"")
                        .split(";")[0];
            } else {
                throw new RuntimeException("Сервер что то не захотел присылать Set-Cookie.");
            }
        } catch (Exception e) {
            log.error("Ошибка при получении сессии: {}",e.getMessage());
            throw e;
        }
    }

    private HttpHeaders getHeaders() {
        if (Objects.isNull(sessionId)) {
            prepareHeaders();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.COOKIE, sessionId);
        return headers;
    }

    public void runRequest() {
        StringBuilder finalCode = new StringBuilder();
        //===== берем сессию
        User userCreate = new User(3L, "James", "Brown", (byte) 45);

        String responsePost = userClient.postUser(userCreate, getHeaders());
        finalCode.append(responsePost);

        try {
            ResponseEntity<User> responseGetUser = userClient.getUser(userCreate.getId(), getHeaders());
        } catch (HttpClientErrorException.NotFound e) {
            log.error("Пользователь с таким ID:{} не найден", userCreate.getId());
        } catch (Exception e) {
            log.error("Произошла ошибка в запросе {}", e.getMessage());
        }

        userCreate.setName("Thomas");
        userCreate.setLastName("Shelby");
        String responsePut = userClient.putUser(userCreate, getHeaders());
        finalCode.append(responsePut);
        String responseDelete = userClient.deleteUser(userCreate.getId(), getHeaders());
        finalCode.append(responseDelete);
        log.info(" ----- ПОЛУЧЕН КОД ---------");
        log.info(finalCode.toString());
        log.info(" ----- ----------- ---------");
    }

}
