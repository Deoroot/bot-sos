package com.fourbyteworks.botsos.domain;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fourbyteworks.botsos.bot.Reportante;

public interface ReportanteRepository extends JpaRepository<Reportante, Long> {
	  Optional<Reportante> findFirstByReporteId(Long reporteId);
	}
