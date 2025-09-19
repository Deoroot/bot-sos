package com.fourbyteworks.botsos.bot;

import com.fourbyteworks.botsos.bot.dto.BotReply;
import com.fourbyteworks.botsos.bot.dto.IncomingMessage;
import com.fourbyteworks.botsos.bot.dto.TipoEmergencia;
import com.fourbyteworks.botsos.domain.EvidenciaRepository;
import com.fourbyteworks.botsos.domain.EvidenciaStorage;
import com.fourbyteworks.botsos.service.BotMenuService;
import com.fourbyteworks.botsos.service.ReportService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BotService {

  private final SessionStore sessions;
  private final ReportService reportService;
  private final BotMenuService menu;
  private final EvidenciaRepository evidenciaRepo;

  public BotService(SessionStore sessions,
                    ReportService reportService,
                    BotMenuService menu,
                    EvidenciaRepository evidenciaRepo) {
    this.sessions = sessions;
    this.reportService = reportService;
    this.menu = menu;
    this.evidenciaRepo = evidenciaRepo;
  }

  public boolean verifyToken(String token){ return true; } // stub

  /** Manejo del webhook simulado (texto) */
  public BotReply onSimulated(IncomingMessage msg) {
    var s = sessions.getOrCreate(msg.phone());

    // Si no hay reporte ni paso, crear y arrancar en TIPO (paramétrico)
    if (s.getReporteId() == null) {
      Long id = reportService.crearBorrador(msg.phone());
      s.setReporteId(id);
      s.setStepCode("TIPO");
      sessions.save(s);
      return buildPromptWithOptions(s);
    }

    // Cargar info del paso actual
    var step = menu.getStepInfo(s.getMenuCode(), s.getStepCode());
    if (step == null) {
      // fallback
      s.setStepCode("TIPO");
      sessions.save(s);
      return buildPromptWithOptions(s);
    }

    String input = msg.text() != null ? msg.text().trim() : "";

    switch (step.inputTipo().toUpperCase()) {
      case "BUTTON" -> {
        var options = menu.getOptions(s.getMenuCode(), s.getStepCode());
        // intentar mapear input a código (permite "1" o etiqueta)
        var chosen = options.stream()
            .filter(o -> o.codigo().equalsIgnoreCase(input) || o.etiqueta().equalsIgnoreCase(input))
            .findFirst()
            .orElse(null);
        if (chosen == null) {
          // si no coincide, re-pregunta con opciones
          return BotReply.of("Selecciona una opción válida.", options.stream().map(BotMenuService.Option::etiqueta).toList());
        }

        // Guardado de negocio según field map (aquí solo 'tipo' por simplicidad)
        if ("TIPO".equalsIgnoreCase(s.getStepCode())) {
          s.setTipoEmergencia(chosen.payload());
          // Persiste enum si coincide
          try {
            var tipo = TipoEmergencia.valueOf(chosen.payload());
            reportService.setTipo(s.getReporteId(), tipo);
          } catch (IllegalArgumentException ignore) { /* payload libre */ }
        }

        // siguiente paso por transición
        var next = menu.resolveNextStep(s.getMenuCode(), s.getStepCode(), chosen.codigo());
        s.setStepCode(next != null ? next : "DATOS");
        sessions.save(s);
        return buildPromptWithOptions(s);
      }

      case "TEXT" -> {
        // Procesamiento por paso
        if ("DATOS".equalsIgnoreCase(s.getStepCode())) {
          if (input.isBlank()) return BotReply.of("Nombre no válido, intenta nuevamente.");
          s.setNombreReportante(input);
          reportService.setReportante(s.getReporteId(), input);
        } else if ("UBICACION".equalsIgnoreCase(s.getStepCode())) {
          // muy básico: si viene lat/lng/URL, guárdalos; si no, toma el texto como dirección
          s.setDireccion(!input.isBlank() ? input : s.getDireccion());
          s.setLat(msg.lat());
          s.setLng(msg.lng());
          reportService.setUbicacion(s.getReporteId(), null, s.getDireccion(), s.getLat(), s.getLng());
        } else if ("EVIDENCIA".equalsIgnoreCase(s.getStepCode())) {
          // Durante el paso EVIDENCIA:
          // - "ok" -> avanzamos por transición por defecto (o confirmamos)
          // - cualquier otro texto -> recordatorio para enviar archivos por el endpoint de media
          if (!input.equalsIgnoreCase("ok")) {
            int faltan = Math.max(0, s.getEvidenciasMax() - s.getEvidenciasCount());
            String msgHint = (faltan > 0)
                ? "📎 Puedes enviar archivos ahora (máx. " + s.getEvidenciasMax() +
                  "). También puedes escribir \"ok\" para continuar."
                : "Escribe \"ok\" para finalizar.";
            return BotReply.of(msgHint);
          }
        }

        // transición por defecto (sin option)
        var next = menu.resolveNextStep(s.getMenuCode(), s.getStepCode(), null);
        if (next == null) next = "CONFIRMADO";
        s.setStepCode(next);
        sessions.save(s);

        if ("CONFIRMADO".equalsIgnoreCase(next)) {
          reportService.confirmar(s.getReporteId());
          var code = s.getReporteId();
          sessions.clear(s.getPhone());
          return BotReply.of("✅ Emergencia registrada. Código: #" + code + ". ¡Gracias!");
        }

        return buildPromptWithOptions(s);
      }

      default -> {
        // Desconocido: re-pregunta el prompt actual
        return buildPromptWithOptions(s);
      }
    }
  }

  private BotReply buildPromptWithOptions(BotSession s) {
    var step = menu.getStepInfo(s.getMenuCode(), s.getStepCode());
    if (step == null) return BotReply.of("Continuemos…");
    var options = menu.getOptions(s.getMenuCode(), s.getStepCode());
    var qr = options.stream().map(BotMenuService.Option::etiqueta).toList();
    return qr.isEmpty() ? BotReply.of(step.prompt()) : BotReply.of(step.prompt(), qr);
  }

  /** Recibe archivos YA guardados (via EvidenciaStorage) y los asocia al reporte activo. */
  public BotReply onEvidenceUploaded(String phone, List<EvidenciaStorage.StoredFile> storedFiles){
	    var s = sessions.getOrCreate(phone);
	    if (s.getReporteId() == null) {
	      Long id = reportService.crearBorrador(phone);
	      s.setReporteId(id);
	      s.setStepCode("TIPO");
	      sessions.save(s);
	    }

	    Optional<Reporte> repOpt = reportService.findById(s.getReporteId());
	    var rep = repOpt.orElseThrow();

	    int savedNow = 0;
	    for (var f : storedFiles) {
	      var ev = new Evidencia();
	      ev.setReporte(rep);
	      var ct = f.contentType();
	      String tipo = (ct != null && ct.startsWith("image/")) ? "IMAGE"
	                 : (ct != null && ct.startsWith("video/")) ? "VIDEO"
	                 : (ct != null && ct.startsWith("audio/")) ? "AUDIO" : "FILE";
	      ev.setTipo(tipo);
	      ev.setContentType(ct);
	      ev.setUrlArchivo(f.publicUrl());  // <- antes: relativeUrl()
	      ev.setFuente("SIMULADOR");

	      // Si tu entidad Evidencia ya tiene estos campos, puedes descomentar:
	      // ev.setSizeBytes(f.sizeBytes());
	      // ev.setSha256(f.sha256());

	      evidenciaRepo.save(ev);
	      savedNow++;
	    }

    // Si estamos en EVIDENCIA, contamos y decidimos avanzar
    if ("EVIDENCIA".equalsIgnoreCase(s.getStepCode())) {
      s.incEvidencias(savedNow);
      sessions.save(s);

      if (s.getEvidenciasCount() >= s.getEvidenciasMax()) {
        // llegó al tope → pasar a CONFIRMADO
        var next = menu.resolveNextStep(s.getMenuCode(), s.getStepCode(), null);
        if (next == null) next = "CONFIRMADO";
        s.setStepCode(next);
        sessions.save(s);
        reportService.confirmar(s.getReporteId());
        var code = s.getReporteId();
        sessions.clear(s.getPhone());
        return BotReply.of("✅ Evidencias recibidas ("+s.getEvidenciasMax()+"/"+s.getEvidenciasMax()+"). Emergencia registrada. Código: #"+code+". ¡Gracias!");
      } else {
        int faltan = s.getEvidenciasMax() - s.getEvidenciasCount();
        return BotReply.of("📎 Recibí "+s.getEvidenciasCount()+"/"+s.getEvidenciasMax()+". Puedes enviar "+faltan+" archivo(s) más o escribe \"ok\" para continuar.");
      }
    } else {
      // Si aún no está en EVIDENCIA, solo informa que se guardó
      return BotReply.of("📎 Evidencia recibida. Cuando lleguemos al paso de evidencias, también contará para el total.");
    }
  }
}
