package com.turisco.learning.application.port.out;

import com.turisco.learning.application.model.ReportFormat;
import com.turisco.learning.domain.model.Animal;

import java.util.List;

/**
 * Outbound port: turns a list of animals into a report file.
 */
public interface AnimalReportPort {

    byte[] generate(List<Animal> animals, ReportFormat format);
}
