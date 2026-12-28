package com.nfe_processor.repository;

import com.nfe_processor.domain.entity.Nota;
import com.nfe_processor.domain.enums.StatusNota;
import com.nfe_processor.repository.projection.NotaProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {
    List<NotaProjection> findByLoteId(Long loteId);
    List<NotaProjection> findByLoteIdAndStatusInOrderByIdAsc(Long loteId, Collection<StatusNota> status);
    boolean existsByChaveAcesso(String chaveAcesso);
}
