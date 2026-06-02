package com.mindway.app.util;


public class Resultado<T> {

    public enum Estado {
        SUCESSO,
        ERRO,
        CARREGANDO
    }

    private final Estado estado;
    private final T dados;
    private final String mensagemErro;

    private Resultado(Estado estado, T dados, String mensagemErro) {
        this.estado = estado;
        this.dados = dados;
        this.mensagemErro = mensagemErro;
    }

    
    public static <T> Resultado<T> sucesso(T dados) {
        return new Resultado<>(Estado.SUCESSO, dados, null);
    }

    
    public static <T> Resultado<T> erro(String mensagem) {
        return new Resultado<>(Estado.ERRO, null, mensagem);
    }

    
    public static <T> Resultado<T> carregando() {
        return new Resultado<>(Estado.CARREGANDO, null, null);
    }

    public boolean isSucesso() {
        return estado == Estado.SUCESSO;
    }

    public boolean isErro() {
        return estado == Estado.ERRO;
    }

    public boolean isCarregando() {
        return estado == Estado.CARREGANDO;
    }

    public Estado getEstado() {
        return estado;
    }

    
    public T getDados() {
        return dados;
    }

    
    public String getMensagemErro() {
        return mensagemErro;
    }
}
