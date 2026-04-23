package cm.ndicsonlabs.apg.config;


import cm.ndicsonlabs.apg.common.EmbeddedMariaDBManager;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Autowired
    private EmbeddedMariaDBManager embeddedMariaDB;

    @Value("${spring.datasource.hikari.maximum-pool-size:10}")
    private int maxPoolSize;

    @Value("${spring.datasource.driver-class-name}")
    private String datasourceDriver;

    @Bean
    public DataSource dataSource() {
        embeddedMariaDB.start();
        return DataSourceBuilder
                .create()
                .username(embeddedMariaDB.getUsername())
                .password(embeddedMariaDB.getPassword())
                .url(embeddedMariaDB.getJdbcUrl())
                .driverClassName(datasourceDriver)
                .build();
//        HikariConfig cfg = new HikariConfig();
//        cfg.setJdbcUrl(embeddedMariaDB.getJdbcUrl());
//        cfg.setUsername(embeddedMariaDB.getUsername());
//        cfg.setPassword(embeddedMariaDB.getPassword());
//        cfg.setMaximumPoolSize(maxPoolSize);
//        cfg.addDataSourceProperty("cachePrepStmts", "true");
//        cfg.addDataSourceProperty("prepStmtCacheSize", "250");
//        cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
//        return new HikariDataSource(cfg);
    }
}

