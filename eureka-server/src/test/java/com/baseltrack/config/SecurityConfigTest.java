package com.baseltrack.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.security.username=registry",
        "eureka.security.password=registry-password"
})
class SecurityConfigTest {
    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc() {
        return MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void healthProbesArePublic() throws Exception {
        mvc().perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    }

    @Test
    void registryRequiresAuthentication() throws Exception {
        mvc().perform(get("/eureka/apps")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "REGISTRY")
    void authenticatedRegistryUserIsAllowed() throws Exception {
        mvc().perform(get("/")).andExpect(status().isOk());
    }
}
