package com.mindway.app.banco.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mindway.app.banco.entidade.ProgressoEntidade;


// Interface (DAO) que rege a interação estrutural do banco com o placar do usuário
@Dao
public interface ProgressoDao {

    // Lê a única linha da tabela progresso (ID = 1). Retorna Reativo, ou seja, avisa os gráficos e textos de pontuação pra repintarem caso mude
    @Query("SELECT * FROM progresso WHERE id = 1")
    LiveData<ProgressoEntidade> observarProgresso();

    // Lê os pontos num método síncrono. Ideal para o Agente IA (Chat) buscar os dados internamente e enviar pro gemini.
    @Query("SELECT * FROM progresso WHERE id = 1")
    ProgressoEntidade buscarProgresso();

    // Insere, mas se já existir, ele reescreve os dados. A lógica do App força que só exista ID 1.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void salvar(ProgressoEntidade progresso);

    // Faz as manobras matemáticas no banco puro, evitando precisar carregar a classe de Progresso. Economia de CPU.
    @Query("UPDATE progresso SET total_pontos = total_pontos + :pontos WHERE id = 1")
    void adicionarPontos(int pontos);

    // Query dedicada para avisar ao banco que o usuário finalizou mais uma rota (soma 1 direto lá dentro SQLite).
    @Query("UPDATE progresso SET rotas_completas = rotas_completas + 1 WHERE id = 1")
    void incrementarRotasCompletas();
}
