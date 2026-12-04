package br.edu.prj.eventos.views;

import br.edu.prj.eventos.controllers.MidiaController;
import br.edu.prj.eventos.entities.Midia;
import java.awt.Desktop;
import java.awt.Window;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Decide como reproduzir um vídeo guardado no banco.
 * <ul>
 *   <li>mp4 e m4v: player interno ({@link VideoDialog}, JavaFX Media);</li>
 *   <li>mov, avi, mkv e webm: o JavaFX não decodifica esses contêineres, então o vídeo é
 *       aberto no reprodutor padrão do sistema operacional.</li>
 * </ul>
 * Em ambos os casos os bytes são gravados num arquivo temporário, porque os players
 * leem de arquivo e não da memória.
 */
public final class ReprodutorVideo {

    /** Formatos que o JavaFX Media reproduz (contêiner MP4 com H.264/AAC). */
    public static final Set<String> FORMATOS_PLAYER_INTERNO = Set.of("mp4", "m4v");

    private ReprodutorVideo() {
    }

    /** @return null se deu certo, ou a mensagem de erro */
    public static String reproduzir(Window pai, Midia video) {
        String ext = MidiaController.extensao(video.getNomeArquivo());
        try {
            Path arquivo = gravarTemporario(video.getConteudo(), ext);
            if (FORMATOS_PLAYER_INTERNO.contains(ext)) {
                new VideoDialog(pai, video.getNomeArquivo(), arquivo).setVisible(true);
                return null;
            }
            return abrirNoSistema(arquivo);
        } catch (IOException e) {
            return "Não foi possível preparar o vídeo para reprodução.";
        }
    }

    /** Abre o arquivo no reprodutor padrão do sistema operacional. */
    static String abrirNoSistema(Path arquivo) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            return "Este sistema não permite abrir o reprodutor de vídeo automaticamente.";
        }
        try {
            Desktop.getDesktop().open(arquivo.toFile());
            return null;
        } catch (IOException e) {
            return "Nenhum reprodutor de vídeo instalado conseguiu abrir este arquivo.";
        }
    }

    /**
     * Grava o vídeo numa pasta temporária exclusiva. O nome do arquivo é gerado pelo
     * sistema (não usa o nome original), e só a extensão já validada é aproveitada.
     */
    private static Path gravarTemporario(byte[] conteudo, String ext) throws IOException {
        Path pasta = Files.createTempDirectory("gerenciador-eventos-");
        Path arquivo = Files.createTempFile(pasta, "video-", "." + ext);
        Files.write(arquivo, conteudo);
        pasta.toFile().deleteOnExit();
        arquivo.toFile().deleteOnExit();
        return arquivo;
    }
}
