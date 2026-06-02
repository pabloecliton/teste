package com.mindway.app.controlador;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.mindway.app.R;


// Gerencia toda a parte de Login Seguro usando OAuth 2.0 e Google Firebase
public class AutenticacaoControlador extends AndroidViewModel {

    private static final String TAG = "MindWay-Auth";

    // Controlador nativo de usuários do banco Firebase
    private final FirebaseAuth mAuth;
    // Controlador de pop-up "Fazer Login com Google" do aparelho
    private final GoogleSignInClient mGoogleSignInClient;

    // Entidade reativa que guarda o estado "Logado/Deslogado". A tela de Perfil fica checando essa variável.
    private final MutableLiveData<FirebaseUser> _usuario = new MutableLiveData<>();
    public final LiveData<FirebaseUser> usuario = _usuario;

    // Emite erros para a tela exibir avisos de Toast no front
    private final MutableLiveData<String> _erro = new MutableLiveData<>();
    public final LiveData<String> erro = _erro;

    public AutenticacaoControlador(@NonNull Application application) {
        super(application);
        // Inicializa conexão com o servidor de Logins
        mAuth = FirebaseAuth.getInstance();

        // Configura a janela de pedir conta do Google
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                // "default_web_client_id" é uma chave secreta injetada magicamente pelo google-services.json no build
                .requestIdToken(application.getString(R.string.default_web_client_id))
                .requestEmail() // Pede acesso ao email da conta Google do aparelho
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(application, gso);

        // Se o usuário fechou o App e abriu no dia seguinte, recupera a sessão já existente da RAM.
        _usuario.setValue(mAuth.getCurrentUser());
    }

    // Pega a 'Ação Especial' que invoca aquela janela do Google por cima da nossa no Android
    public Intent getSignInIntent() {
        return mGoogleSignInClient.getSignInIntent();
    }

    // O Android joga pra nós o resultado do Pop-Up depois do usuário aceitar pôr a senha
    public void processarResultadoLogin(Intent data) {
        // Tenta destrinchar os dados brutos recebidos da Janela do Sistema
        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            // Empacota o passaporte pra ser validado no servidor do Firebase
            AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
            mAuth.signInWithCredential(credential)
                    .addOnCompleteListener(authTask -> {
                        // Se bateu tudo certo na Web...
                        if (authTask.isSuccessful()) {
                            Log.d(TAG, "Login Google OK: " + mAuth.getCurrentUser().getEmail());
                            // Manda os dados na variável que a tela está Escutando e Atualiza pro modo Online
                            _usuario.postValue(mAuth.getCurrentUser());
                        } else {
                            // Houve alguma falha de sincronização de tokens
                            String msg = "Falha no login";
                            if (authTask.getException() != null) msg += ": " + authTask.getException().getMessage();
                            Log.e(TAG, msg);
                            _erro.postValue(msg);
                        }
                    });
        } catch (ApiException e) { // Trata se o cara fechou a janela ou perdeu conexão bem na hora
            Log.e(TAG, "Google Sign-In falhou", e);
            _erro.postValue("Erro Google Sign-In: " + e.getStatusCode());
        }
    }

    // Desconecta localmente e remotamente
    public void logout() {
        mAuth.signOut(); // Zera o registro interno do projeto
        mGoogleSignInClient.signOut().addOnCompleteListener(task -> { // Zera Cache do serviço Play Services
            Log.d(TAG, "Logout realizado");
            _usuario.postValue(null); // Emite variavel Vazia -> A tela voltará ao modo Desconectado Offline.
        });
    }

    // Usado pra pegar as fotos de perfil e nomes
    public FirebaseUser getUsuarioAtual() {
        return mAuth.getCurrentUser();
    }
}
