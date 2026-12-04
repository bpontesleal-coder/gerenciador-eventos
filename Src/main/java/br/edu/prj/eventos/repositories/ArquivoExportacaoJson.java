package br.edu.prj.eventos.repositories;

import br.edu.prj.eventos.dto.PacoteExportacao;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/** Grava e le o pacote de exportação em formato texto (JSON, UTF-8). */
public class ArquivoExportacaoJson {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeHierarchyAdapter(byte[].class,
                    (JsonSerializer<byte[]>) (src, t, ctx) -> new JsonPrimitive(Base64.getEncoder().encodeToString(src)))
            .registerTypeHierarchyAdapter(byte[].class,
                    (JsonDeserializer<byte[]>) (json, t, ctx) -> {
                        try {
                            return Base64.getDecoder().decode(json.getAsString());
                        } catch (IllegalArgumentException e) {
                            throw new JsonParseException("Conteúdo Base64 inválido", e);
                        }
                    })
            .create();

    public void gravar(PacoteExportacao pacote, Path destino) throws IOException {
        try (Writer w = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            gson.toJson(pacote, w);
        }
    }

    /** @throws IOException se o arquivo não puder ser lido ou não for um JSON válido */
    public PacoteExportacao ler(Path origem) throws IOException {
        try (Reader r = Files.newBufferedReader(origem, StandardCharsets.UTF_8)) {
            PacoteExportacao p = gson.fromJson(r, PacoteExportacao.class);
            if (p == null) {
                throw new ArquivoInvalidoException("Arquivo vazio.");
            }
            return p;
        } catch (JsonParseException e) {
            throw new ArquivoInvalidoException("O arquivo não contém um JSON de exportação válido.", e);
        }
    }
}
