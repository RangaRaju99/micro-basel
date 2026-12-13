package com.baseltrack.service.impl;

import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
import com.baseltrack.entity.*; import com.baseltrack.exception.*; import com.baseltrack.mapper.IdentityMapper; import com.baseltrack.repository.*;
import com.baseltrack.security.*; import com.baseltrack.service.*; import com.baseltrack.util.*;
import org.slf4j.Logger; import org.slf4j.LoggerFactory; import org.springframework.beans.factory.annotation.Value; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI; import java.security.SecureRandom; import java.time.*; import java.util.*;

@Service public class AuthServiceImpl implements AuthService {
 private static final Logger log=LoggerFactory.getLogger(AuthServiceImpl.class);
 private static final SecureRandom SECURE_RANDOM=new SecureRandom();
 private final UserRepository users; private final PasswordPolicyRepository policies; private final PasswordHistoryRepository history;
 private final UserSessionRepository sessions; private final RefreshTokenRepository refreshTokens; private final PasswordResetTokenRepository resetTokens;
 private final AuthorizationContextService authorization; private final JwtTokenService jwt; private final PasswordEncoder encoder;
 private final AuthenticationAttemptService attempts; private final AuditService audit;
 private final EmailService emailService; private final String passwordResetUrl;
 private final long refreshExpirationMs; private final long resetExpirationMs; private final long sessionLifetimeMs;
 public AuthServiceImpl(UserRepository users,PasswordPolicyRepository policies,PasswordHistoryRepository history,UserSessionRepository sessions,RefreshTokenRepository refreshTokens,PasswordResetTokenRepository resetTokens,AuthorizationContextService authorization,JwtTokenService jwt,PasswordEncoder encoder,AuthenticationAttemptService attempts,AuditService audit,EmailService emailService,@Value("${password-reset.url:}")String passwordResetUrl,@Value("${jwt.refresh-token-expiration-ms:604800000}")long refreshExpirationMs,@Value("${password-reset.expiration-ms:900000}")long resetExpirationMs,@Value("${session.absolute-lifetime-ms:28800000}")long sessionLifetimeMs){this.users=users;this.policies=policies;this.history=history;this.sessions=sessions;this.refreshTokens=refreshTokens;this.resetTokens=resetTokens;this.authorization=authorization;this.jwt=jwt;this.encoder=encoder;this.attempts=attempts;this.audit=audit;this.emailService=emailService;this.passwordResetUrl=passwordResetUrl;this.refreshExpirationMs=refreshExpirationMs;this.resetExpirationMs=resetExpirationMs;this.sessionLifetimeMs=sessionLifetimeMs;}

 @Override @Transactional public LoginResponse login(LoginRequest request,String traceId){
  User user=users.findByUsername(request.username()).orElseThrow(()->new InvalidCredentialsException("Invalid username or password"));
  if(!encoder.matches(request.password(),user.getPasswordHash())){attempts.failed(user);throw new InvalidCredentialsException("Invalid username or password");}
  if(user.isAccountLocked()||"LOCKED".equals(user.getStatus()))throw new AccountLockedException("Account is locked");
  if(!"ACTIVE".equals(user.getStatus()))throw new AccountDisabledException("Account is disabled");
  PasswordPolicy policy=policies.findById(1L).orElseThrow(); if(user.getPasswordExpiresAt()!=null&&user.getPasswordExpiresAt().isBefore(Instant.now()))throw new InvalidPasswordException("Password has expired");
  attempts.succeeded(user); AuthorizationContext context=authorization.forUser(user.getId()); Instant now=Instant.now(); UUID sessionId=UUID.randomUUID();
  UserSession session=new UserSession();session.setSessionId(sessionId);session.setUserId(user.getId());session.setExpiresAt(now.plusMillis(sessionLifetimeMs));session.setRefreshTokenHash(null);sessions.save(session);
  String refresh=UUID.randomUUID()+UUID.randomUUID().toString();String hash=TokenHasher.sha256(refresh);RefreshToken token=new RefreshToken();token.setTokenHash(hash);token.setSessionId(sessionId);token.setUserId(user.getId());token.setExpiresAt(now.plusMillis(refreshExpirationMs));refreshTokens.save(token);session.setRefreshTokenHash(hash);sessions.save(session);
  String access=jwt.createAccessToken(String.valueOf(user.getId()),user.getUsername(),List.of(context.role()),context.permissions(),context.bankIds(),sessionId.toString());
  audit.record(user.getId(),"LOGIN_SUCCESS","USER",String.valueOf(user.getId()),traceId);
  return new LoginResponse(access,refresh,user.getId(),user.getUsername(),context.role(),context.bankIds(),now);
 }

