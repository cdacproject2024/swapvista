package com.swapvista.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

@Component("storageServiceImpl")
public class StorageServiceImpl implements StorageService {

	private static final Logger LOG = LoggerFactory.getLogger(StorageServiceImpl.class);
	private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

	@Value("${com.swapvista.image.folder.path}")
	private String basePath;

	private Path rootLocation;

	@PostConstruct
	public void init() {
		this.rootLocation = Paths.get(basePath).toAbsolutePath().normalize();
		try {
			Files.createDirectories(this.rootLocation);
			LOG.info("Initialized image storage directory at {}", this.rootLocation);
		} catch (IOException e) {
			throw new IllegalStateException("Could not initialize storage directory: " + this.rootLocation, e);
		}
	}

	@Override
	public List<String> loadAll() {
		if (!Files.exists(rootLocation)) {
			return Collections.emptyList();
		}
		try (Stream<Path> paths = Files.list(rootLocation)) {
			return paths.filter(Files::isRegularFile)
					.map(path -> path.getFileName().toString())
					.collect(Collectors.toList());
		} catch (IOException e) {
			LOG.error("Failed to list files in storage directory", e);
			return Collections.emptyList();
		}
	}

	@Override
	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Cannot store empty file");
		}
		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || !originalFilename.contains(".")) {
			throw new IllegalArgumentException("File must have a valid extension");
		}
		String ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
		if (!ALLOWED_EXTENSIONS.contains(ext)) {
			throw new IllegalArgumentException("Unsupported image extension: " + ext);
		}
		String contentType = file.getContentType();
		if (contentType != null && !contentType.toLowerCase().startsWith("image/")) {
			throw new IllegalArgumentException("Invalid content type: " + contentType);
		}

		String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
		Path targetPath = resolveSafePath(fileName);
		try (InputStream inputStream = file.getInputStream()) {
			Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
			return fileName;
		} catch (IOException e) {
			throw new IllegalStateException("Failed to store file " + fileName, e);
		}
	}

	@Override
	public Resource load(String fileName) {
		if (fileName == null || fileName.isBlank()) {
			return null;
		}
		Path filePath = resolveSafePath(fileName);
		if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
			return new FileSystemResource(filePath);
		}
		return null;
	}

	@Override
	public void delete(String fileName) {
		if (fileName == null || fileName.isBlank()) {
			return;
		}
		Path filePath = resolveSafePath(fileName);
		try {
			Files.deleteIfExists(filePath);
		} catch (IOException e) {
			LOG.warn("Failed to delete file {}", fileName, e);
		}
	}

	private Path resolveSafePath(String fileName) {
		Path resolved = rootLocation.resolve(fileName).normalize();
		if (!resolved.startsWith(rootLocation)) {
			throw new SecurityException("Invalid file path: " + fileName);
		}
		return resolved;
	}

}
