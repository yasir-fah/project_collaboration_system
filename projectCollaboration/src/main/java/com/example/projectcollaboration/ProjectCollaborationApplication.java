package com.example.projectcollaboration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ProjectCollaborationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectCollaborationApplication.class, args);
    }

}