 @Override @Transactional public MessageResponse logout(UUID sessionId,String traceId){
  UserSession session=sessions.findBySessionId(sessionId).orElseThrow(()->new ResourceNotFoundException("Session not found"));GatewayPrincipal principal=principal();if(!session.getUserId().toString().equals(principal.userId()))throw new BankAccessDeniedException("Session does not belong to the authenticated user");
  Instant now=Instant.now();session.setStatus("LOGGED_OUT");session.setLogoutAt(now);sessions.save(session);refreshTokens.findBySessionId(sessionId).forEach(t->{t.setRevokedAt(now);refreshTokens.save(t);});audit.record(Long.valueOf(principal.userId()),"LOGOUT","SESSION",sessionId.toString(),traceId);return new MessageResponse("Logout completed",now);
 }

 @Override @Transactional(noRollbackFor=InvalidRefreshTokenException.class) public TokenResponse refresh(RefreshTokenRequest request,String traceId){
  String hash=TokenHasher.sha256(request.refreshToken());RefreshToken old=refreshTokens.findByTokenHash(hash).orElseThrow(()->new InvalidRefreshTokenException("Refresh token is invalid"));
  if(old.getRevokedAt()!=null||old.getExpiresAt().isBefore(Instant.now())){revokeFamily(old.getSessionId());throw new InvalidRefreshTokenException("Refresh token is expired or revoked");}
  UserSession session=sessions.findBySessionId(old.getSessionId()).orElseThrow(()->new SessionExpiredException("Session not found"));if(!"ACTIVE".equals(session.getStatus())||session.getExpiresAt().isBefore(Instant.now()))throw new SessionExpiredException("Session is expired");
  User user=users.findById(old.getUserId()).orElseThrow();if(!"ACTIVE".equals(user.getStatus())||user.isAccountLocked())throw new AccountDisabledException("Account is not active");
  AuthorizationContext context=authorization.forUser(user.getId());Instant now=Instant.now();String replacement=UUID.randomUUID()+UUID.randomUUID().toString();String replacementHash=TokenHasher.sha256(replacement);old.setRevokedAt(now);old.setReplacedByHash(replacementHash);refreshTokens.save(old);
  RefreshToken next=new RefreshToken();next.setTokenHash(replacementHash);next.setSessionId(session.getSessionId());next.setUserId(user.getId());next.setExpiresAt(now.plusMillis(refreshExpirationMs));refreshTokens.save(next);session.setRefreshTokenHash(replacementHash);sessions.save(session);
  String access=jwt.createAccessToken(String.valueOf(user.getId()),user.getUsername(),List.of(context.role()),context.permissions(),context.bankIds(),session.getSessionId().toString());audit.record(user.getId(),"TOKEN_REFRESHED","SESSION",session.getSessionId().toString(),traceId);return new TokenResponse(access,replacement);
 }

