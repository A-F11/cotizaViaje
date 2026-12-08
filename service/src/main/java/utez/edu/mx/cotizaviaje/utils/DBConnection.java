package utez.edu.mx.cotizaviaje.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
public class DBConnection {
    @Value("${db.host}")
    private String DB_HOST;

    @Value("${db.port}")
    private String DB_PORT;

    @Value("${db.name}")
    private String DB_NAME;

    @Value("${db.user}")
    private String DB_USER;

    @Value("${db.pass}")
    private String DB_PASS;

    @Value("${db.url}")
    private String DB_URL;

    @Value("${db.driver}")
    private String DB_DRIVER;

    @Bean
    public DataSource getConnection() {
        DriverManagerDataSource src = new DriverManagerDataSource();
        src.setUrl(DB_URL);
        src.setDriverClassName(DB_DRIVER);
        src.setUsername(DB_USER);
        src.setPassword(DB_PASS);

        return src;
    }
}
