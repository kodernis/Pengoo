package pengoo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
//vypiname autoconfiguraciu lebo uz mame nastavene Factory na JDBC, Hiakri

public class RestApplication {

    public static void main(String[] args){
        Factory.INSTANCE.setDaoType(Factory.DaoType.POSTGRESQL);
        SpringApplication.run(RestApplication.class, args);
    }
}
