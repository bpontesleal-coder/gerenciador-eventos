package br.edu.prj.eventos.views;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Conversões de datas, tamanhos e durações entre a tela e o sistema. */
public final class Formatos {

    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Formatos() {
    }

    public static String data(LocalDate d) {
        return d == null ? "" : d.format(DATA);
    }

    /** Retorna null se o texto estiver vazio ou não for uma data válida (ex.: 31/02/2026). */
    public static LocalDate data(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim();
        if (t.isEmpty() || t.contains("_") || t.equals("/  /")) {
            return null;
        }
        try {
            return LocalDate.parse(t, DATA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static boolean vazio(String texto) {
        return texto == null || texto.replace("/", "").replace("_", "").isBlank();
    }

    public static String tamanho(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        }
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }

    /** Duração no formato mm:ss (ou h:mm:ss para vídeos com mais de uma hora). */
    public static String duracao(double segundos) {
        if (Double.isNaN(segundos) || Double.isInfinite(segundos) || segundos < 0) {
            return "00:00";
        }
        long total = (long) segundos;
        long h = total / 3600;
        long m = (total % 3600) / 60;
        long s = total % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }
}
