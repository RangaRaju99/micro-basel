package com.baseltrack.service.impl;
import com.baseltrack.dto.response.UserDashboardResponse;import com.baseltrack.repository.*;import com.baseltrack.service.UserDashboardService;import com.baseltrack.security.GatewayPrincipal;import com.baseltrack.exception.BankAccessDeniedException;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
/**
 * Implements user dashboard business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service public class UserDashboardServiceImpl implements UserDashboardService{private final UserRepository users;private final UserBankAccessRepository access;public UserDashboardServiceImpl(UserRepository u,UserBankAccessRepository a){users=u;access=a;}@Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DASHBOARD_READ')")public UserDashboardResponse get(Long bankId){var auth=SecurityContextHolder.getContext().getAuthentication();if(auth!=null&&auth.getPrincipal()instanceof GatewayPrincipal p&&!p.roles().contains("ADMIN")&&bankId!=null&&!p.bankIds().contains(bankId.toString()))throw new BankAccessDeniedException("Requested bank is not authorized");if(bankId!=null){java.util.List<com.baseltrack.entity.User> scoped=access.findAll().stream().filter(a->a.getBankId().equals(bankId)).map(a->users.findById(a.getUserId())).flatMap(java.util.Optional::stream).toList();return new UserDashboardResponse(scoped.size(),scoped.stream().filter(u->"ACTIVE".equals(u.getStatus())).count(),scoped.stream().filter(u->"INACTIVE".equals(u.getStatus())||"DISABLED".equals(u.getStatus())).count(),scoped.stream().filter(com.baseltrack.entity.User::isAccountLocked).count());}return new UserDashboardResponse(users.count(),users.countByStatus("ACTIVE"),users.countByStatus("INACTIVE")+users.countByStatus("DISABLED"),users.countByAccountLocked(true));}}
