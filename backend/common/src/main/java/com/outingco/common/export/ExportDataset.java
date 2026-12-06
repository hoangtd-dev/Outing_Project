package com.outingco.common.export;

import com.outingco.common.security.Permission;
import java.util.List;
import java.util.Map;

/** A dataset produced by the owning service (A-366). Must never change data (EX-08). */
public interface ExportDataset {
    String code();

    /** Permissions required to run (all of them, e.g. EX-04 also needs Care information View, A-361). */
    List<Permission> requiredPermissions();

    /** Validate filters; throw a validation exception on invalid input (called synchronously at submit). */
    default void validate(Map<String, String> filters) {
    }

    ExportOutput produce(Map<String, String> filters);
}
