package com.nfe_processor.domain.enums;

import java.util.List;

public enum StatusLote {
    EM_PROCESSAMENTO,
    CONCLUIDO,
    CONCLUIDO_COM_ERROS;


    public static StatusLote calcular(List<StatusNota> listaStatusNotas) {
        boolean erro = false;
        for (StatusNota s : listaStatusNotas) {
            if (s == StatusNota.RECEBIDA || s == StatusNota.PROCESSANDO) {
                return StatusLote.EM_PROCESSAMENTO;
            } else if (s == StatusNota.ERRO || s == StatusNota.DUPLICADA) {
                erro = true;
            }
        }
        if (erro) {
            return StatusLote.CONCLUIDO_COM_ERROS;
        }
        return StatusLote.CONCLUIDO;
    }
}
