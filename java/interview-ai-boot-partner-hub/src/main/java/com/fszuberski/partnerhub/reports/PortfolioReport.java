package com.fszuberski.partnerhub.reports;

import java.util.List;

record PortfolioReport(long total, long open, List<StageCount> stages) {
    static PortfolioReport from(List<StageCount> counts) {
        long total = counts.stream().mapToLong(StageCount::total).sum();
        long open = counts.stream().filter(count -> !count.state().equals("APPROVED"))
                .mapToLong(StageCount::total).sum();
        return new PortfolioReport(total, open, counts);
    }
}
