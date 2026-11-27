package com.polishpro.backend.repository;

import com.polishpro.backend.entity.ProviderProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, Long> {
}