package com.example.util;

import com.example.exception.ApiException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validações reutilizadas pelos controllers (Atividade 12).
 * Quando o dado é inválido, lança ApiException 400 com uma mensagem clara.
 */
public final class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validador() {
    }

    /** Texto que não pode ser vazio. Devolve já sem espaços nas pontas. */
    public static String textoObrigatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw ApiException.requisicaoInvalida(campo + " e obrigatorio");
        }
        return limitar(valor.trim(), campo, maximo);
    }

    /** Texto que pode faltar. Vazio vira null. */
    public static String textoOpcional(String valor, String campo, int maximo) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        return limitar(valor.trim(), campo, maximo);
    }

    private static String limitar(String texto, String campo, int maximo) {
        if (texto.length() > maximo) {
            throw ApiException.requisicaoInvalida(campo + " deve ter no maximo " + maximo + " caracteres");
        }
        return texto;
    }

    public static String email(String valor) {
        String email = textoObrigatorio(valor, "email", 120).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw ApiException.requisicaoInvalida("email invalido");
        }
        return email;
    }

    /** Número inteiro obrigatório e maior que zero (ids, ano...). */
    public static int inteiroPositivo(Integer valor, String campo) {
        if (valor == null) {
            throw ApiException.requisicaoInvalida(campo + " e obrigatorio");
        }
        if (valor <= 0) {
            throw ApiException.requisicaoInvalida(campo + " invalido");
        }
        return valor;
    }

    /** Número inteiro obrigatório e maior ou igual a zero (placar). */
    public static int inteiroNaoNegativo(Integer valor, String campo) {
        if (valor == null) {
            throw ApiException.requisicaoInvalida(campo + " e obrigatorio");
        }
        if (valor < 0) {
            throw ApiException.requisicaoInvalida(campo + " nao pode ser negativo");
        }
        return valor;
    }

    /** Converte o texto de um parâmetro da URL (?id=abc) em inteiro positivo. */
    public static int idDoTexto(String texto, String campo) {
        int numero;
        try {
            numero = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw ApiException.requisicaoInvalida(campo + " invalido");
        }
        if (numero <= 0) {
            throw ApiException.requisicaoInvalida(campo + " invalido");
        }
        return numero;
    }

    /** O valor precisa ser um dos permitidos (ignora maiúsculas/minúsculas). Devolve o valor oficial. */
    public static String umDe(String valor, String campo, String... permitidos) {
        if (valor != null) {
            String normalizado = valor.trim().toUpperCase(Locale.ROOT);
            for (String permitido : permitidos) {
                if (permitido.equals(normalizado)) {
                    return permitido;
                }
            }
        }
        throw ApiException.requisicaoInvalida(campo + " deve ser " + listaComOu(permitidos));
    }

    /** Data opcional no formato yyyy-MM-dd. Vazio vira null. */
    public static String data(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim()).toString();
        } catch (DateTimeParseException e) {
            throw ApiException.requisicaoInvalida(campo + " invalida (use o formato yyyy-MM-dd)");
        }
    }

    /** Hora opcional no formato HH:mm. Vazio vira null. */
    public static String hora(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(valor.trim()).toString();
        } catch (DateTimeParseException e) {
            throw ApiException.requisicaoInvalida(campo + " invalida (use o formato HH:mm)");
        }
    }

    private static String listaComOu(String[] itens) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < itens.length; i++) {
            if (i > 0) {
                texto.append(i == itens.length - 1 ? " ou " : ", ");
            }
            texto.append(itens[i]);
        }
        return texto.toString();
    }
}
