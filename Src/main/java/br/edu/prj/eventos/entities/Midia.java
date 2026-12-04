package br.edu.prj.eventos.entities;

import java.time.LocalDateTime;

/**
 * Imagem ou vídeo vinculado a um evento.
 * O conteúdo binário (bytes do arquivo) é gravado diretamente no SQLite (coluna BLOB).
 */
public class Midia {

    private Long id;
    private Long eventoId;
    private TipoMidia tipo;
    private String nomeArquivo;
    private String mimeType;
    private long tamanho;
    private LocalDateTime dataInclusao;
    private byte[] conteudo; // carregado somente quando necessário

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEventoId() { return eventoId; }
    public void setEventoId(Long eventoId) { this.eventoId = eventoId; }

    public TipoMidia getTipo() { return tipo; }
    public void setTipo(TipoMidia tipo) { this.tipo = tipo; }

    public String getNomeArquivo() { return nomeArquivo; }
    public void setNomeArquivo(String nomeArquivo) { this.nomeArquivo = nomeArquivo; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public long getTamanho() { return tamanho; }
    public void setTamanho(long tamanho) { this.tamanho = tamanho; }

    public LocalDateTime getDataInclusao() { return dataInclusao; }
    public void setDataInclusao(LocalDateTime dataInclusao) { this.dataInclusao = dataInclusao; }

    public byte[] getConteudo() { return conteudo; }
    public void setConteudo(byte[] conteudo) { this.conteudo = conteudo; }

    @Override
    public String toString() {
        return nomeArquivo;
    }
}
