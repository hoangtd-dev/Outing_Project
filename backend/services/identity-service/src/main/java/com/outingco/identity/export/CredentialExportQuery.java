package com.outingco.identity.export;

import java.util.List;

/** Read-only query of non-deleted credentials for EX-03 (T16-4). Ordered by staff ID, then credential ID. */
public interface CredentialExportQuery {
    List<CredentialExportRow> findAll();
}
