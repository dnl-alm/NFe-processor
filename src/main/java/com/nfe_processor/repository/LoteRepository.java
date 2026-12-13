package com.nfe_processor.repository;

import com.nfe_processor.domain.entity.Lote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoteRepository extends JpaRepository<Lote, Long> {
}
