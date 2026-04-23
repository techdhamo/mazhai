package org.mazhai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MazhaiApplication {
    public static void main(String[] args) {
        SpringApplication.run(MazhaiApplication.class, args);
    }
}
