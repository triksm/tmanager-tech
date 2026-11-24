package br.com.tmanagertech.model;

public record Equipamento(int id, Cliente cliente, String tipo, String marca,
                          String modelo, String numeroSerie) {
    public Equipamento {
        if (cliente == null || tipo == null || tipo.isBlank() || marca == null
                || marca.isBlank() || modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("Cliente, tipo, marca e modelo são obrigatórios.");
        }
    }

    @Override
    public String toString() {
        return marca + " " + modelo + " - " + cliente.nome();
    }
}

