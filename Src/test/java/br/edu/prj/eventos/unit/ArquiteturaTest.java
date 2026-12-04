package br.edu.prj.eventos.unit;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Garante a SEPARACAO REAL DAS CAMADAS lendo os imports do código-fonte.
 * Também é verificado pelo hook do agente (.agent/hooks/checar-camadas.sh).
 */
class ArquiteturaTest {

    @ParameterizedTest(name = "camada {0} não pode depender de {1}")
    @CsvSource(delimiter = ';', value = {
        "views;br.edu.prj.eventos.repositories|br.edu.prj.eventos.services|br.edu.prj.eventos.infra|java.sql",
        "controllers;br.edu.prj.eventos.repositories|java.sql|javax.swing|java.awt",
        "services;javax.swing|java.awt.|java.sql|br.edu.prj.eventos.views|br.edu.prj.eventos.controllers",
        "repositories;br.edu.prj.eventos.services|br.edu.prj.eventos.controllers|br.edu.prj.eventos.views|javax.swing",
        "entities;br.edu.prj.eventos.repositories|br.edu.prj.eventos.services|br.edu.prj.eventos.controllers|br.edu.prj.eventos.views|java.sql|javax.swing",
    })
    void dependenciasProibidas(String camada, String proibidos) throws IOException {
        Path pasta = Path.of("Src/main/java/br/edu/prj/eventos", camada);
        List<String> violacoes = new ArrayList<>();
        try (Stream<Path> arquivos = Files.walk(pasta)) {
            for (Path arq : arquivos.filter(p -> p.toString().endsWith(".java")).toList()) {
                for (String linha : Files.readAllLines(arq)) {
                    if (!linha.startsWith("import ")) {
                        continue;
                    }
                    for (String proibido : proibidos.split("\\|")) {
                        if (linha.contains(" " + proibido) || linha.contains("static " + proibido)) {
                            violacoes.add(arq.getFileName() + ": " + linha);
                        }
                    }
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "Violacoes de camada:\n" + String.join("\n", violacoes));
    }
}
