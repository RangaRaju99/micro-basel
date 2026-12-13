package com.baseltrack.client;
import com.baseltrack.exception.DownstreamServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FeignErrorDecoder implements ErrorDecoder {
    private static final Logger log = LoggerFactory.getLogger(FeignErrorDecoder.class);

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        log.warn("DOWNSTREAM_FAILURE operation={} status={}", methodKey, status);
        if (status == 404) {
            return new DownstreamServiceException("Required downstream resource was not found", status);
        }
        if (status == 409) {
            return new DownstreamServiceException("Downstream operation conflicts with existing data", status);
        }
        if (status >= 500) {
            return new DownstreamServiceException("Downstream service is unavailable", status);
        }
        return new DownstreamServiceException("Downstream request failed", status);
    }
}
