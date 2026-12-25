package com.nfe_processor.xml;

import com.nfe_processor.exception.XmlInvalidoException;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.dataformat.xml.XmlMapper;

@Component
public class NfeXmlParser {

    private static final String PREFIXO_CHAVE = "NFe";
    private static final int TAMANHO_ID = 47; // "NFe" + 44 caracteres da chave

    private final XmlMapper xmlMapper = XmlMapper.builder().build();

    public InfNFeXml ler(byte[] xml) {
        NfeProcXml nfeProc = lerXml(xml);

        if (nfeProc.nfe() == null || nfeProc.nfe().infNFe() == null) {
            throw new XmlInvalidoException("Estrutura inválida: elemento infNFe não encontrado");
        }

        InfNFeXml infNFe = nfeProc.nfe().infNFe();
        validarCamposObrigatorios(infNFe);
        return infNFe;
    }

    private NfeProcXml lerXml(byte[] xml) {
        try {
            return xmlMapper.readValue(xml, NfeProcXml.class);
        } catch (JacksonException e) {
            throw new XmlInvalidoException("XML malformado", e);
        }
    }

    private void validarCamposObrigatorios(InfNFeXml infNFe) {
        String id = infNFe.id();
        if (id == null || !id.startsWith(PREFIXO_CHAVE) || id.length() != TAMANHO_ID) {
            throw new XmlInvalidoException("Chave de acesso ausente ou inválida");
        }
        if (infNFe.ide() == null || infNFe.ide().dataEmissao() == null) {
            throw new XmlInvalidoException("Data de emissão ausente");
        }
        if (infNFe.emit() == null || infNFe.emit().cnpj() == null || infNFe.emit().nome() == null) {
            throw new XmlInvalidoException("Emitente ausente ou incompleto");
        }
        if (infNFe.total() == null || infNFe.total().icmsTot() == null
                || infNFe.total().icmsTot().valorProdutos() == null
                || infNFe.total().icmsTot().valorTotal() == null) {
            throw new XmlInvalidoException("Valor total ausente");
        }
        if (infNFe.det() == null || infNFe.det().isEmpty()) {
            throw new XmlInvalidoException("Nenhum item na nota");
        }
        for (DetXml det : infNFe.det()) {
            ProdXml prod = det.prod();
            if (det.numeroItem() == null || prod == null || prod.descricao() == null
                    || prod.quantidade() == null || prod.valorUnitario() == null || prod.valorTotal() == null) {
                throw new XmlInvalidoException("Item " + det.numeroItem() + " incompleto");
            }
        }
    }
}