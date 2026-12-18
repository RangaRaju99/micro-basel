package com.baseltrack.service.impl;
import com.baseltrack.dto.request.BankAccessRequest;import com.baseltrack.dto.response.*;import com.baseltrack.entity.*;import com.baseltrack.exception.*;import com.baseltrack.mapper.IdentityMapper;import com.baseltrack.repository.*;import com.baseltrack.service.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import com.baseltrack.security.GatewayPrincipal;
import java.util.*;
/**
 * Implements bank access business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class BankAccessServiceImpl implements BankAccessService{private final UserRepository users;private final BankRepository banks;private final UserBankAccessRepository access;private final UserSessionRepository sessions;private final RefreshTokenRepository refreshTokens;private final AuditService audit;private final IdentityMapper identityMapper;public BankAccessServiceImpl(UserRepository u,BankRepository b,UserBankAccessRepository a,UserSessionRepository s,RefreshTokenRepository r,AuditService x,IdentityMapper identityMapper){users=u;banks=b;access=a;sessions=s;refreshTokens=r;audit=x;this.identityMapper=identityMapper;}
 @Override @PreAuthorize("hasAuthority('BANK_ACCESS_UPDATE')")public BankAccessResponse assign(Long uid,BankAccessRequest r,String trace){users.findById(uid).orElseThrow();assertBanks(r.bankIds());for(Long id:r.bankIds())if(!access.existsByUserIdAndBankId(uid,id))save(uid,id);revokeSessions(uid);audit.record(null,"BANK_ACCESS_ASSIGNED","USER",uid.toString(),trace);return get(uid);}
 @Override @PreAuthorize("hasAuthority('BANK_ACCESS_UPDATE')")public BankAccessResponse replace(Long uid,BankAccessRequest r,String trace){users.findById(uid).orElseThrow();assertBanks(r.bankIds());access.deleteByUserId(uid);for(Long id:r.bankIds())save(uid,id);revokeSessions(uid);audit.record(null,"BANK_ACCESS_REPLACED","USER",uid.toString(),trace);return get(uid);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('BANK_ACCESS_READ')")public BankAccessResponse get(Long uid){users.findById(uid).orElseThrow();List<BankResponse> result=access.findByUserId(uid).stream().filter(a->"ACTIVE".equals(a.getStatus())).map(a->banks.findById(a.getBankId()).filter(b->"ACTIVE".equals(b.getStatus())).map(identityMapper::bank).orElse(null)).filter(Objects::nonNull).toList();return new BankAccessResponse(uid,result);}
 private void save(Long uid,Long bid){banks.findById(bid).filter(b->"ACTIVE".equals(b.getStatus())).orElseThrow(()->new ResourceNotFoundException("Active bank not found"));UserBankAccess a=new UserBankAccess();a.setUserId(uid);a.setBankId(bid);access.save(a);}
 private void revokeSessions(Long uid){java.time.Instant now=java.time.Instant.now();sessions.findByUserId(uid).forEach(s->{if("ACTIVE".equals(s.getStatus())){s.setStatus("REVOKED");s.setRevokedAt(now);sessions.save(s);}refreshTokens.findBySessionId(s.getSessionId()).forEach(t->{t.setRevokedAt(now);refreshTokens.save(t);});});}
 private static void assertBanks(List<Long> requested){var auth=SecurityContextHolder.getContext().getAuthentication();if(auth==null||!(auth.getPrincipal()instanceof GatewayPrincipal p))throw new InvalidCredentialsException("Authenticated principal is unavailable");if(p.roles().contains("ADMIN"))return;Set<String> allowed=new HashSet<>(p.bankIds());if(requested.stream().anyMatch(id->!allowed.contains(id.toString())))throw new BankAccessDeniedException("Requested bank is not authorized");}
}
