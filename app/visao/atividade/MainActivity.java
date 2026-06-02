package com.mindway.app.visao.atividade;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mindway.app.R;


// A Tela Mãe ("Host") que segura e exibe todos os outros quadradinhos (Fragmentos) do App
public class MainActivity extends AppCompatActivity {

    // Gerenciador inteligente do Google que troca as abas sem precisar recarregar o app
    private NavController navController;
    // Aquela barra de botões na parte inferior da tela com os ícones (Mapa, Chat, Perfil)
    private BottomNavigationView navegacaoInferior;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // "Desenha" na tela do celular o XML activity_main
        setContentView(R.layout.activity_main);

        // Pesca a barra de navegação inferior criada lá no XML através da ID dela
        navegacaoInferior = findViewById(R.id.navegacao_inferior);

        // O 'NavHostFragment' é como se fosse um palco vazio de teatro. 
        // Ele vai trocando os atores (Fragmento Mapa, Fragmento Chat) conforme a pessoa clica embaixo.
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            // Pega o controle principal que sabe qual "teatro" está em cena
            navController = navHostFragment.getNavController();
            // Vincula magicamente o menu de baixo com a troca automática dos Fragmentos
            // (Sem precisar fazer 100 'IF's e onClickListeners)
            NavigationUI.setupWithNavController(navegacaoInferior, navController);
            // Sempre que o usuário mudar de tela, garante que a barra inferior continue visível, evitando que ela suma num bug
            navController.addOnDestinationChangedListener((controller, destino, args) ->
                    navegacaoInferior.setVisibility(View.VISIBLE));
        }

        // --- Código super importante para Design Moderno (Edge-to-Edge) ---
        // Aplica inset da barra de navegação virtual preta do sistema Android (aquela com o triângulo, bolinha e quadrado)
        // para que nosso Menu inferior seja "empurrado" pra cima e não sobreponha com o sistema do celular
        View navHost = findViewById(R.id.nav_host_fragment);
        // Pega a altura fixa da barra de navegação que nós declaramos
        int navItemHeightPx = getResources().getDimensionPixelSize(R.dimen.altura_bottom_navigation);

        // Sistema para que a tela não "quebre" esteticamente ao abrir o teclado ou nos novos celulares sem bordas
        ViewCompat.setOnApplyWindowInsetsListener(navegacaoInferior, (v, insets) -> {
            // Altura da barra de sistema (onde tem os botões de controle nativos Back, Home)
            int navBarHeight = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            // Altura do teclado caso tenha abrido (IME)
            int imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            
            // Oculta a barra inferior do nosso App se o teclado estiver aberto na tela
            if (imeHeight > 0) {
                v.setVisibility(View.GONE); // Esconde barra do App
                if (navHost != null) {
                    // Adiciona margem proporcional à do teclado para não sobrepor aos campos do NavHost
                    ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) navHost.getLayoutParams();
                    p.bottomMargin = imeHeight;
                    navHost.setLayoutParams(p);
                }
            } else {
                // Se o teclado fechou ou nem foi aberto, a barra do app volta a aparecer normalmente
                v.setVisibility(View.VISIBLE);
                // Dá um padding extra inferior somado ao tamanho do controle nativo do Android
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), navBarHeight);
                if (navHost != null) {
                    ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) navHost.getLayoutParams();
                    p.bottomMargin = navItemHeightPx + navBarHeight;
                    navHost.setLayoutParams(p);
                }
            }

            return insets; // Retorna os parâmetros ao sistema
        });
    }

    @Override
    // Método padrão interceptado para o botão de 'voltar' trabalhar sobre as janelas do NavigationController
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
