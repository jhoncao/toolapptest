package com.tansun;

import feign.FeignException;

public class FeignInvokeException extends FeignException {

    public FeignInvokeException(int status, String message) {
        super(status, message);
    }

    public FeignInvokeException(int status, String message, Throwable cause) {
        super(status, message, cause);
    }
}
