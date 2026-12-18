package com.baseltrack.service.impl;
import com.baseltrack.entity.*; import com.baseltrack.repository.*; import com.baseltrack.security.AuthorizationContext; import com.baseltrack.service.AuthorizationContextService; import org.springframework.stereotype.Service;
import java.util.*;
/**
 * Implements authorization context business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service public class AuthorizationContextServiceImpl implements AuthorizationContextService {
 private final UserRoleRepository userRoles; private final RoleRepository roles; private final RolePermissionRepository rolePermissions; private final PermissionRepository permissions; private final UserBankAccessRepository bankAccess; private final BankRepository banks;
 public AuthorizationContextServiceImpl(UserRoleRepository ur,RoleRepository r,RolePermissionRepository rp,PermissionRepository p,UserBankAccessRepository ba,BankRepository b){userRoles=ur;roles=r;rolePermissions=rp;permissions=p;bankAccess=ba;banks=b;}
 @Override public AuthorizationContext forUser(Long userId){
  List<UserRole> assignments=userRoles.findByUserId(userId); if(assignments.isEmpty())return new AuthorizationContext("",List.of(),List.of());
  Role role=roles.findById(assignments.get(0).getRoleId()).orElseThrow(); List<String> permissionCodes=rolePermissions.findByRoleId(role.getId()).stream().flatMap(x->permissions.findById(x.getPermissionId()).stream()).filter(permission->"ACTIVE".equals(permission.getStatus())).map(Permission::getCode).filter(x->!x.isBlank()).toList();
  List<String> bankIds=bankAccess.findByUserId(userId).stream().filter(x->"ACTIVE".equals(x.getStatus())).map(x->banks.findById(x.getBankId()).filter(b->"ACTIVE".equals(b.getStatus())).map(b->String.valueOf(b.getId())).orElse(null)).filter(Objects::nonNull).toList();
  return new AuthorizationContext(role.getName(),permissionCodes,bankIds);
 }
}
