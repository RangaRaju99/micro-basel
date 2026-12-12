package com.baseltrack.mapper;

import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IdentityMapperTest {
    private final IdentityMapper mapper = new IdentityMapperImpl();

    @Test
    void mapsUserResponseWithoutExposingPasswordHash() {
        User user = new User();
        user.setId(42L);
        user.setUsername("analyst");
        user.setEmail("analyst@example.test");
        user.setPasswordHash("must-not-be-returned");

        var response = mapper.user(user);

        assertEquals(42L, response.userId());
        assertEquals("analyst", response.username());
        assertEquals("analyst@example.test", response.email());
    }

    @Test
    void mapsNestedPasswordPolicyRules() {
        PasswordPolicy policy = new PasswordPolicy();
        policy.setMinimumLength(14);
        policy.setMaximumLength(80);
        policy.setExpiryDays(60);
        policy.setRequireUppercase(false);
        policy.setRequireLowercase(true);
        policy.setRequireDigit(true);
        policy.setRequireSpecial(false);

        var response = mapper.policy(policy);

        assertEquals(14, response.minLength());
        assertEquals(80, response.maxLength());
        assertEquals(60, response.passwordExpiryDays());
        assertEquals(false, response.complexityRules().uppercase());
        assertEquals(true, response.complexityRules().lowercase());
        assertEquals(true, response.complexityRules().digit());
        assertEquals(false, response.complexityRules().special());
    }
}
