package com.nfe_processor.repository.projection;

import com.nfe_processor.domain.enums.StatusNota;

public interface NotaProjection {

    Long getId();

    String getNomeArquivo();

    StatusNota getStatus();

    String getMotivoErro();
}
