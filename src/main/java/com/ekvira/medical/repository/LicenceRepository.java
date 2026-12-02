package com.ekvira.medical.repository;

import com.ekvira.medical.model.Licence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LicenceRepository extends JpaRepository<Licence, Long> {
    Optional<Licence> findFirstByOrderByUpdatedAtDesc();
}
