package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class RespostaGemini {

    @SerializedName("candidates")
    public List<CandidatoGemini> candidatos;

    
    public String extrairTexto() {
        if (candidatos == null || candidatos.isEmpty()) return null;
        CandidatoGemini candidato = candidatos.get(0);
        if (candidato.conteudo == null) return null;
        if (candidato.conteudo.partes == null || candidato.conteudo.partes.isEmpty()) return null;
        
        StringBuilder fraseCompleta = new StringBuilder();
        for (ParteGemini parte : candidato.conteudo.partes) {
            if (parte.texto != null) {
                fraseCompleta.append(parte.texto);
            }
        }
        return fraseCompleta.toString();
    }

    public static class CandidatoGemini {
        @SerializedName("content")
        public ConteudoGemini conteudo;
    }

    public static class ConteudoGemini {
        @SerializedName("role")
        public String papel; // "user" ou "model"

        @SerializedName("parts")
        public List<ParteGemini> partes;
    }

    public static class ParteGemini {
        @SerializedName("text")
        public String texto;
    }
}
