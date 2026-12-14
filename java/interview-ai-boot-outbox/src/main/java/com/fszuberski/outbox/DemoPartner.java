package com.fszuberski.outbox;

import org.springframework.stereotype.Component;

@Component
class DemoPartner implements PartnerClient {
    private static final System.Logger LOG = System.getLogger(DemoPartner.class.getName());

    @Override
    public void notifyApproved(String applicationId) {
        LOG.log(System.Logger.Level.INFO, "Notified partner about {0}", applicationId);
    }
}
