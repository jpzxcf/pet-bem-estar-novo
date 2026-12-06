package br.edu.ifrs.petbemestar.dominio;

public enum TipoServico {
    BANHO("Banho"),
    TOSA("Tosa"),
    BANHO_E_TOSA("Banho e Tosa"),
    CONSULTA("Consulta");

    private final String descricao;

    TipoServico(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
