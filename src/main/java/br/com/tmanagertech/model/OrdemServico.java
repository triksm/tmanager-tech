package br.com.tmanagertech.model;

import java.time.LocalDate;

public class OrdemServico {
    private final int id;
    private final Equipamento equipamento;
    private final Tecnico tecnico;
    private final LocalDate dataAbertura;
    private final String problemaRelatado;
    private StatusOrdem status;

    public OrdemServico(int id, Equipamento equipamento, Tecnico tecnico,
                        LocalDate dataAbertura, String problemaRelatado) {
        if (equipamento == null || tecnico == null || dataAbertura == null
                || problemaRelatado == null || problemaRelatado.isBlank()) {
            throw new IllegalArgumentException("Todos os dados da ordem são obrigatórios.");
        }
        this.id = id;
        this.equipamento = equipamento;
        this.tecnico = tecnico;
        this.dataAbertura = dataAbertura;
        this.problemaRelatado = problemaRelatado;
        this.status = StatusOrdem.ABERTA;
    }

    public int getId() { return id; }
    public Equipamento getEquipamento() { return equipamento; }
    public Tecnico getTecnico() { return tecnico; }
    public LocalDate getDataAbertura() { return dataAbertura; }
    public String getProblemaRelatado() { return problemaRelatado; }
    public StatusOrdem getStatus() { return status; }
    public void setStatus(StatusOrdem status) { this.status = status; }
}

