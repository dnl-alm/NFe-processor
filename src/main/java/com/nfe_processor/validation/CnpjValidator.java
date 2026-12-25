package com.nfe_processor.validation;

import org.springframework.stereotype.Component;

@Component
public class CnpjValidator {

    public boolean valido (String cnpj) {
        if (cnpj == null) {
            return false;
        }

        if (!cnpj.matches("[0-9A-Z]{12}[0-9]{2}") || cnpj.equals("00000000000000")) {
            return false;
        }
        String base = cnpj.substring(0, 12);

        int primeiroDigito = calcularDigito(base);
        int segundoDigito = calcularDigito(base + primeiroDigito);

        String digitosCalculados = "" + primeiroDigito + segundoDigito;
        String digitosInformados = cnpj.substring(12);

        return digitosCalculados.equals(digitosInformados);
    }

    private static int calcularDigito(String cnpj) {
        int[] pesos = {2, 3, 4, 5, 6, 7, 8, 9};

        int soma = 0;
        int peso = 0;

        for (int i = cnpj.length() - 1; i >= 0; i--) {
            int valor = cnpj.charAt(i) - 48;

            soma += valor * pesos[peso];

            peso = (peso + 1) % pesos.length;
        }

        int resto = soma % 11;

        return (resto < 2) ? 0 : 11 - resto;
    }

}
