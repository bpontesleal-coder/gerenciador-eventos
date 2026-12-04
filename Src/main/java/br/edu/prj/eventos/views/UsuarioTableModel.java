package br.edu.prj.eventos.views;

import br.edu.prj.eventos.entities.Usuario;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class UsuarioTableModel extends AbstractTableModel {

    private static final String[] COLUNAS = {"ID", "Nome", "Login", "Perfil", "Situação"};
    private List<Usuario> dados = new ArrayList<>();

    public void setDados(List<Usuario> dados) {
        this.dados = dados;
        fireTableDataChanged();
    }

    public Usuario get(int linha) {
        return dados.get(linha);
    }

    @Override public int getRowCount() { return dados.size(); }
    @Override public int getColumnCount() { return COLUNAS.length; }
    @Override public String getColumnName(int c) { return COLUNAS[c]; }
    @Override public Class<?> getColumnClass(int c) { return c == 0 ? Long.class : String.class; }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Usuario u = dados.get(linha);
        return switch (coluna) {
            case 0 -> u.getId();
            case 1 -> u.getNome();
            case 2 -> u.getLogin();
            case 3 -> u.getPerfil().getDescricao();
            default -> u.isAtivo() ? "Ativo" : "Desativado";
        };
    }
}
