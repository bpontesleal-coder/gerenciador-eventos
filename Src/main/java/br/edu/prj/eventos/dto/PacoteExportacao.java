package br.edu.prj.eventos.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Estrutura gravada nos arquivos de exportação (JSON e binário).
 * Os compartilhamentos são exportados pelo LOGIN do visualizador, e não pelo id,
 * porque os ids podem ser diferentes na base onde o arquivo será importado.
 */
public class PacoteExportacao {

    public static final int VERSAO_FORMATO = 1;

    public int versao = VERSAO_FORMATO;
    public String aplicacao = "Gerenciador de Eventos";
    public String exportadoPor;
    public String dataExportacao;
    public List<EventoExportado> eventos = new ArrayList<>();

    public static class EventoExportado {
        public long idOriginal;
        public String nome;
        public String data; // formato ISO yyyy-MM-dd
        public String local;
        public String descricao;
        public List<MidiaExportada> midias = new ArrayList<>();
        public List<String> compartilhadoCom = new ArrayList<>();
    }

    public static class MidiaExportada {
        public String tipo;
        public String nomeArquivo;
        public String mimeType;
        public byte[] conteudo; // no JSON vira texto Base64
    }
}
