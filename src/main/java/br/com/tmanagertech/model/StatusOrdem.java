package br.com.tmanagertech.model;

public enum StatusOrdem {
    ABERTA("Aberta"),
    EM_ANALISE("Em análise"),
    AGUARDANDO_APROVACAO("Aguardando aprovação"),
    EM_MANUTENCAO("Em manutenção"),
    FINALIZADA("Finalizada"),
    ENTREGUE("Entregue");

    private final String descricao;

    StatusOrdem(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

