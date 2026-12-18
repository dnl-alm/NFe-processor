package com.nfe_processor.service;

import com.nfe_processor.domain.entity.Nota;
import com.nfe_processor.domain.enums.StatusNota;
import com.nfe_processor.repository.NotaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class ProcessamentoNotaService {

    private final NotaRepository notaRepository;

    public ProcessamentoNotaService(NotaRepository notaRepository) {
        this.notaRepository = notaRepository;
    }

    @Transactional
    public void processarNota(Long notaId) {
        Optional<Nota> notaEncontrada = notaRepository.findById(notaId);
        if (notaEncontrada.isEmpty()) {
            log.warn("Nota {} não encontrada; mensagem ignorada", notaId);
            return;
        }

        notaEncontrada.get().setStatus(StatusNota.PROCESSANDO);

        log.info("Nota {} em processamento", notaId);
    }

}
