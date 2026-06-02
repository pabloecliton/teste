package com.mindway.app.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mindway.app.R;
import com.mindway.app.modelo.MensagemChat;
import com.mindway.app.util.FormatadorTexto;

import java.util.ArrayList;
import java.util.List;


// Classe responsável por desenhar a lista de mensagens no bate-papo.
public class ChatAdaptador extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    // Constantes usadas para diferenciar se a mensagem no feed é sua (direita) ou do Bot (esquerda)
    private static final int TIPO_USUARIO = 0;
    private static final int TIPO_IA = 1;

    // Matriz de dados contendo o histórico que será renderizado na tela
    private List<MensagemChat> mensagens = new ArrayList<>();

    // Chamado pelo Controlador sempre que chega uma nova mensagem para "re-printar" a lista
    public void atualizarMensagens(List<MensagemChat> novasMensagens) {
        this.mensagens = novasMensagens != null ? novasMensagens : new ArrayList<>();
        notifyDataSetChanged(); // Avisa ao núcleo gráfico que houve mudança e ele desenha de novo
    }

    @Override
    // Metodo nativo da classe Pai: define se o item da posição atual é Bot ou Humano
    public int getItemViewType(int position) {
        return mensagens.get(position).isUsuario() ? TIPO_USUARIO : TIPO_IA;
    }

    @NonNull
    @Override
    // Cria fisicamente a caixinha (layout) da mensagem quando a tela precisa de uma nova
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        // Analisa o retorno do getItemViewType e infla o XML correto
        if (viewType == TIPO_USUARIO) {
            // Desenha a bolha azul do lado direito (usuário)
            View view = inflater.inflate(R.layout.item_mensagem_usuario, parent, false);
            return new ViewHolderUsuario(view);
        } else {
            // Desenha a bolha verde/cinza do lado esquerdo (IA - Luna)
            View view = inflater.inflate(R.layout.item_mensagem_ia, parent, false);
            return new ViewHolderIA(view);
        }
    }

    @Override
    // Pega o dado real (texto, hora) da classe Modelo e insere na Caixinha gráfica criada
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MensagemChat msg = mensagens.get(position);
        // Formata o timestamp longo (16843431...) para horário legível ex: "14:30"
        String hora = FormatadorTexto.formatarHora(msg.getTimestamp());

        // Confere de quem foi a bolha gráfica que o sistema selecionou pra reciclar
        if (holder instanceof ViewHolderUsuario) {
            ViewHolderUsuario h = (ViewHolderUsuario) holder;
            h.tvTexto.setText(msg.getTexto());
            h.tvHora.setText(hora);
        } else if (holder instanceof ViewHolderIA) {
            ViewHolderIA h = (ViewHolderIA) holder;
            h.tvTexto.setText(msg.getTexto());
            h.tvHora.setText(hora);
        }
    }

    @Override
    // Informa ao Android exatamente quantas fileiras a lista vai ter
    public int getItemCount() {
        return mensagens.size();
    }

    // Estrutura que guarda (cache) as referências dos IDs do XML do Balão Humano pra ser mais leve
    static class ViewHolderUsuario extends RecyclerView.ViewHolder {
        TextView tvTexto, tvHora;

        ViewHolderUsuario(View itemView) {
            super(itemView);
            tvTexto = itemView.findViewById(R.id.tv_texto_usuario);
            tvHora = itemView.findViewById(R.id.tv_hora_usuario);
        }
    }

    // Estrutura que guarda (cache) as referências dos IDs do Balão IA Luna pra memória não travar
    static class ViewHolderIA extends RecyclerView.ViewHolder {
        TextView tvTexto, tvHora;

        ViewHolderIA(View itemView) {
            super(itemView);
            tvTexto = itemView.findViewById(R.id.tv_texto_ia);
            tvHora = itemView.findViewById(R.id.tv_hora_ia);
        }
    }
}
