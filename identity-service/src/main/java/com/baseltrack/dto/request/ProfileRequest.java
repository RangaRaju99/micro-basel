package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ProfileRequest(@Size(max=100) String firstName, @Size(max=100) String lastName,
 @Email String email, @Size(max=30) String mobileNumber) {}
