package com.baseltrack.client;
import com.baseltrack.exception.DownstreamServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
public class FeignErrorDecoder implements ErrorDecoder {
 private static final Logger log=LoggerFactory.getLogger(FeignErrorDecoder.class);
 @Override public Exception decode(String methodKey, Response response){
  int status=response.status();
  log.warn("DOWNSTREAM_FAILURE operation={} status={}", methodKey, status);
  if(status==404)return new DownstreamServiceException("Required downstream resource was not found");
  if(status==409)return new DownstreamServiceException("Downstream operation conflicts with existing data");
  if(status>=500)return new DownstreamServiceException("Downstream service is unavailable");
  return new DownstreamServiceException("Downstream request failed");
 }
}
