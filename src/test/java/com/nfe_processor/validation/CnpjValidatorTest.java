package com.nfe_processor.validation;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjValidatorTest {

    private final CnpjValidator validator = new CnpjValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000181",
            "44555666000181",
            "77888999000181",
            "12ABC34501DE35"      // alfanumérico
    })
    void deveAceitarCnpjValido(String cnpj) {
        assertTrue(validator.valido(cnpj));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "77888999000182",     // segundo dígito errado
            "11222333000171",     // primeiro dígito errado
            "1122233300018",      // 13 caracteres
            "00000000000000",     // passa na conta, mas não existe
            "11.222.333/0001-81", // com pontuação
            "12abc34501de35"      // letras minúsculas
    })
    void deveRecusarCnpjInvalido(String cnpj) {
        assertFalse(validator.valido(cnpj));
    }
}