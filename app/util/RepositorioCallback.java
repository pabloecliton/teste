package com.mindway.app.util;


public interface RepositorioCallback<T> {

    
    void aoSucesso(T resultado);

    
    void aoErro(String mensagemErro);
}
