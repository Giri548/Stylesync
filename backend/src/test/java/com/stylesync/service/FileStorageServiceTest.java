package com.stylesync.service;

import com.stylesync.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    private FileStorageService fileStorageService;

    @BeforeEach
    void setUp() {
        fileStorageService = new FileStorageService(tempDir.toString());
    }

    @Test
    void storeImageSavesValidPngAndReturnsPublicPath() {
        MockMultipartFile file = new MockMultipartFile(
                "image", "blazer.png", "image/png", new byte[]{1, 2, 3, 4}
        );

        String publicPath = fileStorageService.storeImage(file, "wardrobe");

        assertTrue(publicPath.startsWith("/uploads/wardrobe/"));
        assertTrue(publicPath.endsWith(".png"));

        String relative = publicPath.substring("/uploads/".length());
        assertTrue(Files.exists(tempDir.resolve(relative)));
    }

    @Test
    void storeImageRejectsEmptyFile() {
        MockMultipartFile empty = new MockMultipartFile("image", "empty.png", "image/png", new byte[0]);
        assertThrows(BadRequestException.class, () -> fileStorageService.storeImage(empty, "wardrobe"));
    }

    @Test
    void storeImageRejectsUnsupportedContentType() {
        MockMultipartFile text = new MockMultipartFile("image", "notes.txt", "text/plain", "hi".getBytes());
        assertThrows(BadRequestException.class, () -> fileStorageService.storeImage(text, "wardrobe"));
    }

    @Test
    void storeImageRejectsPathTraversalFilename() {
        MockMultipartFile bad = new MockMultipartFile(
                "image", "../secret.png", "image/png", new byte[]{1, 2, 3}
        );
        assertThrows(BadRequestException.class, () -> fileStorageService.storeImage(bad, "wardrobe"));
    }

    @Test
    void deleteFileRemovesStoredImageAndIgnoresInvalidPaths() {
        MockMultipartFile file = new MockMultipartFile(
                "image", "coat.jpg", "image/jpeg", new byte[]{5, 6, 7}
        );
        String publicPath = fileStorageService.storeImage(file, "outfits");
        Path stored = tempDir.resolve(publicPath.substring("/uploads/".length()));
        assertTrue(Files.exists(stored));

        fileStorageService.deleteFile(publicPath);
        assertFalse(Files.exists(stored));

        fileStorageService.deleteFile(null);
        fileStorageService.deleteFile("/other/path.jpg");
    }
}
