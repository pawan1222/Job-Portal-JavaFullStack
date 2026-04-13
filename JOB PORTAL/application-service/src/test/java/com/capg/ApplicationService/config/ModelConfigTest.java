package com.capg.ApplicationService.config;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ModelConfigTest {

    @Test
    void modelMapper() {
        ModelConfig config = new ModelConfig();
        ModelMapper mapper = config.modelMapper();
        assertNotNull(mapper);
    }
}
