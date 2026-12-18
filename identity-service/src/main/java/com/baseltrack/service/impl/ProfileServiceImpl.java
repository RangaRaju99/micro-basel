package com.baseltrack.service.impl;
import com.baseltrack.dto.request.ProfileRequest;import com.baseltrack.dto.response.ProfileResponse;import com.baseltrack.entity.*;import com.baseltrack.exception.*;import com.baseltrack.repository.*;import com.baseltrack.security.GatewayPrincipal;import com.baseltrack.service.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
/**
 * Implements profile business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class ProfileServiceImpl implements ProfileService{private final UserRepository users;private final UserProfileRepository profiles;private final AuditService audit;public ProfileServiceImpl(UserRepository u,UserProfileRepository p,AuditService a){users=u;profiles=p;audit=a;}
 @Override @Transactional(readOnly=true)@PreAuthorize("isAuthenticated()")public ProfileResponse get(){User u=current();return new ProfileResponse(u.getId(),u.getUsername(),u.getFirstName(),u.getLastName(),u.getEmail(),u.getMobileNumber());}
 @Override @PreAuthorize("isAuthenticated()")public ProfileResponse update(ProfileRequest r,String trace){User u=current();if(r.email()!=null&&!r.email().equalsIgnoreCase(u.getEmail())&&users.existsByEmail(r.email()))throw new DuplicateResourceException("Email already exists");if(r.firstName()!=null)u.setFirstName(r.firstName());if(r.lastName()!=null)u.setLastName(r.lastName());if(r.email()!=null)u.setEmail(r.email());if(r.mobileNumber()!=null)u.setMobileNumber(r.mobileNumber());users.save(u);UserProfile p=profiles.findByUserId(u.getId()).orElseGet(()->{UserProfile x=new UserProfile();x.setUserId(u.getId());return x;});p.setDisplayName(u.getFirstName()+" "+u.getLastName());profiles.save(p);audit.record(u.getId(),"PROFILE_UPDATED","USER",u.getId().toString(),trace);return get();}
 private User current(){var auth=SecurityContextHolder.getContext().getAuthentication();if(auth==null||!(auth.getPrincipal()instanceof GatewayPrincipal p))throw new InvalidCredentialsException("Authenticated principal is unavailable");return users.findById(Long.valueOf(p.userId())).orElseThrow();}
}
