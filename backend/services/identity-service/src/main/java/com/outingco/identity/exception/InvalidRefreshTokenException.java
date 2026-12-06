package com.outingco.identity.exception;

import com.outingco.common.exception.ApplicationException;
import com.outingco.common.exception.ErrorCode;

/** Refresh refused: the session is not usable any more (or never existed). The client must log in again. */
public class InvalidRefreshTokenException extends ApplicationException {

    public InvalidRefreshTokenException() {
        super(ErrorCode.UNAUTHENTICATED, null);
    }
}
