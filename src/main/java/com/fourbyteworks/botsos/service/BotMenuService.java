package com.fourbyteworks.botsos.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BotMenuService {
  private final JdbcTemplate jdbc;

  public BotMenuService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  public record StepInfo(String prompt, String inputTipo) {}

  public StepInfo getStepInfo(String menuCode, String stepCode) {
    String sql = """
      SELECT s.prompt, s.input_tipo
      FROM bot_step s
      JOIN bot_menu m ON m.id = s.menu_id
      WHERE m.codigo = ? AND s.codigo = ?
      """;
    return jdbc.query(sql, ps -> {
      ps.setString(1, menuCode);
      ps.setString(2, stepCode);
    }, rs -> rs.next() ? new StepInfo(rs.getString("prompt"), rs.getString("input_tipo")) : null);
  }

  public List<Option> getOptions(String menuCode, String stepCode) {
	    String sql = """
	      SELECT o.codigo, o.etiqueta, o.payload_valor
	      FROM bot_option o
	      JOIN bot_step s ON s.id = o.step_id
	      JOIN bot_menu m ON m.id = s.menu_id
	      WHERE m.codigo = ? AND s.codigo = ? AND o.activo = 1
	      ORDER BY o.orden
	      """;
    return jdbc.query(sql, (rs, i) -> new Option(
        rs.getString("codigo"),
        rs.getString("etiqueta"),
        rs.getString("payload_valor")
    ), menuCode, stepCode);
  }

  public String resolveNextStep(String menuCode, String currentStep, String optionCodeOrNull) {
	  if (optionCodeOrNull != null) {
	    // Transición por opción (BUTTON)
	    String sql = """
	      SELECT TOP 1 t.to_step_codigo
	      FROM bot_transition t
	      JOIN bot_step s ON s.id = t.from_step_id
	      JOIN bot_menu m ON m.id = s.menu_id
	      JOIN bot_option o ON o.id = t.option_id
	      WHERE m.codigo = ? AND s.codigo = ? AND o.codigo = ?
	      """;
	    return jdbc.query(sql, ps -> {
	      ps.setString(1, menuCode);
	      ps.setString(2, currentStep);
	      ps.setString(3, optionCodeOrNull);
	    }, rs -> rs.next() ? rs.getString(1) : null);
	  } else {
	    // Transición por defecto (TEXT/LOCATION cuando no hay botón)
	    String sql = """
	      SELECT TOP 1 t.to_step_codigo
	      FROM bot_transition t
	      JOIN bot_step s ON s.id = t.from_step_id
	      JOIN bot_menu m ON m.id = s.menu_id
	      WHERE m.codigo = ? AND s.codigo = ? AND t.option_id IS NULL
	      """;
	    return jdbc.query(sql, ps -> {
	      ps.setString(1, menuCode);
	      ps.setString(2, currentStep);
	    }, rs -> rs.next() ? rs.getString(1) : null);
	  }
	}

  public record Option(String codigo, String etiqueta, String payload) {}
}