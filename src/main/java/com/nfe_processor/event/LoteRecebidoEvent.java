package com.nfe_processor.event;

import java.util.List;

public record LoteRecebidoEvent(
        List<Long> notaIds
) {
}
