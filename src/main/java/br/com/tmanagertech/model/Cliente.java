package br.com.tmanagertech.model;

public record Cliente(int id, String nome, String telefone, String email) {
    public Cliente {
        if (nome == null || nome.isBlank() || telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Nome e telefone são obrigatórios.");
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}

