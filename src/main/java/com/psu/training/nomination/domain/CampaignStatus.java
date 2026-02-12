package com.psu.training.nomination.domain;

/**
 * Status of a Nomination Campaign.
 */
public enum CampaignStatus {
    /**
     * Campaign is created but not yet sent to departments.
     */
    DRAFT,

    /**
     * Campaign has been sent to department heads.
     */
    SENT,

    /**
     * Campaign is closed, no more nominations accepted.
     */
    CLOSED
}
