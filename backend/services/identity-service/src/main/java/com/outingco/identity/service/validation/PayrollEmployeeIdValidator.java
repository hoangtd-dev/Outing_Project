package com.outingco.identity.service.validation;

/** T15-7 STUB (tester): A-336 staff Payroll employee ID rules (optional, <= 50 characters). */
public final class PayrollEmployeeIdValidator {

    public static final int MAX_LENGTH = 50;

    private PayrollEmployeeIdValidator() {
    }

    /** True when the value is absent or within {@link #MAX_LENGTH} characters. */
    public static boolean isValid(String payrollEmployeeId) {
        throw new UnsupportedOperationException("T15-7 not implemented");
    }
}
