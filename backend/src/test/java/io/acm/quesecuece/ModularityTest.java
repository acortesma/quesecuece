package io.acm.quesecuece;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

@DisplayName("Modularity Tests")
class ModularityTest {

    @Test
    void tryVerify_whenModulesAreAnalyzed_thenBoundariesAreRespected() {

        ApplicationModules.of(QuesecueceApplication.class).verify();
    }
}
