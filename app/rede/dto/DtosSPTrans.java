package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


// DTO = "Data Transfer Object". É um objeto Java só pra receber e traduzir o TXT(Json) vindo da internet pra dentro do App.
public class DtosSPTrans {

    // SPTrans manda um Array disso aqui quando buscamos o nome de uma linha
    public static class LinhaOnibus {
        
        // Pula do json {"CodigoLinha": 1234} pra variável mágica "codigoLinha" usando o GSON
        @SerializedName("CodigoLinha")
        public int codigoLinha;

        @SerializedName("Letreiro")
        public String letreiro; // Ex: "8000-10"

        @SerializedName("Destino")
        public String destino;

        @SerializedName("Origem")
        public String origem;

        @SerializedName("Sentido")
        public int sentido; // 1 = Principal→Secundário (Terminal 1 p/ Terminal 2), 2 = Secundário→Principal
    }

    // A Posição exata do Ônibus no Google Maps segundo o GPS embarcado nele
    public static class PosicaoVeiculo {
        @SerializedName("p")
        public String prefixo; // Número pintado na lateral do ônibus (Ex: "6 1034")

        @SerializedName("py")
        public double latitude; // Eixo Y 

        @SerializedName("px")
        public double longitude; // Eixo X

        @SerializedName("a")
        public boolean acessivel; // true = veículo adaptado para PCD (Importante pra cadeirantes)
    }

    // SPTrans empacota os ônibus num bolão de resposta, junto com a Hora em que eles bateram o GPS
    public static class RespostaPosicaoLinha {
        @SerializedName("hr")
        public String horarioReferencia; // "14:30"

        @SerializedName("vs")
        public List<PosicaoVeiculo> veiculos; // Lista de onibus ativados e rodando na cidade naquele minuto
    }
}
