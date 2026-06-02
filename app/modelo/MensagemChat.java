package com.mindway.app.modelo;


// Pojo (Objeto Simples de Java) usado pelo Adaptador do Chat para saber "quem mandou o que" e "que horas foi"
public class MensagemChat {

    private long id;
    private String texto; // O texto cru recebido da API Gemini ou digitado pela pessoa
    private boolean isUsuario; // Flag vital (true = bolha azul do usuário, false = bolha verde da IA)
    private long timestamp;    // Data e Hora armazenado em milissegundos matemáticos (Epoch) para o App não bugar tentando calcular DateTime 

    public MensagemChat() {}

    public MensagemChat(long id, String texto, boolean isUsuario) {
        this.id = id;
        this.texto = texto;
        this.isUsuario = isUsuario;
        this.timestamp = System.currentTimeMillis(); // Congela o relógio na hora exata que isso for instanciado
    }

    // ─── Getters e Setters ───────────────────────────────────────────────────

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public boolean isUsuario() { return isUsuario; }
    public void setUsuario(boolean usuario) { isUsuario = usuario; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
