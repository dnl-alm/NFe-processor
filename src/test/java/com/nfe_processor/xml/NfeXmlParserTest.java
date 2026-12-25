package com.nfe_processor.xml;

import com.nfe_processor.exception.XmlInvalidoException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class NfeXmlParserTest {

    private final NfeXmlParser parser = new NfeXmlParser();

    private byte[] carregar(String nomeArquivo) {
        try (InputStream arquivo = getClass().getResourceAsStream("/nfe/" + nomeArquivo)) {
            if (arquivo == null) {
                throw new IllegalArgumentException("Arquivo de teste não encontrado: " + nomeArquivo);
            }
            return arquivo.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void deveLerNotaComTresItens() {
        InfNFeXml nota = parser.ler(carregar("valida-3-itens.xml"));

        assertEquals("35261244555666000181550010000020451730192841", nota.chaveAcesso());
        assertEquals("44555666000181", nota.emit().cnpj());
        assertEquals(3, nota.det().size());
        assertEquals(new BigDecimal("186.43"), nota.total().icmsTot().valorTotal());
        assertTrue(OffsetDateTime.parse("2026-12-02T14:05:12-03:00").isEqual(nota.ide().dataEmissao()));
    }

    @Test
    void deveRejeitarXmlMalformado() {
        byte[] xml = carregar("malformado.xml");

        XmlInvalidoException erro = assertThrows(XmlInvalidoException.class, () -> parser.ler(xml));

        assertEquals("XML malformado", erro.getMessage());
        assertNotNull(erro.getCause());
    }

    @Test
    void deveRejeitarNotaSemEmitente() {
        byte[] xml = carregar("sem-emitente.xml");

        XmlInvalidoException erro = assertThrows(XmlInvalidoException.class, () -> parser.ler(xml));

        assertTrue(erro.getMessage().contains("Emitente"));
    }

    @Test
    void devePreservarCasasDecimaisDoValorUnitario() {
        InfNFeXml nota = parser.ler(carregar("valida-unitario-fracionado.xml"));

        assertEquals(2, nota.det().size());
        assertEquals(0, new BigDecimal("0.0035").compareTo(nota.det().get(0).prod().valorUnitario()));
        assertEquals(0, new BigDecimal("0.0124").compareTo(nota.det().get(1).prod().valorUnitario()));
        assertEquals(0, new BigDecimal("34.50").compareTo(nota.total().icmsTot().valorProdutos()));
    }

}
