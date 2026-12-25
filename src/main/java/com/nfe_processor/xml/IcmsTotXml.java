package com.nfe_processor.xml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IcmsTotXml(
        @JacksonXmlProperty(localName = "vProd") BigDecimal valorProdutos,
        @JacksonXmlProperty(localName = "vNF") BigDecimal valorTotal
) {
}
