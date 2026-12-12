package com.baseltrack.service;
import com.baseltrack.dto.request.ProfileRequest; import com.baseltrack.dto.response.ProfileResponse;
public interface ProfileService {ProfileResponse get();ProfileResponse update(ProfileRequest request,String traceId);}
