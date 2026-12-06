package br.edu.ifrs.petbemestar.dominio;

public enum StatusAtendimento {
    MARCADO("Marcado"),
    REALIZADO("Realizado"),
    DESMARCADO("Desmarcado"),
    FALTOU("Faltou");

    private final String descricao;

    StatusAtendimento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
