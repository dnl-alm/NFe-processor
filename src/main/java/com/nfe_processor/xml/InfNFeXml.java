package com.nfe_processor.xml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InfNFeXml(
        @JacksonXmlProperty(localName = "Id", isAttribute = true) String id,

        @JacksonXmlProperty(localName = "ide") IdeXml ide,

        @JacksonXmlProperty(localName = "emit") EmitXml emit,

        @JacksonXmlProperty(localName = "total") TotalXml total,

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "det", isAttribute = true)
        List<DetXml> det
) {
    public String chaveAcesso() {
        return id.substring(3);
    }
}
