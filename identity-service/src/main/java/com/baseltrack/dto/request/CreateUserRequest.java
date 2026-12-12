package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
public record CreateUserRequest(@NotBlank @Size(max=100) String username,
 @NotBlank @Size(max=100) String firstName, @NotBlank @Size(max=100) String lastName,
 @NotBlank @Email String email, @Size(max=30) String mobileNumber,
 @NotNull @Positive Long roleId, @NotEmpty List<@NotNull @Positive Long> bankIds,
 @NotBlank String status) {}
