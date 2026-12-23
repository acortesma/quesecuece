package io.acm.quesecuece;

import org.springframework.boot.SpringApplication;

/** Runs the application locally against a disposable PostgreSQL container. */
public class TestQuesecueceApplication {

    public static void main(String[] args) {

        SpringApplication.from(QuesecueceApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
