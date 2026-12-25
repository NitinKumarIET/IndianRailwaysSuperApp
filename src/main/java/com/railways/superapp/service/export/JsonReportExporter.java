package com.railways.superapp.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.railways.superapp.model.TrainBoardingReport;

import java.io.File;
import java.io.IOException;

/**
 * Serializes rich domain reports and snapshots to JSON.
 */
public class JsonReportExporter {

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static void exportBoardingReport(File file, TrainBoardingReport report) throws IOException {
        mapper.writeValue(file, report);
    }
}
