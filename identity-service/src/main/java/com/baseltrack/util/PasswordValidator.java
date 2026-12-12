package com.baseltrack.util;
import com.baseltrack.entity.PasswordPolicy; import com.baseltrack.exception.InvalidPasswordException;
public final class PasswordValidator {
 private PasswordValidator(){}
 public static void validate(String password,PasswordPolicy policy){
  if(password==null||password.length()<policy.getMinimumLength()||password.length()>policy.getMaximumLength())throw new InvalidPasswordException("Password length does not satisfy the configured policy");
  if(policy.isRequireUppercase()&&!password.matches(".*[A-Z].*"))throw new InvalidPasswordException("Password must contain an uppercase letter");
  if(policy.isRequireLowercase()&&!password.matches(".*[a-z].*"))throw new InvalidPasswordException("Password must contain a lowercase letter");
  if(policy.isRequireDigit()&&!password.matches(".*\\d.*"))throw new InvalidPasswordException("Password must contain a digit");
  if(policy.isRequireSpecial()&&!password.matches(".*[^A-Za-z0-9].*"))throw new InvalidPasswordException("Password must contain a special character");
 }
}
