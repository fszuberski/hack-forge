package com.fszuberski.screening;

import org.springframework.stereotype.Component;

@Component
class DemoProvider implements ScreeningProvider {
    @Override
    public Result identity(String reference) {
        return lookup(reference);
    }

    @Override
    public Result registry(String reference) {
        return lookup(reference);
    }

    private Result lookup(String reference) {
        return switch (reference) {
            case "flag" -> Result.MATCH;
            case "offline" -> throw new Offline();
            default -> Result.CLEAR;
        };
    }
}
