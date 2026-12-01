package com.example.exception;

/**
 * Erro previsto da API. Já carrega o status HTTP correto (400, 401, 403, 404, 405, 409...).
 * Os controllers LANÇAM esta exceção e o BaseController a transforma em {"erro": "mensagem"}.
 * Herda de RuntimeException (exceção "não verificada"), então não precisa de "throws" nos métodos.
 */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;

    public ApiException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    // Atalhos para deixar o código dos controllers mais legível: throw ApiException.conflito("...")
    public static ApiException requisicaoInvalida(String mensagem) {
        return new ApiException(400, mensagem);
    }

    public static ApiException naoAutenticado(String mensagem) {
        return new ApiException(401, mensagem);
    }

    public static ApiException proibido(String mensagem) {
        return new ApiException(403, mensagem);
    }

    public static ApiException naoEncontrado(String mensagem) {
        return new ApiException(404, mensagem);
    }

    public static ApiException metodoNaoPermitido() {
        return new ApiException(405, "metodo nao permitido");
    }

    public static ApiException conflito(String mensagem) {
        return new ApiException(409, mensagem);
    }
}
