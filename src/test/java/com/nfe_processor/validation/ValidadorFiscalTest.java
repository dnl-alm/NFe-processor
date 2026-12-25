package com.nfe_processor.validation;

import com.nfe_processor.exception.RegraFiscalException;
import com.nfe_processor.xml.InfNFeXml;
import com.nfe_processor.xml.NfeXmlParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorFiscalTest {

    private final NfeXmlParser parser = new NfeXmlParser();
    private final ValidadorFiscal validador = new ValidadorFiscal(new CnpjValidator());

    @ParameterizedTest
    @ValueSource(strings = {
            "valida-1-item.xml",
            "valida-3-itens.xml",
            "valida-unitario-fracionado.xml"
    })
    void deveAceitarNotaValida(String nomeArquivo) {
        InfNFeXml nota = lerNota(nomeArquivo);

        assertDoesNotThrow(() -> validador.validar(nota));
    }

    @Test
    void deveRecusarCnpjInvalido() {
        InfNFeXml nota = lerNota("cnpj-invalido.xml");

        RegraFiscalException erro = assertThrows(RegraFiscalException.class, () -> validador.validar(nota));

        assertTrue(erro.getMessage().contains("CNPJ"));
        assertTrue(erro.getMessage().contains("77888999000182"));
    }

    @Test
    void deveRecusarTotalDiferenteDaSomaDosItens() {
        InfNFeXml nota = lerNota("total-divergente.xml");

        RegraFiscalException erro = assertThrows(RegraFiscalException.class, () -> validador.validar(nota));

        assertTrue(erro.getMessage().contains("145.00"));
        assertTrue(erro.getMessage().contains("150.00"));
    }

    private InfNFeXml lerNota(String nomeArquivo) {
        try (InputStream arquivo = getClass().getResourceAsStream("/nfe/" + nomeArquivo)) {
            if (arquivo == null) {
                throw new IllegalArgumentException("Arquivo de teste não encontrado: " + nomeArquivo);
            }
            return parser.ler(arquivo.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}