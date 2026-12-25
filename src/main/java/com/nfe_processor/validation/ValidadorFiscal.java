package com.nfe_processor.validation;

import com.nfe_processor.exception.RegraFiscalException;
import com.nfe_processor.xml.InfNFeXml;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ValidadorFiscal {

    private final CnpjValidator cnpjValidator;

    public ValidadorFiscal(CnpjValidator cnpjValidator) {
        this.cnpjValidator = cnpjValidator;
    }

    public void validar(InfNFeXml nota) {
        var cnpj = nota.emit().cnpj();
        if (!cnpjValidator.valido(cnpj)) {
            throw new RegraFiscalException("CNPJ invalido: " + cnpj);
        }

        BigDecimal somaItens = nota.det().stream()
                .map(det -> det.prod().valorTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInformado = nota.total().icmsTot().valorProdutos();

        if (somaItens.compareTo(nota.total().icmsTot().valorProdutos()) != 0) {
            throw new RegraFiscalException("Total invalido. Soma dos itens: " + somaItens + " Valor total dos produtos: " + totalInformado);
        }
    }

}
