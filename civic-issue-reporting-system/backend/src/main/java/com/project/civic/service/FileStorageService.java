package com.project.civic.service;

import com.project.civic.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

/** Validates and stores complaint photos using server-generated file names. */
@Service
public class FileStorageService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png");
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    /** @return stored file name, or null when no file was uploaded */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        if (file.getSize() > MAX_BYTES) throw new ApiException(HttpStatus.BAD_REQUEST, "Image is too large (maximum 5 MB)");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1) : "";
        if (!ALLOWED_EXT.contains(ext)) throw new ApiException(HttpStatus.BAD_REQUEST, "Only JPG, JPEG and PNG images are allowed");
        try {
            byte[] data = file.getBytes();
            String safeExt;
            if (data.length > 3 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) safeExt = "jpg";
            else if (data.length > 4 && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') safeExt = "png";
            else throw new ApiException(HttpStatus.BAD_REQUEST, "The uploaded file is not a valid JPG or PNG image");
            String name = UUID.randomUUID() + "." + safeExt;
            Files.write(root.resolve(name), data, StandardOpenOption.CREATE_NEW);
            return name;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the image");
        }
    }

    public Resource load(String name) {
        Path p = root.resolve(name).normalize();
        if (!p.startsWith(root) || !Files.exists(p)) throw new ApiException(HttpStatus.NOT_FOUND, "Image not found");
        return new PathResource(p);
    }
}
