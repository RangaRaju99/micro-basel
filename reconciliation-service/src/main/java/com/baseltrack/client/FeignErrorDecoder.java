package com.baseltrack.client;
import com.baseltrack.exception.DownstreamServiceException;
import feign.Response; import feign.codec.ErrorDecoder;
/**
 * Integrates with feign error decoder service operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
public class FeignErrorDecoder implements ErrorDecoder {
 @Override public Exception decode(String methodKey,Response response){int status=response.status();
  if(status==404)return new DownstreamServiceException("Required downstream resource was not found");if(status==409)return new DownstreamServiceException("Downstream operation conflicts with existing data");if(status>=500)return new DownstreamServiceException("Downstream service is unavailable");return new DownstreamServiceException("Downstream request failed");}
}
