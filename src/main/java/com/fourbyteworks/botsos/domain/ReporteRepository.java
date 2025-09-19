package com.fourbyteworks.botsos.domain;

import java.time.OffsetDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fourbyteworks.botsos.bot.Reporte;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {
	  @Query("""
			     SELECT r FROM Reporte r
			      WHERE (r.createdAt > :ts) OR (r.createdAt = :ts AND r.id > :idAfter)
			      ORDER BY r.createdAt ASC, r.id ASC
			  """)
			  Page<Reporte> pageAfter(@Param("ts") OffsetDateTime ts,
			                          @Param("idAfter") Long idAfter,
			                          Pageable pageable);
			}