 @Override public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request,String traceId){
  if(!emailService.isEnabled())throw new ServiceUnavailableException("Password reset delivery is unavailable");
  URI resetUri=validatedResetUri();
  User user=users.findByUsername(request.username()).filter(u->u.getEmail().equalsIgnoreCase(request.email())).orElse(null);
  if(user==null)return new ForgotPasswordResponse(null,null);
  List<PasswordResetToken> previousTokens=resetTokens.findByUserIdAndConsumedAtIsNull(user.getId());
  String raw=secureResetToken();Instant expiry=Instant.now().plusMillis(resetExpirationMs);PasswordResetToken token=new PasswordResetToken();token.setTokenHash(TokenHasher.sha256(raw));token.setUserId(user.getId());token.setExpiresAt(expiry);resetTokens.save(token);
  previousTokens.forEach(t->{t.setConsumedAt(Instant.now());resetTokens.save(t);});audit.record(user.getId(),"PASSWORD_RESET_REQUESTED","USER",String.valueOf(user.getId()),traceId);
  String resetLink=UriComponentsBuilder.fromUri(resetUri).queryParam("token",raw).build().encode().toUriString();
  try{emailService.sendEmail(user.getEmail(),"BaselTrack password reset","Use this one-time link to reset your password. It expires at "+expiry+".\n"+resetLink);}
  catch(EmailDeliveryException|EmailConfigurationException|EmailServiceDisabledException|InvalidRequestException failure){token.setConsumedAt(Instant.now());resetTokens.save(token);log.warn("Password reset email was not submitted; traceId={} category={}",traceId,failure.getClass().getSimpleName());}
  return new ForgotPasswordResponse(null,null);
 }

 @Override @Transactional(readOnly=true) public ResetTokenResponse validateResetToken(ResetTokenRequest request,String traceId){PasswordResetToken token=resetToken(request.token());return new ResetTokenResponse(true,token.getExpiresAt());}

 @Override @Transactional public MessageResponse resetPassword(ResetPasswordRequest request,String traceId){
  if(!request.newPassword().equals(request.confirmPassword()))throw new InvalidPasswordException("Password confirmation does not match");
  PasswordResetToken reset=resetToken(request.token());User user=users.findById(reset.getUserId()).orElseThrow();if(!"ACTIVE".equals(user.getStatus()))throw new AccountDisabledException("Account is not active");PasswordPolicy policy=policies.findById(1L).orElseThrow();PasswordValidator.validate(request.newPassword(),policy);validateHistory(user,request.newPassword(),policy);
  String encodedPassword=encoder.encode(request.newPassword());user.setPasswordHash(encodedPassword);user.setPasswordChangedAt(Instant.now());user.setPasswordExpiresAt(Instant.now().plus(Duration.ofDays(policy.getExpiryDays())));users.save(user);history.save(passwordHistory(user,encodedPassword));reset.setConsumedAt(Instant.now());resetTokens.save(reset);revokeSessions(user.getId());audit.record(user.getId(),"PASSWORD_RESET","USER",String.valueOf(user.getId()),traceId);return new MessageResponse("Password reset completed",Instant.now());
 }

 @Override @Transactional public MessageResponse changePassword(ChangePasswordRequest request,String traceId){
  GatewayPrincipal principal=principal();User user=users.findById(Long.valueOf(principal.userId())).orElseThrow();if(!encoder.matches(request.oldPassword(),user.getPasswordHash()))throw new InvalidPasswordException("Old password is invalid");if(!request.newPassword().equals(request.confirmPassword()))throw new InvalidPasswordException("Password confirmation does not match");PasswordPolicy policy=policies.findById(1L).orElseThrow();PasswordValidator.validate(request.newPassword(),policy);validateHistory(user,request.newPassword(),policy);
  String encoded=encoder.encode(request.newPassword());user.setPasswordHash(encoded);user.setPasswordChangedAt(Instant.now());user.setPasswordExpiresAt(Instant.now().plus(Duration.ofDays(policy.getExpiryDays())));users.save(user);history.save(passwordHistory(user,encoded));revokeSessions(user.getId());audit.record(user.getId(),"PASSWORD_CHANGED","USER",String.valueOf(user.getId()),traceId);return new MessageResponse("Password changed successfully",Instant.now());
 }

 private PasswordResetToken resetToken(String raw){PasswordResetToken token=resetTokens.findByTokenHash(TokenHasher.sha256(raw)).orElseThrow(()->new InvalidResetTokenException("Reset token is invalid"));if(token.getConsumedAt()!=null)throw new InvalidResetTokenException("Reset token has already been used");if(token.getExpiresAt().isBefore(Instant.now()))throw new InvalidResetTokenException("Reset token has expired");return token;}
 private URI validatedResetUri(){try{URI uri=URI.create(passwordResetUrl);if(!("https".equalsIgnoreCase(uri.getScheme())||"http".equalsIgnoreCase(uri.getScheme()))||uri.getHost()==null||uri.getUserInfo()!=null)throw new IllegalArgumentException();return uri;}catch(IllegalArgumentException failure){throw new EmailConfigurationException("Password reset URL is not configured correctly");}}
 private static String secureResetToken(){byte[] bytes=new byte[32];SECURE_RANDOM.nextBytes(bytes);return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);}
 private void validateHistory(User user,String password,PasswordPolicy policy){history.findByUserIdOrderByChangedAtDesc(user.getId()).stream().limit(policy.getHistoryCount()).forEach(h->{if(encoder.matches(password,h.getPasswordHash()))throw new PasswordPolicyViolationException("Password was used recently");});}
 private PasswordHistory passwordHistory(User user,String encoded){PasswordHistory h=new PasswordHistory();h.setUserId(user.getId());h.setPasswordHash(encoded);return h;}
 private void revokeSessions(Long userId){Instant now=Instant.now();sessions.findByUserId(userId).forEach(s->{if("ACTIVE".equals(s.getStatus())){s.setStatus("REVOKED");s.setRevokedAt(now);sessions.save(s);}refreshTokens.findBySessionId(s.getSessionId()).forEach(t->{t.setRevokedAt(now);refreshTokens.save(t);});});}
 private void revokeFamily(UUID sessionId){
  Instant now=Instant.now();
  sessions.findBySessionId(sessionId).ifPresent(session->{
   if("ACTIVE".equals(session.getStatus())){session.setStatus("REVOKED");session.setRevokedAt(now);sessions.save(session);}
  });
  refreshTokens.findBySessionId(sessionId).forEach(t->{t.setRevokedAt(now);refreshTokens.save(t);});
 }
 private GatewayPrincipal principal(){var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();if(auth==null||!(auth.getPrincipal()instanceof GatewayPrincipal p))throw new InvalidCredentialsException("Authenticated principal is unavailable");return p;}
}
