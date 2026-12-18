package com.baseltrack.mapper;

import com.baseltrack.dto.response.BankResponse;
import com.baseltrack.dto.response.AccessCodeMetadataResponse;
import com.baseltrack.dto.response.PasswordPolicyResponse;
import com.baseltrack.dto.response.SessionResponse;
import com.baseltrack.dto.response.UserResponse;
import com.baseltrack.entity.Bank;
import com.baseltrack.entity.UserAccessCode;
import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.entity.User;
import com.baseltrack.entity.UserSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Maps identity data between application representations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface IdentityMapper {
    AccessCodeMetadataResponse accessCodeMetadata(UserAccessCode accessCode);

    @Mapping(target = "userId", source = "id")
    UserResponse user(User user);

    @Mapping(target = "bankId", source = "id")
    @Mapping(target = "bankCode", source = "code")
    @Mapping(target = "bankName", source = "name")
    BankResponse bank(Bank bank);

    SessionResponse session(UserSession session);

    @Mapping(target = "minLength", source = "minimumLength")
    @Mapping(target = "maxLength", source = "maximumLength")
    @Mapping(target = "passwordExpiryDays", source = "expiryDays")
    @Mapping(target = "complexityRules", source = ".")
    PasswordPolicyResponse policy(PasswordPolicy policy);

    @Mapping(target = "uppercase", source = "requireUppercase")
    @Mapping(target = "lowercase", source = "requireLowercase")
    @Mapping(target = "digit", source = "requireDigit")
    @Mapping(target = "special", source = "requireSpecial")
    PasswordPolicyResponse.ComplexityRules complexityRules(PasswordPolicy policy);
}
