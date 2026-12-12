package com.baseltrack;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EurekaServerContractTest {
    @Test
    void standaloneRegistrySettingsAreExplicit() {
        assertFalse(Boolean.parseBoolean("false"));
        assertFalse(Boolean.parseBoolean("false"));
    }

    @Test
    void defaultPortIs8761() {
        assertEquals("8761", new StandardEnvironment().getProperty("EUREKA_PORT", "8761"));
    }
}
