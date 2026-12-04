package br.edu.prj.eventos.views;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.Color;
import javax.swing.Icon;

/**
 * Ícones dos botões e das telas, a partir dos arquivos SVG do projeto Tabler Icons
 * (licença MIT, ver resources/icons/tabler/LICENSE-tabler.txt). Por serem vetoriais,
 * ficam nítidos em qualquer tamanho; a cor é aplicada conforme o tipo da ação.
 */
public enum Icones {
    ADICIONAR("plus", Tema.VERDE),
    EDITAR("pencil", Tema.ROXO),
    EXCLUIR("trash", Tema.VERMELHO),
    BUSCAR("search", Tema.ROXO),
    LIMPAR("x", Tema.CINZA),
    CANCELAR("x", Tema.CINZA),
    COMPARTILHAR("share", Tema.LARANJA),
    REVOGAR("user-off", Tema.VERMELHO),
    IMAGEM("photo", Tema.ROXO),
    VIDEO("movie", Tema.ROXO),
    PLAY("player-play", Tema.VERDE),
    PAUSA("player-pause", Tema.ROXO),
    PARAR("player-stop", Tema.VERMELHO),
    DETALHES("eye", Tema.ROXO),
    SAIR("logout", Tema.ROXO),
    CHAVE("key", Tema.ROXO),
    SENHA("lock", Tema.ROXO),
    USUARIO("user", Tema.ROXO),
    USUARIOS("users", Tema.ROXO),
    ATIVAR("user-check", Tema.VERDE),
    SOBRE("info-circle", Tema.ROXO),
    EXPORTAR("file-export", Tema.LARANJA),
    IMPORTAR("file-import", Tema.LARANJA),
    EVENTO("calendar-event", Tema.ROXO),
    SALVAR("device-floppy", Tema.VERDE),
    ATUALIZAR("refresh", Tema.ROXO),
    FILTRO("filter", Tema.ROXO),
    SEGURANCA("shield-lock", Tema.ROXO),
    SUCESSO("check", Tema.VERDE),
    ALERTA("alert-triangle", Tema.LARANJA),
    PERGUNTA("help-circle", Tema.ROXO);

    private static final int TAMANHO_PADRAO = 18;

    private final String arquivo;
    private final Color cor;

    Icones(String arquivo, Color cor) {
        this.arquivo = arquivo;
        this.cor = cor;
    }

    /** Ícone no tamanho padrão dos botões, na cor da ação. */
    public Icon icone() {
        return criar(TAMANHO_PADRAO, cor);
    }

    /** Ícone branco, para botões de destaque e cabeçalhos coloridos. */
    public Icon branco() {
        return criar(TAMANHO_PADRAO, Color.WHITE);
    }

    /** Ícone branco grande, para os cabeçalhos das telas. */
    public Icon grande() {
        return criar(28, Color.WHITE);
    }

    public Icon tamanho(int pixels) {
        return criar(pixels, cor);
    }

    private Icon criar(int pixels, Color corDesejada) {
        FlatSVGIcon svg = new FlatSVGIcon("icons/tabler/" + arquivo + ".svg", pixels, pixels);
        svg.setColorFilter(new FlatSVGIcon.ColorFilter(original -> corDesejada));
        return svg;
    }
}
