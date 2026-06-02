package com.mindway.app.controlador;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.mindway.app.modelo.MensagemChat;
import com.mindway.app.modelo.RotaCalculada;
import com.mindway.app.repositorio.GeminiRepositorio;
import com.mindway.app.util.FormatadorTexto;
import com.mindway.app.util.CalculadorSustentabilidade;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;


// ViewModel responsável por gerenciar a conversa com a IA Luna. 
// A Tela interage apenas com este Controlador, sem encostar nas APIs reais.
public class ChatControlador extends ViewModel {

    private static final String TAG = "MindWay-ChatCtrl";

    // Matriz de dados reativa mantendo o histórico de conversa
    private final MutableLiveData<List<MensagemChat>> _mensagens = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<MensagemChat>> mensagens = _mensagens;

    // Controla aquele botão de "Carregando/Digitando..." pra bloquear spam do usuário
    private final MutableLiveData<Boolean> _carregandoResposta = new MutableLiveData<>(false);
    public final LiveData<Boolean> carregandoResposta = _carregandoResposta;

    // Dispara Evento de erro (Snackbars na tela) caso o servidor recuse o bot.
    private final MutableLiveData<String> _erroChat = new MutableLiveData<>();
    public final LiveData<String> erroChat = _erroChat;

    // Motor real que sabe fazer os requests HTTP
    private final GeminiRepositorio geminiRepo = new GeminiRepositorio();
    // Contador seguro contra Threadings concorrendo id
    private final AtomicLong contadorId = new AtomicLong(0);

    public ChatControlador() {
        // Mensagem de boas-vindas da Luna estática injetada logo que o fragmento se abre
        adicionarMensagemIA("Olá! Sou a Luna 🌿, sua assistente de mobilidade sustentável. " +
                "Posso ajudar com dicas de rotas verdes, explicar cálculos de CO₂ e calorias, " +
                "e responder dúvidas sobre sustentabilidade urbana. Como posso ajudar?");
    }

    // Ação engatilhada quando o botão "Enviar" é pressionado. Recebe por parâmetro o contexto dinâmico da tela do Mapa.
    public void enviarMensagem(String texto, RotaCalculada rotaAtual, com.mindway.app.modelo.DadosClima climaAtual) {
        if (texto == null || texto.trim().isEmpty()) return;

        // Bota o balão azul do Usuário imediatamente no chat
        adicionarMensagemUsuario(texto.trim());
        // Ativa o ícone de carregando
        _carregandoResposta.setValue(true);

        // Monta texto longo escondido onde o App relata ao Gemini o que está acontecendo localmente
        StringBuilder contextoConstruido = new StringBuilder();
        if (rotaAtual != null) {
            contextoConstruido.append(String.format(
                    "Rota atual: %s | Distância: %s | Duração: %s | CO₂ evitado: %s | Calorias: %s | Pontos: %d\n",
                    rotaAtual.getTipo().getRotulo(), // Ex: "Rota Verde"
                    FormatadorTexto.formatarDistancia(rotaAtual.getDistanciaTotal()),
                    FormatadorTexto.formatarDuracao(rotaAtual.getDuracaoTotal()),
                    CalculadorSustentabilidade.formatarCO2(rotaAtual.getCo2Evitado()), // Ex: "15 Kg"
                    FormatadorTexto.formatarCalorias(rotaAtual.getCaloriasQueimadas()),
                    rotaAtual.getPontosGanhos()
            ));
            
            // Passa para a IA entender linha por linha por onde o usuário está passando
            contextoConstruido.append("Roteiro passo a passo da rota escolhida:\n");
            for (com.mindway.app.modelo.SegmentoRota seg : rotaAtual.getSegmentos()) {
                contextoConstruido.append("- ").append(seg.getTipoModal().getRotulo())
                    .append(" (").append(FormatadorTexto.formatarDistancia(seg.getDistancia())).append(")\n");
            }
        }
        
        // Passa para a IA que está Frio ou Chovendo
        if (climaAtual != null) {
            contextoConstruido.append("\nClima neste momento no local: ")
                .append(climaAtual.getDescricao())
                .append(", ").append(FormatadorTexto.formatarTemperatura(climaAtual.getTemperatura()))
                .append("\n");
        }

        Log.d(TAG, "Enviando para Gemini: " + texto);

        // Executa do repositório enviando toda a sopa de letrinhas (Contexto + Pergunta Final). 
        // Implementa a devolução da Resposta da Interface Callback no próprio parâmetro.
        geminiRepo.enviarMensagem(texto.trim(), contextoConstruido.toString(), new RepositorioCallback<String>() {
            @Override
            public void aoSucesso(String resposta) {
                _carregandoResposta.postValue(false); // Oculta aviso 'A IA está digitando'
                adicionarMensagemIA(resposta); // Cria balão verde da AI
                Log.d(TAG, "Resposta da Luna recebida");
            }

            @Override
            public void aoErro(String mensagemErro) {
                // Caiu Internet ou Quota limite de uso do Google acabou
                _carregandoResposta.postValue(false);
                _erroChat.postValue(mensagemErro);
                Log.e(TAG, "Erro na resposta do Gemini: " + mensagemErro);
            }
        });
    }

    // Auxiliar pro FrontEnd "abaixar" os avisos Snackbars depois de serem lidos
    public void limparErro() {
        _erroChat.setValue(null);
    }

    // Zera o histórico e simula reinício do chat "Sair e Voltar"
    public void limparConversa() {
        List<MensagemChat> novaLista = new ArrayList<>();
        _mensagens.setValue(novaLista);
        adicionarMensagemIA("Conversa reiniciada. Como posso ajudar com sua mobilidade sustentável?");
        Log.d(TAG, "Conversa limpa");
    }

    private void adicionarMensagemUsuario(String texto) {
        MensagemChat msg = new MensagemChat(contadorId.incrementAndGet(), texto, true); // true = foi usuário que mandou
        adicionarNaLista(msg);
    }

    private void adicionarMensagemIA(String texto) {
        MensagemChat msg = new MensagemChat(contadorId.incrementAndGet(), texto, false); // false = foi a API (Luna)
        adicionarNaListaPost(msg);
    }

    // Subtitui a lista de interface principal sem ser forçada a esperar via 'PostValue'.
    private void adicionarNaLista(MensagemChat msg) {
        List<MensagemChat> lista = new ArrayList<>(
                _mensagens.getValue() != null ? _mensagens.getValue() : new ArrayList<>()
        );
        lista.add(msg);
        _mensagens.setValue(lista);
    }

    // Usado em Threads Assíncronas vindas da Internet para atualizar dados seguros para UI.
    private void adicionarNaListaPost(MensagemChat msg) {
        List<MensagemChat> lista = new ArrayList<>(
                _mensagens.getValue() != null ? _mensagens.getValue() : new ArrayList<>()
        );
        lista.add(msg);
        _mensagens.postValue(lista);
    }
}
