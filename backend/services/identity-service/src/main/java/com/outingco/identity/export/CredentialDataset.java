package com.outingco.identity.export;

import com.outingco.common.export.ExportDataset;
import com.outingco.common.export.ExportOutput;
import com.outingco.common.security.Permission;
import java.util.List;
import java.util.Map;

/** EX-03 credential dataset (T16-4). Stub: pending implementation. */
public class CredentialDataset implements ExportDataset {
    public static final String CODE = "credentials";
    public static final String FILE_NAME = "credentials.csv";
    public static final Permission RUN = new Permission("Export", "Credential dataset", "Run");

    private final CredentialExportQuery query;

    public CredentialDataset(CredentialExportQuery query) {
        this.query = query;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public List<Permission> requiredPermissions() {
        throw new UnsupportedOperationException("T16-4 not implemented");
    }

    @Override
    public ExportOutput produce(Map<String, String> filters) {
        throw new UnsupportedOperationException("T16-4 not implemented");
    }
}
