package com.turisco.learning.adapter.out.report;

import com.turisco.learning.application.model.ReportFormat;
import com.turisco.learning.application.port.out.AnimalReportPort;
import com.turisco.learning.domain.model.Animal;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Outbound adapter: builds the animal report with JasperReports.
 */
@Component
class JasperAnimalReportAdapter implements AnimalReportPort {

    private static final String TEMPLATE = "reports/zoo_report.jasper";
    private static final String HEADER = "ZOO - ADMINISTRATION SYSTEM";

    @Override
    public byte[] generate(List<Animal> animals, ReportFormat format) {
        try {
            JasperPrint print = fill(animals);
            return format == ReportFormat.EXCEL ? toExcel(print) : JasperExportManager.exportReportToPdf(print);
        } catch (JRException | IOException e) {
            throw new ReportGenerationException("Could not generate the " + format + " report", e);
        }
    }

    private JasperPrint fill(List<Animal> animals) throws JRException, IOException {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("header", HEADER);
        JRDataSource dataSource = animals.isEmpty()
                ? new JREmptyDataSource()
                : new JRBeanCollectionDataSource(animals.stream().map(AnimalReportRow::new).toList());
        try (InputStream template = new org.springframework.core.io.ClassPathResource(TEMPLATE).getInputStream()) {
            JasperReport report = (JasperReport) JRLoader.loadObject(template);
            return JasperFillManager.fillReport(report, parameters, dataSource);
        }
    }

    private byte[] toExcel(JasperPrint print) throws JRException, IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(print));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
            SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
            configuration.setOnePagePerSheet(false);
            configuration.setDetectCellType(true);
            configuration.setRemoveEmptySpaceBetweenRows(true);
            exporter.setConfiguration(configuration);
            exporter.exportReport();
            return out.toByteArray();
        }
    }
}
