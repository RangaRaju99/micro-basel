package com.baseltrack.contract;

import com.baseltrack.controller.*;
import com.baseltrack.service.ReconciliationService;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Ensures the 38 public operations remain uniquely routed through typed controllers. */
class ReconciliationControllerContractTest {
    private static final Set<Class<?>> CONTROLLERS = Set.of(
            DataQualityController.class,
            ReconciliationController.class,
            VarianceAnalysisController.class,
            BusinessExceptionController.class,
            InvestigationController.class,
            ApprovalCaseController.class,
            DashboardController.class);

    @Test
    void allOriginalOperationsHaveExactlyOneTypedControllerMapping() {
        Set<String> mappings = new HashSet<>();
        for (Class<?> controller : CONTROLLERS) {
            for (Method method : controller.getDeclaredMethods()) {
                String httpMethod = httpMethod(method);
                if (httpMethod == null) {
                    continue;
                }
                String[] paths = paths(method);
                for (String path : paths) {
                    assertTrue(mappings.add(httpMethod + " " + path),
                            "Duplicate route " + httpMethod + " " + path);
                    assertTrue(method.getGenericReturnType().getTypeName().contains("ApiResponse<"),
                            "Route must use ApiResponse<T>: " + method);
                    assertFalse(method.getGenericReturnType().getTypeName().contains("<?>"),
                            "Route must not use a wildcard business response: " + method);
                }
            }
        }
        assertEquals(38, mappings.size());
    }

    @Test
    void reconciliationServiceNoLongerExposesTheGenericDispatcher() {
        assertTrue(java.util.Arrays.stream(ReconciliationService.class.getDeclaredMethods())
                .noneMatch(method -> method.getParameterTypes().length > 0
                        && java.util.Arrays.stream(method.getParameterTypes())
                        .anyMatch(java.util.Map.class::isAssignableFrom)));
    }

    private static String httpMethod(Method method) {
        if (method.isAnnotationPresent(GetMapping.class)) return "GET";
        if (method.isAnnotationPresent(PostMapping.class)) return "POST";
        if (method.isAnnotationPresent(PutMapping.class)) return "PUT";
        if (method.isAnnotationPresent(PatchMapping.class)) return "PATCH";
        if (method.isAnnotationPresent(DeleteMapping.class)) return "DELETE";
        return null;
    }

    private static String[] paths(Method method) {
        if (method.isAnnotationPresent(GetMapping.class)) return method.getAnnotation(GetMapping.class).value();
        if (method.isAnnotationPresent(PostMapping.class)) return method.getAnnotation(PostMapping.class).value();
        if (method.isAnnotationPresent(PutMapping.class)) return method.getAnnotation(PutMapping.class).value();
        if (method.isAnnotationPresent(PatchMapping.class)) return method.getAnnotation(PatchMapping.class).value();
        return method.getAnnotation(DeleteMapping.class).value();
    }
}
