package com.fourbyteworks.botsos.domain;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fourbyteworks.botsos.bot.Evidencia;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {
	  List<Evidencia> findByReporte_Id(Long reporteId);  // <-- nota el _Id
	}