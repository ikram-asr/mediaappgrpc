package ma.xproce.mediaclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MediaclientApplication {

    public static void main(String[] args) {
        System.out.println("Properties loaded: " +
                MediaclientApplication.class
                        .getClassLoader()
                        .getResource("application.properties"));

        SpringApplication.run(MediaclientApplication.class, args);

    }

}
