package com.nfe_processor.dto.response;

import com.nfe_processor.domain.enums.StatusLote;
import com.nfe_processor.domain.enums.StatusNota;

import java.time.Instant;
import java.util.List;

public record LoteResponse(
        Long id,
        Instant criadoEm,
        StatusLote status,
        List<NotaResponse> notas
) {

    public record NotaResponse(
            Long id,
            String nomeArquivo,
            StatusNota status,
            String motivoErro
    ) {}
}
