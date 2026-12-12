package com.baseltrack.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IdentityControllerMappingTest {
    @Test
    void exposesAllThirtyFiveDocumentedBusinessEndpoints() {
        Set<String> mappings = new HashSet<>();
        for (Class<?> controller : Set.of(
                AuthController.class, UserController.class, RoleController.class,
                BankAccessController.class, BankController.class,
                PasswordPolicyController.class, SessionController.class,
                ProfileController.class, UserDashboardController.class)) {
            String base = controller.getAnnotation(RequestMapping.class) == null
                    ? "" : controller.getAnnotation(RequestMapping.class).value()[0];
            for (Method method : controller.getDeclaredMethods()) {
                Mapping mapping = mapping(method);
                if (mapping != null) {
                    mappings.add(mapping.method + " " + base + mapping.path);
                }
            }
        }

        assertEquals(35, mappings.size());
    }

    private static Mapping mapping(Method method) {
        if (method.isAnnotationPresent(GetMapping.class)) {
            return new Mapping("GET", path(method.getAnnotation(GetMapping.class).value()));
        }
        if (method.isAnnotationPresent(PostMapping.class)) {
            return new Mapping("POST", path(method.getAnnotation(PostMapping.class).value()));
        }
        if (method.isAnnotationPresent(PutMapping.class)) {
            return new Mapping("PUT", path(method.getAnnotation(PutMapping.class).value()));
        }
        if (method.isAnnotationPresent(PatchMapping.class)) {
            return new Mapping("PATCH", path(method.getAnnotation(PatchMapping.class).value()));
        }
        if (method.isAnnotationPresent(DeleteMapping.class)) {
            return new Mapping("DELETE", path(method.getAnnotation(DeleteMapping.class).value()));
        }
        return null;
    }

    private static String path(String[] values) {
        return values.length == 0 ? "" : values[0];
    }

    private record Mapping(String method, String path) {
    }
}
