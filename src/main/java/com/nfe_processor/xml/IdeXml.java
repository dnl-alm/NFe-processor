package com.nfe_processor.xml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IdeXml(
        @JacksonXmlProperty(localName = "dhEmi") OffsetDateTime dataEmissao
        ) {
}
