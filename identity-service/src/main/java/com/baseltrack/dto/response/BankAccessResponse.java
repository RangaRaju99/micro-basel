package com.baseltrack.dto.response;
import java.util.List;
public record BankAccessResponse(Long userId,List<BankResponse> banks) {}
