package com.outingco.common.exception;

/** A business rule blocks the action (e.g. XF-03 delete blocked while referenced). Message must be specific. */
public class BusinessRuleException extends ApplicationException {

    public BusinessRuleException(String message) {
        super(ErrorCode.BUSINESS_RULE_VIOLATION, message);
    }
}
