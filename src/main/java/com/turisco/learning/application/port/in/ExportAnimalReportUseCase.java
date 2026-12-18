package com.turisco.learning.application.port.in;

import com.turisco.learning.application.model.ReportFormat;

/**
 * Inbound port: exports a report with all animals.
 */
public interface ExportAnimalReportUseCase {

    byte[] export(ReportFormat format);
}
