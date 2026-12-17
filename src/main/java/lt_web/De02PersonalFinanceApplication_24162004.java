package lt_web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class De02PersonalFinanceApplication_24162004 extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(De02PersonalFinanceApplication_24162004.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(De02PersonalFinanceApplication_24162004.class, args);
    }
}
