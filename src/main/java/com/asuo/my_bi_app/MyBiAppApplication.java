package com.asuo.my_bi_app;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class MyBiAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyBiAppApplication.class, args);
    }

}
