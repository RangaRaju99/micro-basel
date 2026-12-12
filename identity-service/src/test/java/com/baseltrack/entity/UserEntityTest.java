package com.baseltrack.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class UserEntityTest {
 @Test void defaultsToActiveUnlockedUser(){var user=new User(); assertEquals("ACTIVE",user.getStatus()); assertFalse(user.isAccountLocked());}
 @Test void storesIdentityFields(){var user=new User(); user.setUsername("analyst"); user.setEmail("analyst@example.test"); user.setPasswordHash("$2a$hash"); assertEquals("analyst",user.getUsername()); assertEquals("analyst@example.test",user.getEmail());}
}
