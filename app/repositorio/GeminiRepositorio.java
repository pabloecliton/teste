package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.RequisicaoGemini;
import com.mindway.app.rede.dto.RespostaGemini;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.RepositorioCallback;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// O cérebro de I.A. do aplicativo. Recebe a mensagem do usuário, junta com os dados da viagem atual e manda pro Google Gemini
public class GeminiRepositorio {

    private static final String TAG = "MindWay-Gemini";

    // Pega a mensagem da tela (textoUsuario), junta com onde ele está (contextoRota) e bate na porta do Google
    public void enviarMensagem(String textoUsuario, String contextoRota,
                               RepositorioCallback<String> callback) {
        
        // Bloqueio de segurança pra pessoa não explodir o app sem testar com a chave real (Para testes de professores)
        if (ConstantesApp.CHAVE_GEMINI.startsWith("SUA_")) {
            callback.aoErro("Chave Gemini não configurada. " +
                    "Adicione sua chave em ConstantesApp.CHAVE_GEMINI " +
                    "(obtenha grátis em aistudio.google.com/app/apikey).");
            return;
        }

        String textoCompleto = textoUsuario;

        // Se o usuário já selecionou uma rota do Ponto A pro Ponto B, injeta os nomes da rua na conversa invisivelmente
        if (contextoRota != null && !contextoRota.isEmpty()) {
            textoCompleto += "\n\n📍 Contexto da rota atual: " + contextoRota;
        }

        // Empacota toda a historia (Prompt de Sistema que dita a personalidade + Mensagem + Rota) num JSON blindado
        RequisicaoGemini requisicao = RequisicaoGemini.criar(
                ConstantesApp.SISTEMA_PROMPT_GEMINI,
                textoCompleto
        );

        Log.d(TAG, "Enviando mensagem para o Gemini: " + textoUsuario.substring(0, Math.min(50, textoUsuario.length())) + "...");

        fazerRequisicao(requisicao, callback, false);
    }

    // Parte técnica de execução HTTP. (Sempre separamos para ficar limpo)
    private void fazerRequisicao(RequisicaoGemini requisicao,
                                 RepositorioCallback<String> callback,
                                 boolean eRetry) {
        fazerRequisicaoComTentativas(requisicao, callback, eRetry, 0);
    }

    private void fazerRequisicaoComTentativas(RequisicaoGemini requisicao,
                                              RepositorioCallback<String> callback,
                                              boolean eRetry,
                                              int tentativasRateLimit) {

        ClienteRetrofit.getServicoGemini()
                .gerarConteudo(ConstantesApp.CHAVE_GEMINI, requisicao)
                .enqueue(new Callback<RespostaGemini>() {
                    @Override
                    public void onResponse(Call<RespostaGemini> call,
                                           Response<RespostaGemini> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null) {
                            String texto = resposta.body().extrairTexto();
                            if (texto != null && !texto.isEmpty()) {
                                Log.d(TAG, "Resposta do Gemini recebida (" + texto.length() + " caracteres)");
                                callback.aoSucesso(texto);
                            } else {
                                Log.w(TAG, "Gemini retornou resposta sem texto");
                                callback.aoErro("O assistente não retornou uma resposta válida.");
                            }
                        } else if (resposta.code() == 429) {
                            if (tentativasRateLimit < 3) {
                                // Google's Free Tier limits Requests Per Minute (RPM) and Tokens Per Minute (TPM).
                                // We use a backoff of 5s, 10s, 20s to allow the limit to reset.
                                long delayMs = (long) Math.pow(2, tentativasRateLimit) * 5000L;
                                Log.w(TAG, "Rate limit do Gemini atingido (429). Aguardando reset da cota, retentando em " + (delayMs/1000) + "s...");
                                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                                    fazerRequisicaoComTentativas(requisicao, callback, eRetry, tentativasRateLimit + 1);
                                }, delayMs);
                            } else {
                                Log.w(TAG, "Rate limit do Gemini atingido após múltiplas tentativas (429)");
                                callback.aoErro("A IA está muito requisitada no momento. Aguarde alguns segundos e tente novamente.");
                            }
                        } else {
                            Log.w(TAG, "Gemini retornou código: " + resposta.code());
                            callback.aoErro("Erro ao contatar o assistente (código: " + resposta.code() + ").");
                        }
                    }

                    @Override
                    public void onFailure(Call<RespostaGemini> call, Throwable erro) {
                        Log.e(TAG, "Falha na requisição ao Gemini: " + erro.getMessage());

                        // Retry único em caso de falha de rede
                        if (!eRetry) {
                            Log.d(TAG, "Tentando novamente falha de rede...");
                            fazerRequisicaoComTentativas(requisicao, callback, true, tentativasRateLimit);
                        } else {
                            callback.aoErro("Não foi possível conectar ao assistente. Verifique sua conexão.");
                        }
                    }
                });
    }
}
