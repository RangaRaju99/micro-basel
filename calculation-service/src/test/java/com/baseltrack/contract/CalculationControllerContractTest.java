package com.baseltrack.contract;

import com.baseltrack.controller.*;
import com.baseltrack.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CalculationControllerContractTest {
    private static final Set<Class<?>> CONTROLLERS = Set.of(
            CalculationExecutionController.class,
            CalculationResultController.class,
            CalculationLifecycleController.class,
            CalculationSummaryController.class,
            CalculationInputValidationController.class,
            CalculationHistoryController.class,
            CalculationComparisonController.class,
            CalculationDashboardController.class,
            CalculationExportController.class,
            CalculationStatisticsController.class,
            CalculationApprovalController.class,
            CalculationLockController.class,
            CalculationSnapshotController.class,
            CalculationDependencyController.class);

    private static final Set<String> EXPECTED = Set.of(
            "POST /api/calculations/rwa",
            "POST /api/calculations/capital",
            "POST /api/calculations/liquidity",
            "POST /api/calculations/leverage",
            "POST /api/calculations/execute",
            "GET /api/calculations/{calculationId}",
            "GET /api/calculations",
            "GET /api/calculations/{calculationId}/status",
            "POST /api/calculations/{calculationId}/recalculate",
            "POST /api/calculations/{calculationId}/cancel",
            "GET /api/calculations/rwa/summary",
            "GET /api/calculations/rwa/exposures",
            "GET /api/calculations/capital/summary",
            "GET /api/calculations/liquidity/summary",
            "GET /api/calculations/leverage/summary",
            "POST /api/calculations/validate-inputs",
            "GET /api/calculations/{calculationId}/audit",
            "POST /api/calculations/compare",
            "GET /api/calculations/dashboard",
            "POST /api/calculations/export",
            "GET /api/calculations/statistics",
            "GET /api/calculations/history",
            "GET /api/calculations/failed",
            "POST /api/calculations/{calculationId}/retry",
            "POST /api/calculations/{calculationId}/approve",
            "POST /api/calculations/{calculationId}/reject",
            "POST /api/calculations/{calculationId}/lock",
            "POST /api/calculations/{calculationId}/unlock",
            "POST /api/calculations/snapshot",
            "GET /api/calculations/snapshot/{snapshotId}",
            "GET /api/calculations/dependencies");

    private static final Set<Class<?>> SERVICES = Set.of(
            RwaCalculationService.class,
            CapitalCalculationService.class,
            LiquidityCalculationService.class,
            LeverageCalculationService.class,
            CalculationExecutionService.class,
            CalculationResultService.class,
            CalculationLifecycleService.class,
            CalculationSummaryService.class,
            CalculationInputValidationService.class,
            CalculationHistoryService.class,
            CalculationComparisonService.class,
            CalculationDashboardService.class,
            CalculationStatisticsService.class,
            CalculationFailedResultService.class,
            CalculationApprovalService.class,
            CalculationLockService.class,
            CalculationExportService.class,
            CalculationSnapshotService.class,
            CalculationDependencyService.class);

    @Test
    void allOriginalCalculationRoutesAreUniqueAndTyped() {
        Set<String> actual = new HashSet<>();
        for (Class<?> controller : CONTROLLERS) {
            for (Method method : controller.getDeclaredMethods()) {
                String httpMethod = httpMethod(method);
                if (httpMethod == null) {
                    continue;
                }
                assertTrue(method.isAnnotationPresent(PreAuthorize.class), "Missing method authorization: " + method);
                String responseType = method.getGenericReturnType().getTypeName();
                assertTrue(responseType.contains("ApiResponse<"), "Missing typed API envelope: " + method);
                assertFalse(responseType.contains("<?>"), "Wildcard business response: " + method);
                assertFalse(responseType.contains("java.lang.Object"), "Object business response: " + method);
                assertFalse(responseType.contains("java.util.Map"), "Map business response: " + method);
                assertRequestBodiesAreTyped(method);
                for (String path : paths(method)) {
                    if (path.startsWith("/internal/")) {
                        continue;
                    }
                    assertTrue(actual.add(httpMethod + " " + path),
                            "Duplicate route " + httpMethod + " " + path);
                }
            }
        }
        assertEquals(EXPECTED, actual);
        assertEquals(31, actual.size());
    }

    @Test
    void calculationApprovalsRequireDedicatedPermission() {
        int guardedApprovals = 0;
        for (Method method : CalculationApprovalController.class.getDeclaredMethods()) {
            if (method.isAnnotationPresent(PostMapping.class)) {
                assertEquals("hasAuthority('CALCULATION_APPROVE')",
                        method.getAnnotation(PreAuthorize.class).value());
                guardedApprovals++;
            }
        }
        assertEquals(2, guardedApprovals);
    }

    @Test
    void businessServicesDoNotExposeGenericMapDispatchers() {
        for (Class<?> service : SERVICES) {
            for (Method method : service.getDeclaredMethods()) {
                assertFalse(List.of(method.getParameterTypes()).contains(java.util.Map.class),
                        "Generic request map in service method " + method);
                assertFalse(method.getGenericReturnType().getTypeName().contains("java.lang.Object"),
                        "Generic object response in service method " + method);
            }
        }
    }

    private static void assertRequestBodiesAreTyped(Method method) {
        for (var parameter : method.getParameters()) {
            if (parameter.isAnnotationPresent(RequestBody.class)) {
                Class<?> type = parameter.getType();
                assertNotEquals(Object.class, type);
                assertFalse(java.util.Map.class.isAssignableFrom(type));
            }
        }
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
