package com.mindway.app.visao.fragmento;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;

import com.google.android.material.snackbar.Snackbar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mindway.app.R;
import com.mindway.app.adaptador.ChatAdaptador;
import com.mindway.app.controlador.ChatControlador;
import com.mindway.app.controlador.MapaControlador;
import com.mindway.app.modelo.RotaCalculada;
import com.mindway.app.util.Resultado;


// O Pedaço de Tela (Fragment) responsavel pela conversa estilo WhatsApp com a inteligência Luna
public class ChatFragment extends Fragment {

    private RecyclerView rvMensagens; // Lista com bolhas de rolar
    private EditText etMensagem; // Campo onde a pessoa digita embaixo
    private FloatingActionButton fabEnviar; // Botão verdinho redondo de "Aviãozinho de papel"
    private ProgressBar progressChat; // Aquela bolinha rodando de "- Luna está digitando..."

    private ChatControlador chatControlador;
    private MapaControlador mapaControlador;
    private ChatAdaptador adaptador;

    private RotaCalculada rotaAtual = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // "Sopra vida" transformando o XML visual feito pelo designer em um Objeto Java manipulável
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Previne que as bolhas do chat entrem embaixo da Câmera frontal ou Barra do Wi-fi do celular da pessoa
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(v.getPaddingLeft(), top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });

        // 1 Tela possui 1 ViewModel, certo? E como passamos uma rota feita na Tela de Mapa pra Tela de Chat?
        // O escopo do `RequireActivity()` faz com que o Chat leia o ViewModel da Tela que não é dele, interceptando os dados!
        chatControlador = new ViewModelProvider(this).get(ChatControlador.class);
        mapaControlador = new ViewModelProvider(requireActivity()).get(MapaControlador.class);

        inicializarViews(view);
        configurarRecyclerView();
        configurarInputMensagem();
        configurarBotaoEnviar();
        observarControladores();
    }

    private void inicializarViews(View view) {
        rvMensagens = view.findViewById(R.id.rv_mensagens_chat);
        etMensagem = view.findViewById(R.id.et_mensagem);
        fabEnviar = view.findViewById(R.id.fab_enviar_mensagem);
        progressChat = view.findViewById(R.id.progress_chat);
    }

    private void configurarRecyclerView() {
        adaptador = new ChatAdaptador();
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(true); // Estilo WhatsApp: As bolhas nascem por baixo e empurram as outras pra cima
        rvMensagens.setLayoutManager(layoutManager);
        rvMensagens.setAdapter(adaptador);
    }

    private void configurarInputMensagem() {
        // Desativa o botão verdinho de envio quando a pessoa não digitou nada
        fabEnviar.setEnabled(false);
        // O TextWatcher fica "Espionando" toda letra apertada pra ver se habilita o aviãozinho
        etMensagem.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence texto, int st, int b, int cnt) {
                fabEnviar.setEnabled(texto.length() > 0);
            }
        });
    }

    private void configurarBotaoEnviar() {
        fabEnviar.setOnClickListener(v -> {
            String texto = etMensagem.getText().toString().trim();
            if (!texto.isEmpty()) {
                etMensagem.getText().clear(); // Apaga a caixa onde a pessoa teclou (Limpa a tela p prox msg)
                // Acha o clima atual e a rua injetada do mapa pra passar pra I.A como parâmetro invisível
                chatControlador.enviarMensagem(texto, rotaAtual, mapaControlador.dadosClima.getValue());
            }
        });
    }

    private void observarControladores() {
        // ViewModel do Android. Ele fica "escutando" a gaveta "mensagens". 
        // Quando a IA responde (adiciona +1 na gaveta), isso aqui dispara sozinho!
        chatControlador.mensagens.observe(getViewLifecycleOwner(), mensagens -> {
            adaptador.atualizarMensagens(mensagens); // Refaz a lista com a bolha da I.A
            // Scrolla automaticamente para a última mensagem nova (Abaixo) pro usuário ler
            if (!mensagens.isEmpty()) {
                rvMensagens.scrollToPosition(mensagens.size() - 1);
            }
        });

        // Mostra a Bolinha do "Luna está pensando..." 
        chatControlador.carregandoResposta.observe(getViewLifecycleOwner(), carregando -> {
            progressChat.setVisibility(carregando ? View.VISIBLE : View.GONE);
            // Bloqueia o "Enviar" para o cara não mandar 50 msgs enquanto a Luna processa a primeira 
            fabEnviar.setEnabled(!carregando && etMensagem.getText().length() > 0);
        });

        // Se a Net cair, sobe a barrinha preta (Snackbar) de Erro vermelha
        chatControlador.erroChat.observe(getViewLifecycleOwner(), erro -> {
            if (erro != null && !erro.isEmpty()) {
                Snackbar.make(requireView(), erro, Snackbar.LENGTH_LONG).show();
                chatControlador.limparErro(); // Limpa o erro pra não ficar piscando pra sempre ao bugar a tela
            }
        });

        // Observa a rota atual do MAPA (que tá na outra aba!) para contextualizar as respostas da Luna secretamente
        mapaControlador.rotaAtual.observe(getViewLifecycleOwner(), resultado -> {
            if (resultado != null && resultado.isSucesso()) {
                rotaAtual = resultado.getDados();
            }
        });
    }
}
