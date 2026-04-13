package com.capg.ApplicationService.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CloudinaryServiceTest {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private CloudinaryService cloudinaryService;

    @BeforeEach
    void setUp() {
        lenient().when(cloudinary.uploader()).thenReturn(uploader);
    }

    @Test
    void uploadResume_success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", "dummy pdf content".getBytes());
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of("secure_url", "http://res.url", "public_id", "pub123"));

        Map<String, String> response = cloudinaryService.uploadResume(file);

        assertEquals("http://res.url", response.get("url"));
        assertEquals("pub123", response.get("publicId"));
    }

    @Test
    void uploadResume_invalidType_throwsIllegalArgument() {
        MockMultipartFile file = new MockMultipartFile("file", "resume.txt", "text/plain", "dummy content".getBytes());
        
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadResume(file));
    }

    @Test
    void uploadResume_ioException_throwsRuntime() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", "dummy pdf content".getBytes());
        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("test"));

        assertThrows(RuntimeException.class, () -> cloudinaryService.uploadResume(file));
    }

    @Test
    void uploadOfferLetter_success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "offer.pdf", "application/pdf", "dummy pdf content".getBytes());
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of("secure_url", "http://offer.url", "public_id", "pub123"));

        Map<String, String> response = cloudinaryService.uploadOfferLetter(file);

        assertEquals("http://offer.url", response.get("url"));
        assertEquals("pub123", response.get("publicId"));
    }

    @Test
    void uploadOfferLetter_invalidType_throwsIllegalArgument() {
        MockMultipartFile file = new MockMultipartFile("file", "offer.txt", "text/plain", "dummy content".getBytes());
        
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadOfferLetter(file));
    }

    @Test
    void uploadOfferLetter_ioException_throwsRuntime() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "offer.pdf", "application/pdf", "dummy pdf content".getBytes());
        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("test"));

        assertThrows(RuntimeException.class, () -> cloudinaryService.uploadOfferLetter(file));
    }

    @Test
    void deleteResume_success() throws Exception {
        when(uploader.destroy(anyString(), anyMap())).thenReturn(Map.of("result", "ok"));

        cloudinaryService.deleteResume("pub123");

        verify(uploader).destroy(eq("pub123"), anyMap());
    }

    @Test
    void deleteResume_ioException_throwsRuntime() throws Exception {
        when(uploader.destroy(anyString(), anyMap())).thenThrow(new IOException("test"));

        assertThrows(RuntimeException.class, () -> cloudinaryService.deleteResume("pub123"));
    }
}
