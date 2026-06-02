package com.mindway.app.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mindway.app.R;
import com.mindway.app.modelo.Conquista;

import java.util.ArrayList;
import java.util.List;


// Transforma os dados das Conquistas/Badges (troféus) da gamificação em uma lista Grid/Cards visuais
public class ConquistaAdaptador extends RecyclerView.Adapter<ConquistaAdaptador.ViewHolder> {

    // Guarda a listagem de troféus atual que a tela precisa mostrar
    private List<Conquista> conquistas = new ArrayList<>();

    // Recebe e desenha de imediato a tela caso consigamos uma nova conquista recém resgatada
    public void atualizarConquistas(List<Conquista> novasConquistas) {
        this.conquistas = novasConquistas != null ? novasConquistas : new ArrayList<>();
        notifyDataSetChanged(); // Alerta aos quadros já feitos p/ se repintarem
    }

    @NonNull
    @Override
    // Cria o quadro cru sem texto para receber as coisas do troféu
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conquista, parent, false);
        return new ViewHolder(view);
    }

    @Override
    // Insere título, pontuação exigida, e trava visualmente caso o usuário AINDA não tenha desbloqueado
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Conquista conquista = conquistas.get(position);

        holder.tvTitulo.setText(conquista.getTitulo()); // Ex: "Veterano Noturno"
        holder.tvPontos.setText(conquista.getPontosNecessarios() + " pts"); // "5000 pts"

        if (conquista.isDesbloqueada()) {
            // Conquista desbloqueada — Cor viva e removemos qualquer sombra/cadeado dela
            holder.overlayBloqueado.setVisibility(View.GONE);
            holder.ivCadeado.setVisibility(View.GONE);
            holder.ivIcone.setAlpha(1.0f); // Sem transparência
            holder.itemView.setAlpha(1.0f);
        } else {
            // Conquista bloqueada — aplica película cinza "locked" pra ele não clicar
            holder.overlayBloqueado.setVisibility(View.VISIBLE);
            holder.ivCadeado.setVisibility(View.VISIBLE);
            holder.ivIcone.setAlpha(0.4f); // Imagem fica opaca
            holder.itemView.setAlpha(0.75f);
        }

        // Ícone do badge — provisoriamente usa Estrela nativa do Android pra todo mundo
        holder.ivIcone.setImageResource(android.R.drawable.btn_star_big_on);
    }

    @Override
    public int getItemCount() {
        return conquistas.size();
    }

    // Estrutura p/ evitar gargalos buscando R.id... no List enquanto usuário arrasta a tela rápido
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcone;
        ImageView ivCadeado;
        View overlayBloqueado;
        TextView tvTitulo;
        TextView tvPontos;

        ViewHolder(View itemView) {
            super(itemView);
            ivIcone = itemView.findViewById(R.id.iv_badge_icone);
            ivCadeado = itemView.findViewById(R.id.iv_cadeado);
            overlayBloqueado = itemView.findViewById(R.id.overlay_bloqueado);
            tvTitulo = itemView.findViewById(R.id.tv_badge_titulo);
            tvPontos = itemView.findViewById(R.id.tv_badge_pontos);
        }
    }
}
