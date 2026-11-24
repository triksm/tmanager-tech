package br.com.tmanagertech.model;

public record Tecnico(int id, String nome, String especialidade, String telefone) {
    @Override
    public String toString() {
        return nome + " - " + especialidade;
    }
}

