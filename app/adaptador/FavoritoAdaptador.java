package com.mindway.app.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mindway.app.R;
import com.mindway.app.banco.entidade.RotaFavorita;
import com.mindway.app.util.FormatadorTexto;

import java.util.ArrayList;
import java.util.List;


// Manipula a aba/tela de locais salvos criando caixas (cards) dinâmicos da lista SQLite
public class FavoritoAdaptador extends RecyclerView.Adapter<FavoritoAdaptador.ViewHolder> {

    // Interfaces para mandar avisos "para cima" dizendo pro Fragmento agir quando alguém tocar nos botões do card
    public interface OnFavoritoRemovido {
        void aoRemoverFavorito(RotaFavorita favorito);
    }

    public interface OnFavoritoSelecionado {
        void aoSelecionarFavorito(RotaFavorita favorito);
    }

    private List<RotaFavorita> favoritos = new ArrayList<>();
    // Variáveis que seguram as funções injetadas pelo Fragmento que nos invocou
    private final OnFavoritoRemovido listenerRemocao;
    private final OnFavoritoSelecionado listenerSelecao;

    // Construtor obriga passar as ações de clique ao nascer
    public FavoritoAdaptador(OnFavoritoRemovido listenerRemocao, OnFavoritoSelecionado listenerSelecao) {
        this.listenerRemocao = listenerRemocao;
        this.listenerSelecao = listenerSelecao;
    }

    // Recebe e substitui a listagem anterior do banco por uma mais recente
    public void atualizarFavoritos(List<RotaFavorita> novosFavoritos) {
        this.favoritos = novosFavoritos != null ? novosFavoritos : new ArrayList<>();
        notifyDataSetChanged(); // Gatilho de re-desenho massivo
    }

    @NonNull
    @Override
    // Constrói o visual base sem colocar nenhum dado (Esqueleto)
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Encontra o item XML item_favorito para usarmos como balão base
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorito, parent, false);
        return new ViewHolder(view);
    }

    @Override
    // Amarra OS DADOS da memória com os Textos da tela de VERDADE na posição atual do scroll da pessoa
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RotaFavorita favorito = favoritos.get(position);

        holder.tvOrigem.setText(favorito.nomeOrigem);
        holder.tvDestino.setText(favorito.nomeDestino);
        // Aplica tradução matemática pra texto com m ou km "12.4 km"
        holder.tvDistancia.setText(FormatadorTexto.formatarDistancia(favorito.distanciaMetros));
        holder.tvTipo.setText(favorito.tipoRota.replace("_", " ")); // Trata caracteres do Enum sujos
        holder.tvData.setText(FormatadorTexto.formatarData(favorito.dataFavorito));

        // Acopla ação no card Inteiro (Seleção pra Ir) ou só na lixeirinhazinha (Remoção)
        holder.btnRemover.setOnClickListener(v -> listenerRemocao.aoRemoverFavorito(favorito));
        holder.itemView.setOnClickListener(v -> listenerSelecao.aoSelecionarFavorito(favorito));
    }

    @Override
    public int getItemCount() {
        return favoritos.size();
    }

    // Classe otimizadora que "segura as pontas" pros componentes e dispensa fazer "findViewById" repetitivo pro CPU.
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrigem, tvDestino, tvDistancia, tvTipo, tvData;
        ImageButton btnRemover;

        ViewHolder(View itemView) {
            super(itemView);
            tvOrigem = itemView.findViewById(R.id.tv_favorito_origem);
            tvDestino = itemView.findViewById(R.id.tv_favorito_destino);
            tvDistancia = itemView.findViewById(R.id.tv_favorito_distancia);
            tvTipo = itemView.findViewById(R.id.tv_favorito_tipo);
            tvData = itemView.findViewById(R.id.tv_favorito_data);
            btnRemover = itemView.findViewById(R.id.btn_remover_favorito);
        }
    }
}
