package com.fourbyteworks.botsos.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.fourbyteworks.botsos.domain.EvidenciaStorage;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class LocalStorageService implements EvidenciaStorage {

  private final Path basePath;
  private final String publicPrefix;

  public LocalStorageService(
      @Value("${app.storage.base-path:./storage}") String basePath,
      @Value("${app.storage.public-prefix:/uploads/}") String publicPrefix) {
    this.basePath = Path.of(basePath).toAbsolutePath().normalize();
    this.publicPrefix = publicPrefix.endsWith("/") ? publicPrefix : publicPrefix + "/";
  }

  @Override
  public StoredFile store(MultipartFile file, Long reporteId) throws Exception {
    if (file.isEmpty()) throw new IllegalArgumentException("Archivo vacío");

    String original = StringUtils.cleanPath(
        file.getOriginalFilename() == null ? "file.bin" : file.getOriginalFilename());
    String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

    Path dir = basePath.resolve("reporte-" + reporteId);
    Files.createDirectories(dir);

    String safeName = ts + "_" + original;
    Path target = dir.resolve(safeName);

    // 1) Guardar archivo en disco
    file.transferTo(target.toFile());

    // 2) Determinar content-type y tamaño real
    String ct = file.getContentType();
    if (ct == null) ct = Files.probeContentType(target);
    long size = Files.size(target);

    // 3) Calcular SHA-256 del archivo ya guardado
    String sha256;
    MessageDigest md = MessageDigest.getInstance("SHA-256");
    try (InputStream is = Files.newInputStream(target)) {
      byte[] buf = new byte[8192];
      int n;
      while ((n = is.read(buf)) > 0) {
        md.update(buf, 0, n);
      }
    }
    sha256 = java.util.HexFormat.of().formatHex(md.digest());

    // 4) Armar URL pública relativa
    String relative = "reporte-" + reporteId + "/" + safeName;
    String publicUrl = publicPrefix + relative;

    return new StoredFile(publicUrl, target.toAbsolutePath().toString(), ct, size, sha256);
  }
}