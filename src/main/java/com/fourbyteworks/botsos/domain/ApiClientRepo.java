package com.fourbyteworks.botsos.domain;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fourbyteworks.botsos.api.ApiClient;

public interface ApiClientRepo extends JpaRepository<ApiClient, Long> {
	  Optional<ApiClient> findByApiKeyAndIsActiveTrue(String apiKey);
	}
