package com.nfe_processor.xml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProdXml(
        @JacksonXmlProperty(localName = "xProd") String descricao,
        @JacksonXmlProperty(localName = "qCom") BigDecimal quantidade,
        @JacksonXmlProperty(localName = "vUnCom") BigDecimal valorUnitario,
        @JacksonXmlProperty(localName = "vProd") BigDecimal valorTotal
) {
}
