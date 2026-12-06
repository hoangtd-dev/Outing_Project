package com.outingco.identity.export;

import java.util.List;

/** Read-only query of staff users for EX-07 (T16-9). Ordered by ID; inactive included; deleted only on request. */
public interface StaffUserExportQuery {
    List<StaffUserExportRow> findAll(boolean includeDeleted);
}
