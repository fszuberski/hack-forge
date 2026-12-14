package com.fszuberski.partnerhub.evidence;

import java.util.List;

record UploadProgress(int distinctKinds, boolean started) {
    static UploadProgress from(List<EvidenceItem> history) {
        int kinds = (int) history.stream().map(EvidenceItem::kind).distinct().count();
        return new UploadProgress(kinds, kinds > 0);
    }
}
