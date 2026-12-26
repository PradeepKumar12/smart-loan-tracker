package com.loantracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "APP_USERNAME=test-admin",
        "APP_PASSWORD_HASH=$2a$10$E/hwY6HKVl58vulP5X7S7Om7EG4lz83Q98YFNApoDsLX4NGGwEnqG"
})
class SmartLoanTrackerBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
