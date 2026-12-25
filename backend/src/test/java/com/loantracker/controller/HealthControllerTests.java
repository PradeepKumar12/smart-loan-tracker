package com.loantracker.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HealthControllerTests {

    @Test
    void healthReturnsUpStatus() {
        HealthController controller = new HealthController();

        assertEquals("UP", controller.health().get("status"));
    }
}
