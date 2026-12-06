package com.outingco.identity.repository;

import com.outingco.identity.entity.SeedMarker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeedMarkerRepository extends JpaRepository<SeedMarker, String> {
}
