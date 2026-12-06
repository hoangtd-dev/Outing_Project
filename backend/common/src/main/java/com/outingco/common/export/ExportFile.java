package com.outingco.common.export;

/** One produced file of an export run (main file or linked file). */
public record ExportFile(String name, byte[] content, long rowCount) {
}
