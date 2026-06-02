package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.DtosSPTrans;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


// O Repositório é a "Secretaria". O Controlador (ViewModel) pede coisas (ex: "Me dá a posição do bus!"),
// o Repositório vai na gaveta (Banco de Dados Local) ou liga pro fornecedor (Retrofit) e entrega pronto.
public class SPTransRepositorio {

    private static final String TAG = "MindWay-SPTrans";

    // Guarda se já destrancamos a roleta da prefeitura nessa sessão. Evita ficar logando a cada busca.
    private boolean autenticado = false;

    // Função que acorda a API do SPTrans mandando nossa senha (Token).
    // RepositorioCallback é o "Plaquinha de Retorno" (Avisa a tela quando a internet respondeu assincronamente).
    public void autenticar(RepositorioCallback<Boolean> callback) {
        if (autenticado) {
            callback.aoSucesso(true); // Já tô logado, pode seguir o jogo.
            return;
        }

        Log.d(TAG, "Autenticando na API SPTrans...");

        ClienteRetrofit.getServicoSPTrans()
                .autenticar(ConstantesApp.TOKEN_SPTRANS)
                .enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call, Response<Boolean> resposta) {
                        if (resposta.isSuccessful() && Boolean.TRUE.equals(resposta.body())) {
                            autenticado = true;
                            Log.d(TAG, "Autenticação SPTrans bem-sucedida");
                            callback.aoSucesso(true);
                        } else {
                            Log.w(TAG, "Falha na autenticação SPTrans — verifique o token");
                            callback.aoErro("Falha na autenticação SPTrans. Verifique o token configurado.");
                        }
                    }

                    @Override
                    public void onFailure(Call<Boolean> call, Throwable erro) {
                        Log.e(TAG, "Erro ao autenticar SPTrans: " + erro.getMessage());
                        callback.aoErro("Não foi possível conectar à API SPTrans.");
                    }
                });
    }

    
    public void buscarLinhas(String busca, RepositorioCallback<List<DtosSPTrans.LinhaOnibus>> callback) {
        if (!autenticado) {
            autenticar(new RepositorioCallback<Boolean>() {
                @Override
                public void aoSucesso(Boolean resultado) {
                    realizarBuscaLinhas(busca, callback);
                }

                @Override
                public void aoErro(String mensagemErro) {
                    callback.aoErro(mensagemErro);
                }
            });
        } else {
            realizarBuscaLinhas(busca, callback);
        }
    }

    
    public void buscarPosicoes(int codigoLinha,
                               RepositorioCallback<DtosSPTrans.RespostaPosicaoLinha> callback) {
        Log.d(TAG, "Buscando posições da linha: " + codigoLinha);

        ClienteRetrofit.getServicoSPTrans()
                .buscarPosicoes(codigoLinha)
                .enqueue(new Callback<DtosSPTrans.RespostaPosicaoLinha>() {
                    @Override
                    public void onResponse(Call<DtosSPTrans.RespostaPosicaoLinha> call,
                                           Response<DtosSPTrans.RespostaPosicaoLinha> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null) {
                            int numVeiculos = resposta.body().veiculos != null
                                    ? resposta.body().veiculos.size() : 0;
                            Log.d(TAG, numVeiculos + " veículos encontrados na linha " + codigoLinha);
                            callback.aoSucesso(resposta.body());
                        } else {
                            callback.aoErro("Sem dados de posição para esta linha.");
                        }
                    }

                    @Override
                    public void onFailure(Call<DtosSPTrans.RespostaPosicaoLinha> call, Throwable erro) {
                        Log.e(TAG, "Erro ao buscar posições SPTrans: " + erro.getMessage());
                        callback.aoErro("Erro ao obter posição dos ônibus.");
                    }
                });
    }

    private void realizarBuscaLinhas(String busca,
                                     RepositorioCallback<List<DtosSPTrans.LinhaOnibus>> callback) {
        Log.d(TAG, "Buscando linhas SPTrans: " + busca);

        ClienteRetrofit.getServicoSPTrans()
                .buscarLinhas(busca)
                .enqueue(new Callback<List<DtosSPTrans.LinhaOnibus>>() {
                    @Override
                    public void onResponse(Call<List<DtosSPTrans.LinhaOnibus>> call,
                                           Response<List<DtosSPTrans.LinhaOnibus>> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null) {
                            Log.d(TAG, resposta.body().size() + " linhas encontradas para: " + busca);
                            callback.aoSucesso(resposta.body());
                        } else {
                            callback.aoSucesso(new ArrayList<>());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<DtosSPTrans.LinhaOnibus>> call, Throwable erro) {
                        Log.e(TAG, "Erro ao buscar linhas SPTrans: " + erro.getMessage());
                        callback.aoErro("Erro ao buscar linhas de ônibus.");
                    }
                });
    }
}
