package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdentityEmployeeEligibilityProviderTest {
    @Mock IdentityEmployeeEligibilityClient client;

    @Test
    void acceptsEligibleEmployee() {
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse data =
                new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP1009", "Senior Manager", "Eligible");
        when(client.check(org.mockito.ArgumentMatchers.any())).thenReturn(
                new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", data, null, 200, null, null, null));

        IdentityEmployeeEligibilityProvider provider = new IdentityEmployeeEligibilityProvider(client);
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider.check("EMP1009", 1L, "Senior Manager", "QUERY_UPDATE", "Query coordination");

        assertTrue(result.eligible());
    }

    @Test
    void blocksUnavailableIdentityProvider() {
        when(client.check(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new RuntimeException("Identity unavailable"));

        IdentityEmployeeEligibilityProvider provider = new IdentityEmployeeEligibilityProvider(client);
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider.check("EMP1009", 1L, "Senior Manager", "QUERY_UPDATE", "Query coordination");

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("UNAVAILABLE"));
    }

    @Test
    void rejectsIncompleteRequest() {
        IdentityEmployeeEligibilityProvider provider = new IdentityEmployeeEligibilityProvider(client);
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider.check(null, null, null, null, null);

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("INCOMPLETE"));
    }
}
