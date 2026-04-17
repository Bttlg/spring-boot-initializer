package com.hades.whitelabel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = {
        "com.hades.whitelabel.repository"
})
public class DatabaseConfig extends AbstractMongoClientConfiguration {
    @Value("${spring.mongodb.host}")
    private String dbName;

    @Value("${spring.mongodb.uri}")
    private String primaryUri;

    @Override
    protected String getDatabaseName() {
        return dbName;
    }
}
