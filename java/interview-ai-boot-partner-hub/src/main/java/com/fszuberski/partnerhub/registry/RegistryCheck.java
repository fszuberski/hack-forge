package com.fszuberski.partnerhub.registry;

record RegistryCheck(boolean nameMatches, boolean trading) {
    static RegistryCheck compare(CompanyProfile registry, String declaredName) {
        return new RegistryCheck(registry.legalName().equalsIgnoreCase(declaredName.strip()),
                registry.registryState().equals("ACTIVE"));
    }
}
