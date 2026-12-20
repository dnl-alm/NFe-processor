package com.nfe_processor.xml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NFeXml(
        @JacksonXmlProperty(localName = "infNFe") InfNFeXml infNFe
) {
}
