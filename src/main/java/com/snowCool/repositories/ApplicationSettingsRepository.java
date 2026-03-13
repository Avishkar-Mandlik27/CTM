package com.snowCool.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.snowCool.model.ApplicationSettings;

@Repository
public interface ApplicationSettingsRepository extends JpaRepository<ApplicationSettings, Integer> {
    Optional<ApplicationSettings> findTopByOrderByIdAsc();
}

