package com.tarini;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Fails when a module uses another module's private code, goes beyond its allowed list, or closes a circle. */
class ModuleBordersTest {

    private final ApplicationModules modules = ApplicationModules.of(TariniApplication.class);

    @Test
    void bordersAreKept() {
        modules.verify();
    }

    @Test
    void everyAgreedModuleIsThere() {
        for (String name : new String[] {"core", "catalogue", "orders", "documents", "logistics", "manpower", "machinery", "billing", "integration", "shared"}) {
            assertEquals(true, modules.getModuleByName(name).isPresent(), name);
        }
    }
}
