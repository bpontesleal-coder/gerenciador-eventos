package br.edu.prj.eventos.entities;

/**
 * Usuário do sistema. A senha nunca é guardada em texto puro:
 * guardamos apenas o hash (PBKDF2) e o salt usados para gerá-lo.
 */
public class Usuario {

    private Long id;
    private String nome;
    private String login;
    private String senhaHash;
    private String salt;
    private Perfil perfil;
    private boolean ativo = true;

    public Usuario() {
    }

    public Usuario(Long id, String nome, String login, Perfil perfil, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.perfil = perfil;
        this.ativo = ativo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /**
     * Cópia sem hash e salt da senha, usada quando os dados saem da camada de serviço
     * (listagens exibidas nas telas não precisam das credenciais).
     */
    public Usuario semCredenciais() {
        return new Usuario(id, nome, login, perfil, ativo);
    }

    @Override
    public String toString() {
        return nome + " (" + login + ")";
    }
}
