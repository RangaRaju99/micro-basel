package com.baseltrack.service.impl;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.entity.*;import com.baseltrack.exception.*;import com.baseltrack.mapper.IdentityMapper;import com.baseltrack.repository.*;import com.baseltrack.security.GatewayPrincipal;import com.baseltrack.service.*;import org.springframework.data.domain.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;import java.util.*;
/**
 * Implements session business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class SessionServiceImpl implements SessionService,InternalIdentityService{private final UserSessionRepository sessions;private final RefreshTokenRepository refresh;private final UserRepository users;private final AuditService audit;private final com.baseltrack.service.AuthorizationContextService authorization;private final IdentityMapper identityMapper;public SessionServiceImpl(UserSessionRepository s,RefreshTokenRepository r,UserRepository u,AuditService a,com.baseltrack.service.AuthorizationContextService authorization,IdentityMapper identityMapper){sessions=s;refresh=r;users=u;audit=a;this.authorization=authorization;this.identityMapper=identityMapper;}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('SESSION_READ')")public PageResponse<SessionResponse> list(Long uid,String status,int page,int size){GatewayPrincipal p=principal();if(!p.roles().contains("ADMIN")&&(uid==null||!p.userId().equals(uid.toString())))throw new BankAccessDeniedException("Session access is not authorized");List<UserSession> all=uid==null?sessions.findAll():sessions.findByUserId(uid);if(status!=null)all=all.stream().filter(s->status.equals(s.getStatus())).toList();int from=Math.min(page*size,all.size());int to=Math.min(from+size,all.size());List<UserSession> content=all.subList(from,to);int pages=(int)Math.ceil((double)all.size()/size);return new PageResponse<>(content.stream().map(identityMapper::session).toList(),page,size,all.size(),pages,page==0,page>=pages-1);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('SESSION_READ')")public SessionResponse get(UUID id){UserSession s=sessions.findBySessionId(id).orElseThrow();GatewayPrincipal p=principal();if(!p.roles().contains("ADMIN")&&!p.userId().equals(s.getUserId().toString()))throw new BankAccessDeniedException("Session access is not authorized");return identityMapper.session(s);}
 @Override @PreAuthorize("hasAuthority('SESSION_TERMINATE')")public void terminate(UUID id,String trace){UserSession s=sessions.findBySessionId(id).orElseThrow();GatewayPrincipal p=principal();if(!p.roles().contains("ADMIN")&&!p.userId().equals(s.getUserId().toString()))throw new BankAccessDeniedException("Session termination is not authorized");Instant now=Instant.now();s.setStatus("REVOKED");s.setRevokedAt(now);sessions.save(s);refresh.findBySessionId(id).forEach(t->{t.setRevokedAt(now);refresh.save(t);});audit.record(null,"SESSION_TERMINATED","SESSION",id.toString(),trace);}
 @Override @Transactional(readOnly=true)public com.baseltrack.dto.response.SessionValidationResponse sessionValid(UUID id,String userId){UserSession s=sessions.findBySessionId(id).orElse(null);if(s==null||!s.getUserId().toString().equals(userId)||!"ACTIVE".equals(s.getStatus())||s.getExpiresAt().isBefore(Instant.now()))return new com.baseltrack.dto.response.SessionValidationResponse(false,null,null,id,null,List.of(),List.of());User user=users.findById(s.getUserId()).orElse(null);if(user==null||!"ACTIVE".equals(user.getStatus())||user.isAccountLocked())return new com.baseltrack.dto.response.SessionValidationResponse(false,null,null,id,null,List.of(),List.of());com.baseltrack.security.AuthorizationContext context=authorization.forUser(user.getId());return new com.baseltrack.dto.response.SessionValidationResponse(true,user.getId(),user.getUsername(),id,context.role(),context.permissions(),context.bankIds());}
 @Override @Transactional(readOnly=true)
 public EmployeeEligibilityResponse employeeEligible(EmployeeEligibilityRequest request){
  User user=users.findByUsername(request.employeeId()).orElse(null);
  if(user==null)return blocked(request.employeeId(),null,"EMPLOYEE_NOT_FOUND");
  if(!"ACTIVE".equals(user.getStatus())||user.isAccountLocked())return blocked(request.employeeId(),null,"EMPLOYEE_INACTIVE");
  com.baseltrack.security.AuthorizationContext context=authorization.forUser(user.getId());
  if(request.requiredRole()!=null&&!request.requiredRole().isBlank()&&!request.requiredRole().equals(context.role()))
   return blocked(request.employeeId(),context.role(),"ROLE_NOT_ELIGIBLE");
  if(!context.permissions().contains(request.requiredPermission()))
   return blocked(request.employeeId(),context.role(),"PERMISSION_NOT_ELIGIBLE");
  if(!context.bankIds().contains(String.valueOf(request.bankId())))
   return blocked(request.employeeId(),context.role(),"BANK_NOT_ELIGIBLE");
  return new EmployeeEligibilityResponse(true,"ELIGIBLE",request.employeeId(),context.role(),"Employee is eligible for "+request.operation(),user.getId());
 }
 private static EmployeeEligibilityResponse blocked(String employeeId,String role,String reason){
  return new EmployeeEligibilityResponse(false,"BLOCKED",employeeId,role,reason,null);
 }
 private static GatewayPrincipal principal(){var auth=SecurityContextHolder.getContext().getAuthentication();if(auth==null||!(auth.getPrincipal()instanceof GatewayPrincipal p))throw new InvalidCredentialsException("Authenticated principal is unavailable");return p;}
}
