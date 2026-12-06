package com.outingco.common.export;

import java.util.List;

/** Result of a dataset run. rowCount = total data rows over all files (audit). */
public record ExportOutput(List<ExportFile> files, long rowCount) {
}
