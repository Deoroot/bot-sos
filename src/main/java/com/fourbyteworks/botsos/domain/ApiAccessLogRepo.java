package com.fourbyteworks.botsos.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fourbyteworks.botsos.api.ApiAccessLog;

public interface ApiAccessLogRepo extends JpaRepository<ApiAccessLog, Long> {}
