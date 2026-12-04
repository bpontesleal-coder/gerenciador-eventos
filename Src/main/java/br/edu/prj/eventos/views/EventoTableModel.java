package br.edu.prj.eventos.views;

import br.edu.prj.eventos.entities.Evento;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class EventoTableModel extends AbstractTableModel {

    private static final String[] COLUNAS = {"ID", "Nome", "Data", "Local", "Autor"};
    private List<Evento> dados = new ArrayList<>();

    public void setDados(List<Evento> dados) {
        this.dados = dados;
        fireTableDataChanged();
    }

    public Evento get(int linha) {
        return dados.get(linha);
    }

    @Override public int getRowCount() { return dados.size(); }
    @Override public int getColumnCount() { return COLUNAS.length; }
    @Override public String getColumnName(int c) { return COLUNAS[c]; }
    @Override public Class<?> getColumnClass(int c) { return c == 0 ? Long.class : String.class; }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Evento e = dados.get(linha);
        return switch (coluna) {
            case 0 -> e.getId();
            case 1 -> e.getNome();
            case 2 -> Formatos.data(e.getData());
            case 3 -> e.getLocal();
            default -> e.getAutorNome();
        };
    }
}
