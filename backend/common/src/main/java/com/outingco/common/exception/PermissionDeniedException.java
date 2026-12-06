package com.outingco.common.exception;

/** A-52: the user can view the record but lacks permission for the requested action. */
public class PermissionDeniedException extends ApplicationException {

    public PermissionDeniedException() {
        super(ErrorCode.PERMISSION_DENIED, null);
    }
}
