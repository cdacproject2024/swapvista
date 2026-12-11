package com.swapvista.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

class StorageServiceImplTest {

	@TempDir
	Path tempDir;

	private StorageServiceImpl storageService;

	@BeforeEach
	void setUp() {
		storageService = new StorageServiceImpl();
		ReflectionTestUtils.setField(storageService, "basePath", tempDir.toString());
		storageService.init();
	}

	@Test
	void storeAndLoadValidPng() {
		MockMultipartFile file = new MockMultipartFile(
				"image", "photo.png", "image/png", new byte[] { 1, 2, 3, 4 });

		String storedName = storageService.store(file);
		assertNotNull(storedName);
		assertTrue(storedName.endsWith(".png"));

		Resource loaded = storageService.load(storedName);
		assertNotNull(loaded);
		assertTrue(loaded.exists());
	}

	@Test
	void storeRejectsUnsupportedExtension() {
		MockMultipartFile file = new MockMultipartFile(
				"file", "malware.exe", "application/octet-stream", new byte[] { 1, 2 });

		assertThrows(IllegalArgumentException.class, () -> storageService.store(file));
	}

	@Test
	void loadRejectsPathTraversal() {
		assertThrows(SecurityException.class, () -> storageService.load("../application.properties"));
	}

}
