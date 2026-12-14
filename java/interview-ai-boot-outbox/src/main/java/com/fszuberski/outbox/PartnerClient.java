package com.fszuberski.outbox;

interface PartnerClient {
    void notifyApproved(String applicationId);
}
