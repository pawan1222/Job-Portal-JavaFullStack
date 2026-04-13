package com.capg.ApplicationService.config;

import com.cloudinary.Cloudinary;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class CloudinaryConfigTest {

    @Test
    void cloudinary() {
        CloudinaryConfig config = new CloudinaryConfig();
        ReflectionTestUtils.setField(config, "cloudName", "dummyCloud");
        ReflectionTestUtils.setField(config, "apiKey", "dummyKey");
        ReflectionTestUtils.setField(config, "apiSecret", "dummySecret");

        Cloudinary cloudinary = config.cloudinary();
        assertNotNull(cloudinary);
    }
}
