package br.edu.prj.eventos.repositories;

/** Utilitários para montar PARÂMETROS de consultas (o texto SQL é sempre fixo). */
final class Sql {

    private Sql() {
    }

    /**
     * Transforma o texto digitado em padrão para LIKE "contém", escapando os curingas % e _
     * para que sejam tratados como caracteres comuns (as consultas usam ESCAPE '\').
     * Retorna null quando o filtro está vazio, o que desliga a condição "(? IS NULL OR ...)".
     */
    static String contem(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String escapado = texto.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escapado + "%";
    }
}
