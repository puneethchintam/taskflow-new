package com.example.taskflow.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.protocols.jsoncore.JsonNode;

import javax.sql.DataSource;

@Configuration
public class DatabaseConfig {

    @Value("${aws.secretsmanager.secret-name}")
    private String secretName;

    @Value("${aws.region}")
    private String region;

    @Value("${spring.datasource.url}")
    private String databaseUrl;

    @Bean
    public DataSource dataSource() {

        String secret;

        try (SecretsManagerClient client =
                     SecretsManagerClient.builder()
                             .region(Region.of(region))
                             .build()) {

            secret = client.getSecretValue(
                    GetSecretValueRequest.builder()
                            .secretId(secretName)
                            .build()
            ).secretString();
        }

        JsonNode credentials = JsonNode.parser().parse(secret);

        String username = credentials.asObject()
                .get("DB_USERNAME").asString();

        String password = credentials.asObject()
                .get("DB_PASSWORD").asString();

        HikariDataSource dataSource = new HikariDataSource();

        dataSource.setJdbcUrl(databaseUrl);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");

        return dataSource;
    }
}