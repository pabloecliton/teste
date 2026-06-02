package com.mindway.app.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mindway.app.R;
import com.mindway.app.modelo.LocalMapa;

import java.util.ArrayList;
import java.util.List;


// A lista drop-down (Auto-complete) que aparece quando usuário digita na busca do "Para Onde Vamos"
public class SugestaoEnderecoAdaptador extends RecyclerView.Adapter<SugestaoEnderecoAdaptador.ViewHolder> {

    // Regra (Listener) pra avisar ao Frag de Mapa qual endereço o cliente escolheu na listinha
    public interface OnSugestaoSelecionada {
        void aoSelecionarSugestao(LocalMapa local);
    }

    private List<LocalMapa> sugestoes = new ArrayList<>();
    private final OnSugestaoSelecionada listener;

    public SugestaoEnderecoAdaptador(OnSugestaoSelecionada listener) {
        this.listener = listener;
    }

    // Recebe do OpenStreet/Nominatim a lista nova de ruas compatíveis e redesenha na tela
    public void atualizarSugestoes(List<LocalMapa> novasSugestoes) {
        this.sugestoes = novasSugestoes != null ? novasSugestoes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    // Construtor do retângulo gráfico individual da linha de sugestão (XML: item_sugestao_endereco)
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sugestao_endereco, parent, false);
        return new ViewHolder(view);
    }

    @Override
    // Cola o Nome ("Rua XV") e o Completo ("Curitiba - PR") nos campos na vez que o card aparecer
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LocalMapa local = sugestoes.get(position);
        holder.tvNome.setText(local.getNome()); // Linha de cima forte do endereço
        holder.tvEndereco.setText(local.getEnderecoCompleto()); // Subtítulo mais fraco do bairro/cidade
        // Acopla o clique do card inteiro, devolvendo o Obj "LocalMapa" inteiro com as Lat/Lon e Textos ao mapa
        holder.itemView.setOnClickListener(v -> listener.aoSelecionarSugestao(local));
    }

    @Override
    public int getItemCount() {
        return sugestoes.size();
    }

    // Performance da Memória para não re-pegar toda vez os IDs do Nome e do Endereço
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome;
        TextView tvEndereco;

        ViewHolder(View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tv_nome_local);
            tvEndereco = itemView.findViewById(R.id.tv_endereco_local);
        }
    }
}
