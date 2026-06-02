package com.mindway.app.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mindway.app.R;
import com.mindway.app.modelo.PontoInteresse;

import java.util.ArrayList;
import java.util.List;


// Converte uma Lista em Memória (PontoInteresse) em Bloquinhos Visuais de tela mostrando paradas e pontos úteis
public class POIAdaptador extends RecyclerView.Adapter<POIAdaptador.ViewHolder> {

    // Contrato usado para dar "aviso" que a pessoa tocou em um item específico.
    public interface OnPOIClicado {
        void aoClicarPOI(PontoInteresse poi);
    }

    private List<PontoInteresse> pois = new ArrayList<>();
    private final OnPOIClicado listener;

    public POIAdaptador(OnPOIClicado listener) {
        this.listener = listener;
    }

    // Chamado pelo Controlador sempre que a rede ou mapa devolvem novos pontos (ex: achou farmacias)
    public void atualizarPOIs(List<PontoInteresse> novosPOIs) {
        this.pois = novosPOIs != null ? novosPOIs : new ArrayList<>();
        notifyDataSetChanged(); // Avisa ao núcleo para refazer todos os itens
    }

    @NonNull
    @Override
    // Fabricante dos bloquinhos XML (R.layout.item_poi) base lineares.
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_poi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    // Aqui injetamos os Dados Reais (Nome da Farmácia e sua Categoria) no Card Reutilizado (ReclicledView)
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PontoInteresse poi = pois.get(position);
        holder.tvNome.setText(poi.getNome());
        holder.tvCategoria.setText(poi.getCategoria().getRotulo());

        // Ícone baseado na categoria do POI, para colocar a imagem respectiva na interface
        int iconeResId = obterIconeCategoria(poi);
        holder.ivIcone.setImageResource(iconeResId);

        // Deixa todo o quadradinho sensível ao toque, invocando a interface definida acima
        holder.itemView.setOnClickListener(v -> listener.aoClicarPOI(poi));
    }

    @Override
    // Dizemos à tela que o card "tem tamanho X, não tente desenhar X+1 se não dá Crash"
    public int getItemCount() {
        return pois.size();
    }

    // Pequeno método ajudante que troca logicamente a foto do ícone baseado na Enum do Enum
    private int obterIconeCategoria(PontoInteresse poi) {
        switch (poi.getCategoria()) {
            case BEBEDOURO:        return com.mindway.app.R.drawable.ic_bebedouro;
            case BANHEIRO:         return com.mindway.app.R.drawable.ic_banheiro;
            case BANCO_DESCANSO:   return com.mindway.app.R.drawable.ic_descanso;
            case FARMACIA:         return com.mindway.app.R.drawable.ic_farmacia;
            case BIKE_COMPARTILHADA: return com.mindway.app.R.drawable.ic_bike_map;
            case METRO:            return com.mindway.app.R.drawable.ic_metro_map;
            case TERMINAL:         return com.mindway.app.R.drawable.ic_onibus_map;
            case REFERENCIA: default: return com.mindway.app.R.drawable.ic_poi_map;
        }
    }

    // Cache interno, previne ficar procurando onde está a imagem ou título a cada rolagem de tela.
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcone;
        TextView tvNome;
        TextView tvCategoria;

        ViewHolder(View itemView) {
            super(itemView);
            ivIcone = itemView.findViewById(R.id.iv_icone_poi);
            tvNome = itemView.findViewById(R.id.tv_nome_poi);
            tvCategoria = itemView.findViewById(R.id.tv_categoria_poi);
        }
    }
}
