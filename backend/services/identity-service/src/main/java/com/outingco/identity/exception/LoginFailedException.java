package com.outingco.identity.exception;

import com.outingco.common.exception.ApplicationException;
import com.outingco.common.exception.ErrorCode;

/** UM-03.2 / AUTH-09: one generic result for every login failure. The real reason is only in the audit log. */
public class LoginFailedException extends ApplicationException {

    public LoginFailedException() {
        super(ErrorCode.LOGIN_FAILED, null);
    }
}
