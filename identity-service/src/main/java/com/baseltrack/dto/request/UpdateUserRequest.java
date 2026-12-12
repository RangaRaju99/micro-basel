package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
public record UpdateUserRequest(@Size(max=100) String firstName, @Size(max=100) String lastName,
 @Email String email, @Size(max=30) String mobileNumber, @Positive Long roleId,
 List<@NotNull @Positive Long> bankIds, @Size(max=30) String status) {}
