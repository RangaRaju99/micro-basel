package com.baseltrack.service.impl;
import com.baseltrack.dto.request.BankRequest;import com.baseltrack.dto.response.*;import com.baseltrack.entity.Bank;import com.baseltrack.exception.*;import com.baseltrack.mapper.IdentityMapper;import com.baseltrack.repository.BankRepository;import com.baseltrack.service.*;import org.springframework.data.domain.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
/**
 * Implements bank business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class BankServiceImpl implements BankService{private final BankRepository banks;private final AuditService audit;private final IdentityMapper identityMapper;public BankServiceImpl(BankRepository b,AuditService a,IdentityMapper identityMapper){banks=b;audit=a;this.identityMapper=identityMapper;}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('BANK_READ')")public PageResponse<BankResponse> list(String status,int page,int size,String sort,String direction){if(!Set.of("code","name","country","status","createdAt").contains(sort))throw new InvalidRequestException("Unsupported sort field");String field="createdAt".equals(sort)?"created_at":sort;Sort o="DESC".equalsIgnoreCase(direction)?Sort.by(field).descending():Sort.by(field).ascending();Page<Bank> result=banks.findAll(PageRequest.of(page,size,o));if(status!=null)result=new org.springframework.data.domain.PageImpl<>(result.getContent().stream().filter(b->status.equals(b.getStatus())).toList(),PageRequest.of(page,size,o),result.getTotalElements());return new PageResponse<>(result.map(identityMapper::bank).getContent(),result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages(),result.isFirst(),result.isLast());}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('BANK_READ')")public BankResponse get(Long id){return identityMapper.bank(banks.findById(id).orElseThrow());}
 @Override @PreAuthorize("hasAuthority('BANK_CREATE')")public BankResponse create(BankRequest x,String trace){if(banks.findByCode(x.bankCode()).isPresent())throw new DuplicateResourceException("Bank code already exists");if(!Set.of("ACTIVE","INACTIVE").contains(x.status()))throw new InvalidRequestException("Invalid bank status");Bank b=new Bank();b.setCode(x.bankCode());b.setName(x.bankName());b.setCountry(x.country());b.setStatus(x.status());b=banks.save(b);audit.record(null,"BANK_CREATED","BANK",b.getId().toString(),trace);return identityMapper.bank(b);}
 @Override @PreAuthorize("hasAuthority('BANK_UPDATE')")public BankResponse update(Long id,BankRequest x,String trace){Bank b=banks.findById(id).orElseThrow();if(!b.getCode().equals(x.bankCode())&&banks.findByCode(x.bankCode()).isPresent())throw new DuplicateResourceException("Bank code already exists");if(!Set.of("ACTIVE","INACTIVE").contains(x.status()))throw new InvalidRequestException("Invalid bank status");b.setCode(x.bankCode());b.setName(x.bankName());b.setCountry(x.country());b.setStatus(x.status());b=banks.save(b);audit.record(null,"BANK_UPDATED","BANK",id.toString(),trace);return identityMapper.bank(b);}
}
