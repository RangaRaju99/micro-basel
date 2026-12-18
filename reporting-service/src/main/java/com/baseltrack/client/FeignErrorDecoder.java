package com.baseltrack.client;
import com.baseltrack.exception.DownstreamServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;

/**
 * Integrates with feign error decoder service operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
public class FeignErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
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
