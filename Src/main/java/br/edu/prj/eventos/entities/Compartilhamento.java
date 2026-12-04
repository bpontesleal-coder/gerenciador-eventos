package br.edu.prj.eventos.entities;

import java.time.LocalDateTime;

/**
 * Autorização de um visualizador para consultar um evento (relacao N:N entre
 * eventos e usuários visualizadores).
 */
public class Compartilhamento {

    private Long id;
    private Long eventoId;
    private Long visualizadorId;
    private String visualizadorNome;
    private String visualizadorLogin;
    private LocalDateTime dataCompartilhamento;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEventoId() { return eventoId; }
    public void setEventoId(Long eventoId) { this.eventoId = eventoId; }

    public Long getVisualizadorId() { return visualizadorId; }
    public void setVisualizadorId(Long visualizadorId) { this.visualizadorId = visualizadorId; }

    public String getVisualizadorNome() { return visualizadorNome; }
    public void setVisualizadorNome(String visualizadorNome) { this.visualizadorNome = visualizadorNome; }

    public String getVisualizadorLogin() { return visualizadorLogin; }
    public void setVisualizadorLogin(String visualizadorLogin) { this.visualizadorLogin = visualizadorLogin; }

    public LocalDateTime getDataCompartilhamento() { return dataCompartilhamento; }
    public void setDataCompartilhamento(LocalDateTime dataCompartilhamento) { this.dataCompartilhamento = dataCompartilhamento; }
}
