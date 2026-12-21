package com.stagelink.api.backoffice.controller;

import com.stagelink.api.backoffice.service.ImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ImageController {

    private final ImageStorage images;

    @GetMapping("/uploads/{folder:poster|banner}/{name}")
    public ResponseEntity<FileSystemResource> image(@PathVariable String folder, @PathVariable String name) {
        return ResponseEntity.ok()
                .contentType(name.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG)
                .body(images.load(folder, name));
    }
}
