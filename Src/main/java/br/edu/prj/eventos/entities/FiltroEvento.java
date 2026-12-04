package br.edu.prj.eventos.entities;

import java.time.LocalDate;

/** Critérios de pesquisa de eventos. Todos os campos são opcionais. */
public class FiltroEvento {

    /** Ordenações disponíveis na tela (lista fechada: nunca vem de texto digitado). */
    public enum Ordenacao {
        DATA("Data"), NOME("Nome"), LOCAL("Local");

        private final String descricao;

        Ordenacao(String descricao) {
            this.descricao = descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
    }

    private String nome;
    private String local;
    private String autor;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private Ordenacao ordenacao = Ordenacao.DATA;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public Ordenacao getOrdenacao() { return ordenacao; }
    public void setOrdenacao(Ordenacao ordenacao) { this.ordenacao = ordenacao == null ? Ordenacao.DATA : ordenacao; }
}
