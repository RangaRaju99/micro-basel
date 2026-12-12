package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
public record RoleRequest(@NotBlank @Size(max=100) String roleName,
 @Size(max=500) String roleDescription,
 @NotEmpty List<@NotBlank String> permissions) {}
