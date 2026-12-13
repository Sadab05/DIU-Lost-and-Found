package com.diu.lostandfound;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the DIU Lost & Found Portal.
 *
 * @SpringBootApplication enables component scanning, auto-configuration,
 * and starts the embedded Tomcat web server on http://localhost:8080.
 */
@SpringBootApplication
public class DiuLostAndFoundApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiuLostAndFoundApplication.class, args);
    }
}
