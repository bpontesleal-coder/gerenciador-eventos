package br.edu.prj.eventos.dto;

import java.util.ArrayList;
import java.util.List;

/** Resumo do que aconteceu na importação, exibido ao usuário. */
public class ResultadoImportacao {

    public int eventosImportados;
    public int eventosIgnorados;
    public int midiasImportadas;
    public int compartilhamentosImportados;
    public final List<String> avisos = new ArrayList<>();

    public String resumo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Eventos importados: ").append(eventosImportados).append('\n');
        sb.append("Eventos ignorados (já existiam): ").append(eventosIgnorados).append('\n');
        sb.append("Mídias importadas: ").append(midiasImportadas).append('\n');
        sb.append("Compartilhamentos importados: ").append(compartilhamentosImportados);
        if (!avisos.isEmpty()) {
            sb.append("\n\nAvisos:");
            avisos.stream().limit(15).forEach(a -> sb.append("\n - ").append(a));
            if (avisos.size() > 15) {
                sb.append("\n ... e mais ").append(avisos.size() - 15).append(" aviso(s).");
            }
        }
        return sb.toString();
    }
}
