package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Arrays;
import java.util.List;


public class RequisicaoGemini {

    @SerializedName("contents")
    public List<RespostaGemini.ConteudoGemini> conteudos;

    @SerializedName("generationConfig")
    public ConfiguracaoGeracao configuracao;

    
    public static RequisicaoGemini criar(String promptSistema, String mensagemUsuario) {
        RequisicaoGemini req = new RequisicaoGemini();

        // Combina o contexto/sistema com a mensagem exatamente como no Angular
        String promptCompleto;
        if (promptSistema != null && !promptSistema.isEmpty()) {
            promptCompleto = promptSistema + "\n\n=== PERGUNTA DO USUARIO ===\n" + mensagemUsuario + "\n\n=== SUA RESPOSTA ===\nResponda de forma breve (maximo 4-5 linhas), objetiva, amigavel e usando os DADOS REAIS fornecidos acima. Use numeros concretos, nao estimativas genericas.";
        } else {
            promptCompleto = mensagemUsuario;
        }

        // Mensagem do usuário contendo todo o payload
        RespostaGemini.ConteudoGemini conteudoUsuario = new RespostaGemini.ConteudoGemini();
        RespostaGemini.ParteGemini parteUsuario = new RespostaGemini.ParteGemini();
        parteUsuario.texto = promptCompleto;
        conteudoUsuario.partes = Arrays.asList(parteUsuario);
        req.conteudos = Arrays.asList(conteudoUsuario);

        // Configuração de geração
        req.configuracao = new ConfiguracaoGeracao();
        req.configuracao.temperatura = 0.3;
        req.configuracao.maxTokensSaida = 2500; // Aumentado para 2500 devido ao uso de "Thoughts" (Raciocínio) do Gemini 2.5
        req.configuracao.topP = 0.8;
        req.configuracao.topK = 40;
        return req;
    }

    public static class ConfiguracaoGeracao {
        @SerializedName("maxOutputTokens")
        public int maxTokensSaida;

        @SerializedName("temperature")
        public double temperatura;
        
        @SerializedName("topP")
        public double topP;
        
        @SerializedName("topK")
        public int topK;
    }
}
