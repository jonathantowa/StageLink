package com.stagelink.api.backoffice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class ImageStorage {

    private final Path root;

    public ImageStorage(@Value("${stagelink.upload-dir}") String directory) {
        root = Path.of(directory).toAbsolutePath().normalize();
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "5MB 이하, 1,600만 화소 이하의 JPG 또는 PNG 이미지를 선택해 주세요.");
    }

    // 원본 파일명과 확장자를 신뢰하지 않고 실제 이미지 형식과 크기를 확인한다.
    String save(String folder, MultipartFile file) {
        if (file.isEmpty() || file.getSize() > 5L * 1024 * 1024) throw invalid();
        try (var stream = file.getInputStream(); var input = new MemoryCacheImageInputStream(stream)) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalid();
            var reader = readers.next();
            try {
                reader.setInput(input);
                String format = reader.getFormatName();
                if (!"JPEG".equalsIgnoreCase(format) && !"PNG".equalsIgnoreCase(format)) throw invalid();
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 16_000_000) throw invalid();
                var image = reader.read(0);
                String name = UUID.randomUUID() + ("PNG".equalsIgnoreCase(format) ? ".png" : ".jpg");
                Path target = root.resolve(folder).resolve(name);
                // 공연 또는 배너 저장이 취소되면 이번 요청에서 만든 파일만 삭제한다.
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) {
                            try {
                                Files.deleteIfExists(target);
                            } catch (IOException e) {
                                System.getLogger(ImageStorage.class.getName()).log(System.Logger.Level.WARNING, "업로드 파일 정리 실패", e);
                            }
                        }
                    }
                });
                Files.createDirectories(target.getParent());
                try (var output = Files.newOutputStream(target)) {
                    if (!ImageIO.write(image, format, output)) throw invalid();
                }
                return "/uploads/" + folder + "/" + name;
            } finally {
                reader.dispose();
            }
        } catch (javax.imageio.IIOException e) {
            throw invalid();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "이미지를 저장하지 못했습니다.", e);
        }
    }

    public FileSystemResource load(String folder, String name) {
        if (!name.matches("[a-f0-9-]{36}[.](jpg|png)")) throw missing();
        var resource = new FileSystemResource(root.resolve(folder).resolve(name));
        if (!resource.isReadable()) throw missing();
        return resource;
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "이미지를 찾을 수 없습니다.");
    }
}
