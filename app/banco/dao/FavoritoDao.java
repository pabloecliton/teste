package com.mindway.app.banco.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.mindway.app.banco.entidade.RotaFavorita;

import java.util.List;


// Objeto de Acesso a Dados (DAO): Define QUAIS e COMO comandos SQL são executados para salvar Rotas ("Favoritos")
@Dao
public interface FavoritoDao {

    // Seleciona todas as rotas da tabela de favoritos ordenando pela data que foi adicionada (mais nova 1º)
    // O retorno em LiveData faz a lista de Favoritos da tela atualizar sozinha sempre que uma rota for incluída!
    @Query("SELECT * FROM favoritos ORDER BY data_favorito DESC")
    LiveData<List<RotaFavorita>> observarTodos();

    // Mesma busca da de cima, só que "parada" (Síncrona), usada quando o sistema precisa ver a lista internamente sem envolver interface
    @Query("SELECT * FROM favoritos ORDER BY data_favorito DESC")
    List<RotaFavorita> buscarTodos();

    // Comando nativo do room para INSERT. "REPLACE" indica que, se já houver um favorito com mesmo ID, ele subistitui pra n dar crash.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void inserir(RotaFavorita favorito);

    // Comando de Delete que deleta uma RotaFavorita inteira enviada por quem chamou
    @Delete
    void remover(RotaFavorita favorito);

    // SQL básico que retorna apenas a quantidade matemática de quantas rotas estão registradas no local, usado na Gamificação (Pts)
    @Query("SELECT COUNT(*) FROM favoritos")
    int contarTotal();
}
