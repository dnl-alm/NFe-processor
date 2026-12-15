package com.nfe_processor.repository;

import com.nfe_processor.domain.entity.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaRepository extends JpaRepository<Nota, Long> {
}
