package hello.springbatchpractice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SpringbatchPracticeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringbatchPracticeApplication.class, args);
    }

}
