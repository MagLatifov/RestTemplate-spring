package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.config.RestTemplateConfig;
import org.example.service.UserService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@Slf4j
public class Main {

    public static void main(String[] args) {

        //Инициализация Application Context
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.scan("org.example");
            context.register(RestTemplateConfig.class);
            context.refresh();

            UserService userService = context.getBean(UserService.class);
            log.info("Начинаем работу .... ");

            userService.runRequest();

        }
    }
}