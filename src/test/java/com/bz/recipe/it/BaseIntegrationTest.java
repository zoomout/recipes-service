package com.bz.recipe.it;

import com.bz.recipe.it.support.RecipeFixtures;
import com.bz.recipe.it.support.TestIdentityProvider;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/truncate-tables.sql")
public abstract class BaseIntegrationTest {

    protected RecipeFixtures fixtures;

    @LocalServerPort
    private int port;

    @Autowired
    void initFixtures(
        JdbcTemplate jdbcTemplate
    ) {
        fixtures = new RecipeFixtures(jdbcTemplate);
    }

    @DynamicPropertySource
    static void testProperties(
        DynamicPropertyRegistry registry
    ) {
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri", TestIdentityProvider::jwkSetUri);
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", TestIdentityProvider::issuer);
        registry.add("spring.security.oauth2.resourceserver.jwt.audiences", TestIdentityProvider::audience);
        registry.add("management.server.port", () -> "0");
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:recipes;DB_CLOSE_DELAY=-1");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
    }

    @BeforeEach
    void setUpRestAssuredAndIdentityProvider() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        TestIdentityProvider.resetAndStubJwks();
    }
}
