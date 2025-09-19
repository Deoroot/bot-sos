package com.fourbyteworks.botsos.domain;

import org.springframework.web.multipart.MultipartFile;

public interface EvidenciaStorage {
	  StoredFile store(MultipartFile file, Long reporteId) throws Exception;

	  // Puedes usar record (Java 16+) o clase normal
	  public static record StoredFile(
	      String publicUrl,      // p.ej. /uploads/reporte-1/20250918_164919_Moomin.jpg
	      String absolutePath,   // ruta absoluta en disco
	      String contentType,    // image/jpeg
	      long sizeBytes,        // tamaño en bytes
	      String sha256          // hash hex
	  ) {}
	}