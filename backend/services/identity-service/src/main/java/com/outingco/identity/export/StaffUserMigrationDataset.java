package com.outingco.identity.export;

import com.outingco.common.export.ExportDataset;
import com.outingco.common.export.ExportOutput;
import com.outingco.common.security.Permission;
import java.util.List;
import java.util.Map;

/** EX-07 staff users migration dataset (T16-9). Stub: pending implementation. */
public class StaffUserMigrationDataset implements ExportDataset {
    public static final String CODE = "migration-staff-users";
    public static final String FILE_NAME = "staff_users.csv";
    public static final Permission RUN = new Permission("Export", "Migration datasets", "Run");

    private final StaffUserExportQuery query;

    public StaffUserMigrationDataset(StaffUserExportQuery query) {
        this.query = query;
    }

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public List<Permission> requiredPermissions() {
        throw new UnsupportedOperationException("T16-9 not implemented");
    }

    @Override
    public ExportOutput produce(Map<String, String> filters) {
        throw new UnsupportedOperationException("T16-9 not implemented");
    }
}
