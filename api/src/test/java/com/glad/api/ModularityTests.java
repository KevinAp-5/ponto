package com.glad.api;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {
    
    @Test
    void verifyModulesStructure() {
        ApplicationModules.of(GladApiApplication.class).verify();
    }
}
