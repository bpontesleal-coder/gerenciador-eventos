package br.edu.prj.eventos.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Evento cadastrado por um autor. Relacionamentos:
 * - N eventos para 1 autor (Usuário com perfil AUTOR);
 * - 1 evento para N mídias;
 * - 1 evento para N compartilhamentos (visualizadores autorizados).
 */
public class Evento {

    private Long id;
    private String nome;
    private LocalDate data;
    private String local;
    private String descricao;
    private Long autorId;
    private String autorNome; // preenchido nas consultas (JOIN com usuários)
    private List<Midia> midias = new ArrayList<>();

    public Evento() {
    }

    public Evento(String nome, LocalDate data, String local, String descricao) {
        this.nome = nome;
        this.data = data;
        this.local = local;
        this.descricao = descricao;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Long getAutorId() { return autorId; }
    public void setAutorId(Long autorId) { this.autorId = autorId; }

    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String autorNome) { this.autorNome = autorNome; }

    public List<Midia> getMidias() { return midias; }
    public void setMidias(List<Midia> midias) { this.midias = midias; }

    @Override
    public String toString() {
        return nome;
    }
}
