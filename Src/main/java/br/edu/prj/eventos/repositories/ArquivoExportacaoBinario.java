package br.edu.prj.eventos.repositories;

import br.edu.prj.eventos.dto.PacoteExportacao;
import br.edu.prj.eventos.dto.PacoteExportacao.EventoExportado;
import br.edu.prj.eventos.dto.PacoteExportacao.MidiaExportada;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Grava e le o pacote em formato binário próprio (.gev), usando DataOutputStream.
 *
 * Layout:
 *  "GEVB" (4 bytes) | versão (int) | exportadoPor (UTF) | dataExportacao (UTF) | qtdEventos (int)
 *  para cada evento: idOriginal (long) | nome | data | local (UTF) | temDescricao (boolean) [descrição]
 *                    qtdMidias (int) -> tipo, nomeArquivo, mimeType (UTF) | tamanho (int) | bytes
 *                    qtdCompartilhamentos (int) -> login (UTF)
 */
public class ArquivoExportacaoBinario {

    private static final byte[] ASSINATURA = {'G', 'E', 'V', 'B'};
    // Limites de segurança para não estourar a memória com arquivo corrompido/malicioso
    private static final int MAX_EVENTOS = 100_000;
    private static final int MAX_ITENS = 10_000;
    private static final int MAX_BYTES_MIDIA = 50 * 1024 * 1024;

    public void gravar(PacoteExportacao p, Path destino) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(destino)))) {
            out.write(ASSINATURA);
            out.writeInt(p.versao);
            out.writeUTF(nn(p.exportadoPor));
            out.writeUTF(nn(p.dataExportacao));
            out.writeInt(p.eventos.size());
            for (EventoExportado e : p.eventos) {
                out.writeLong(e.idOriginal);
                out.writeUTF(nn(e.nome));
                out.writeUTF(nn(e.data));
                out.writeUTF(nn(e.local));
                out.writeBoolean(e.descricao != null);
                if (e.descricao != null) {
                    out.writeUTF(e.descricao);
                }
                out.writeInt(e.midias.size());
                for (MidiaExportada m : e.midias) {
                    out.writeUTF(nn(m.tipo));
                    out.writeUTF(nn(m.nomeArquivo));
                    out.writeUTF(nn(m.mimeType));
                    out.writeInt(m.conteudo.length);
                    out.write(m.conteudo);
                }
                out.writeInt(e.compartilhadoCom.size());
                for (String login : e.compartilhadoCom) {
                    out.writeUTF(login);
                }
            }
        }
    }

    public PacoteExportacao ler(Path origem) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(origem)))) {
            byte[] assinatura = new byte[4];
            in.readFully(assinatura);
            if (!java.util.Arrays.equals(assinatura, ASSINATURA)) {
                throw new ArquivoInvalidoException("O arquivo não é uma exportação binária do Gerenciador de Eventos.");
            }
            PacoteExportacao p = new PacoteExportacao();
            p.versao = in.readInt();
            if (p.versao != PacoteExportacao.VERSAO_FORMATO) {
                throw new ArquivoInvalidoException("Versão de arquivo não suportada: " + p.versao);
            }
            p.exportadoPor = in.readUTF();
            p.dataExportacao = in.readUTF();
            int qtdEventos = lerQuantidade(in, MAX_EVENTOS);
            for (int i = 0; i < qtdEventos; i++) {
                EventoExportado e = new EventoExportado();
                e.idOriginal = in.readLong();
                e.nome = in.readUTF();
                e.data = in.readUTF();
                e.local = in.readUTF();
                e.descricao = in.readBoolean() ? in.readUTF() : null;
                int qtdMidias = lerQuantidade(in, MAX_ITENS);
                for (int j = 0; j < qtdMidias; j++) {
                    MidiaExportada m = new MidiaExportada();
                    m.tipo = in.readUTF();
                    m.nomeArquivo = in.readUTF();
                    m.mimeType = in.readUTF();
                    int tamanho = lerQuantidade(in, MAX_BYTES_MIDIA);
                    m.conteudo = new byte[tamanho];
                    in.readFully(m.conteudo);
                    e.midias.add(m);
                }
                int qtdComp = lerQuantidade(in, MAX_ITENS);
                for (int j = 0; j < qtdComp; j++) {
                    e.compartilhadoCom.add(in.readUTF());
                }
                p.eventos.add(e);
            }
            return p;
        } catch (EOFException e) {
            throw new ArquivoInvalidoException("Arquivo binário incompleto ou corrompido.", e);
        }
    }

    private static int lerQuantidade(DataInputStream in, int maximo) throws IOException {
        int n = in.readInt();
        if (n < 0 || n > maximo) {
            throw new ArquivoInvalidoException("Arquivo corrompido (quantidade inválida: " + n + ").");
        }
        return n;
    }

    private static String nn(String s) {
        return s == null ? "" : s;
    }
}
