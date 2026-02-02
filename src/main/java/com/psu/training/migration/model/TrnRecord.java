package com.psu.training.migration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing a single row from FoxPro TRN table.
 * 
 * This maps directly to the TRN.xlsx column structure.
 * Used as intermediate format before conversion to TrainingHistory.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrnRecord {

    // Program-level fields
    private String modeOfTrg; // MODEOFTRG
    private String progCode; // PROGCODE
    private String mtiCode; // MTICODE
    private String progName; // PROGNAME
    private String fromDt; // FROMDT (date string)
    private String toDt; // TODT (date string)
    private String duration; // DURATION
    private String place; // PLACE
    private String pCode; // P_CODE
    private String note; // NOTE
    private String month; // MONTH (YYYYMM)

    // Employee identifiers
    private String emp; // EMP (legacy)
    private String spNo; // SPNO (primary)

    // Employee snapshot
    private String nam; // NAM
    private String des; // DES
    private String dep; // DEP
    private String grd; // GRD
    private String status; // STATUS

    // Category flags
    private String sct; // SCT (Y/N)
    private String obc; // OBC (Y/N)

    // Compliance flags
    private String rtrg; // RTRG (Y/N)
    private String ems; // EMS (Y/N)
    private String qms; // QMS (Y/N)
    private String sas; // SAS (Y/N)
    private String osa; // OSA (Y/N)

    // Feedback & effectiveness
    private String fdbackRec; // FDBACK_REC (Y/N)
    private String effSend; // EFF_SEND (Y/N)
    private String effRcvd; // EFF_RCVD (Y/N)
}
