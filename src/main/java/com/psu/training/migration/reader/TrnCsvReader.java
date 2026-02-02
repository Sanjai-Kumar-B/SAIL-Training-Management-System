package com.psu.training.migration.reader;

import com.psu.training.migration.model.TrnRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV reader for FoxPro TRN data files.
 * 
 * Expected CSV format (28 columns matching TRN.xlsx):
 * MODEOFTRG,EMP,SPNO,PROGCODE,MTICODE,PROGNAME,FROMDT,TODT,DURATION,PLACE,
 * P_CODE,NOTE,RTRG,EMS,QMS,SAS,OSA,MONTH,GRD,SCT,OBC,STATUS,NAM,DES,DEP,
 * FDBACK_REC,EFF_SEND,EFF_RCVD
 */
@Component
@Slf4j
public class TrnCsvReader {

    /**
     * Read TRN records from CSV file.
     * 
     * @param filePath Path to CSV file
     * @return List of TrnRecord objects
     * @throws IOException If file reading fails
     */
    public List<TrnRecord> readCsv(String filePath) throws IOException {
        List<TrnRecord> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            // Skip header line
            String header = reader.readLine();
            if (header == null) {
                log.warn("CSV file is empty: {}", filePath);
                return records;
            }
            lineNumber++;

            // Read data lines
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue; // Skip empty lines
                }

                try {
                    TrnRecord record = parseCsvLine(line);
                    records.add(record);
                } catch (Exception e) {
                    log.error("Error parsing line {}: {}", lineNumber, e.getMessage());
                    // Continue processing other lines
                }
            }
        }

        log.info("Read {} TRN records from {}", records.size(), filePath);
        return records;
    }

    /**
     * Parse a single CSV line to TrnRecord.
     * 
     * Expected column order (28 columns):
     * 0:MODEOFTRG, 1:EMP, 2:SPNO, 3:PROGCODE, 4:MTICODE, 5:PROGNAME,
     * 6:FROMDT, 7:TODT, 8:DURATION, 9:PLACE, 10:P_CODE, 11:NOTE,
     * 12:RTRG, 13:EMS, 14:QMS, 15:SAS, 16:OSA, 17:MONTH, 18:GRD,
     * 19:SCT, 20:OBC, 21:STATUS, 22:NAM, 23:DES, 24:DEP,
     * 25:FDBACK_REC, 26:EFF_SEND, 27:EFF_RCVD
     */
    private TrnRecord parseCsvLine(String line) {
        String[] columns = line.split(",", -1); // -1 to preserve empty trailing fields

        if (columns.length < 28) {
            log.warn("Line has only {} columns, expected 28. Padding with empty values.", columns.length);
        }

        return TrnRecord.builder()
                .modeOfTrg(getColumn(columns, 0))
                .emp(getColumn(columns, 1))
                .spNo(getColumn(columns, 2))
                .progCode(getColumn(columns, 3))
                .mtiCode(getColumn(columns, 4))
                .progName(getColumn(columns, 5))
                .fromDt(getColumn(columns, 6))
                .toDt(getColumn(columns, 7))
                .duration(getColumn(columns, 8))
                .place(getColumn(columns, 9))
                .pCode(getColumn(columns, 10))
                .note(getColumn(columns, 11))
                .rtrg(getColumn(columns, 12))
                .ems(getColumn(columns, 13))
                .qms(getColumn(columns, 14))
                .sas(getColumn(columns, 15))
                .osa(getColumn(columns, 16))
                .month(getColumn(columns, 17))
                .grd(getColumn(columns, 18))
                .sct(getColumn(columns, 19))
                .obc(getColumn(columns, 20))
                .status(getColumn(columns, 21))
                .nam(getColumn(columns, 22))
                .des(getColumn(columns, 23))
                .dep(getColumn(columns, 24))
                .fdbackRec(getColumn(columns, 25))
                .effSend(getColumn(columns, 26))
                .effRcvd(getColumn(columns, 27))
                .build();
    }

    /**
     * Safely get column value from array.
     */
    private String getColumn(String[] columns, int index) {
        if (index >= columns.length) {
            return null;
        }
        String value = columns[index].trim();
        return value.isEmpty() ? null : value;
    }
}
