package com.stagelink.api.backoffice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageStorageTests {

    @TempDir
    Path directory;

    @Test
    void rollbackRemovesNewImage() throws Exception {
        var images = new ImageStorage(directory.toString());
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(30, 40, BufferedImage.TYPE_INT_RGB), "png", bytes);
        var file = new MockMultipartFile("file", "poster.png", "image/png", bytes.toByteArray());

        TransactionSynchronizationManager.initSynchronization();
        try {
            String path = images.save("poster", file);
            assertTrue(path.startsWith("/uploads/poster/"));
            String name = path.substring(path.lastIndexOf('/') + 1);
            var resource = images.load("poster", name);
            assertEquals(40, ImageIO.read(resource.getFile()).getHeight());
            TransactionSynchronizationManager.getSynchronizations().forEach(
                    sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
            assertFalse(resource.exists());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void rejectInvalidImageAndPath() {
        var images = new ImageStorage(directory.toString());
        var file = new MockMultipartFile("file", "banner.jpg", "image/jpeg", new byte[]{1, 2, 3});
        assertThrows(ResponseStatusException.class, () -> images.save("banner", file));
        assertThrows(ResponseStatusException.class, () -> images.load("poster", "../banner/file.png"));
    }
}
