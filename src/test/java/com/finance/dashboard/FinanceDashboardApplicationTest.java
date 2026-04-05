package com.finance.dashboard;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@DisplayName("Application Context Loads")
class FinanceDashboardApplicationTest {

    @Test
    @DisplayName("Spring context loads without errors")
    void contextLoads() {
        // If this test passes, all beans wired up correctly
    }
}
