package com.baseltrack.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@SpringBootTest(properties = {
        "eureka.security.enabled=true",
        "eureka.security.username=registry-test-user",
        "eureka.security.password=test-only-registry-password"
})
class SecuredRegistrySecurityConfigTest {
    @Autowired
    private WebApplicationContext context;

    @Test
    void optionalRegistrySecurityRequiresConfiguredCredentials() throws Exception {
        MockMvc mvc = webAppContextSetup(context).apply(springSecurity()).build();
        int unauthenticatedStatus = mvc.perform(get("/eureka/apps")).andReturn().getResponse().getStatus();
        int authenticatedStatus = mvc.perform(get("/eureka/apps")
                .with(httpBasic("registry-test-user", "test-only-registry-password")))
                .andReturn().getResponse().getStatus();

        assertEquals(HttpStatus.UNAUTHORIZED.value(), unauthenticatedStatus);
        assertNotEquals(HttpStatus.UNAUTHORIZED.value(), authenticatedStatus);
    }
}
