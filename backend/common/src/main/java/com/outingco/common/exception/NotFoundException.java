package com.outingco.common.exception;

/**
 * GEN-06 / A-41: thrown when the record does not exist, is soft deleted, OR the user may not view it.
 * The message is intentionally generic so the response never reveals whether the record exists.
 */
public class NotFoundException extends ApplicationException {

    public NotFoundException() {
        super(ErrorCode.NOT_FOUND, null);
    }
}
