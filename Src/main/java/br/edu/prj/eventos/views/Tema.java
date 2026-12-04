package br.edu.prj.eventos.views;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LayoutManager;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Identidade visual da aplicação: paleta roxo/laranja sobre o tema FlatLaf,
 * botões, cabeçalhos e tabelas padronizados. As propriedades finas do tema ficam em
 * resources/br/edu/prj/eventos/views/tema/FlatLightLaf.properties.
 */
public final class Tema {

    public static final Color ROXO = new Color(0x4B2E83);
    public static final Color ROXO_ESCURO = new Color(0x2E1A57);
    public static final Color LARANJA = new Color(0xF28C28);
    public static final Color VERDE = new Color(0x1E8E5A);
    public static final Color VERMELHO = new Color(0xC4343C);
    public static final Color CINZA = new Color(0x6B6880);
    public static final Color TEXTO_CLARO = new Color(0xE6DDF7);

    private Tema() {
    }

    /** Aplica o tema. Deve ser chamado antes de criar qualquer janela. */
    public static void aplicar() {
        FlatLaf.registerCustomDefaultsSource("br.edu.prj.eventos.views.tema");
        FlatLightLaf.setup();
    }

    /** Ícones da janela (barra de título e barra de tarefas). */
    public static List<Image> iconesJanela() {
        List<Image> lista = new ArrayList<>();
        for (String arquivo : new String[]{"/icons/app-icon.png", "/icons/app-icon-64.png"}) {
            URL recurso = Tema.class.getResource(arquivo);
            try {
                if (recurso != null) {
                    lista.add(ImageIO.read(recurso));
                }
            } catch (IOException e) {
                // sem o ícone a janela continua funcionando normalmente
            }
        }
        return lista;
    }

    public static JButton botao(String texto, Icones icone) {
        JButton b = new JButton(texto, icone.icone());
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(6);
        return b;
    }

    /** Botão de destaque (ação principal da tela), em laranja. */
    public static JButton botaoPrimario(String texto, Icones icone) {
        JButton b = new JButton(texto, icone.branco());
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setIconTextGap(6);
        b.putClientProperty(FlatClientProperties.STYLE,
                "background: #F28C28; foreground: #FFFFFF; focusedBackground: #F28C28; hoverBackground: #E07A14;"
                        + "pressedBackground: #C96A0C; default.background: #F28C28; default.foreground: #FFFFFF;"
                        + "default.focusedBackground: #F28C28; default.hoverBackground: #E07A14;"
                        + "default.pressedBackground: #C96A0C; borderWidth: 0; default.borderWidth: 0; font: bold");
        return b;
    }

    /** Botão discreto para barras de cabeçalho. */
    public static JButton botaoCabecalho(String texto, Icones icone) {
        JButton b = new JButton(texto, icone.branco());
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "background: #5D3F96; foreground: #FFFFFF; focusedBackground: #5D3F96; focusedForeground: #FFFFFF;"
                        + "hoverBackground: #6E50A8; pressedBackground: #4B2E83; borderWidth: 0; arc: 999");
        return b;
    }

    /** Campo de texto com dica (placeholder) e ícone à esquerda. */
    public static <T extends JTextField> T campo(T campo, String dica, Icones icone) {
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, dica);
        if (icone != null) {
            campo.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, icone.tamanho(16));
        }
        return campo;
    }

    /** Faixa com degradê roxo no topo das telas, com título, subtítulo e ícone. */
    public static JPanel cabecalho(String titulo, String subtitulo, Icones icone) {
        JPanel p = new PainelDegrade(new BorderLayout(12, 2));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, LARANJA),
                BorderFactory.createEmptyBorder(14, 18, 12, 18)));
        JLabel t = new JLabel(titulo, icone == null ? null : icone.grande(), SwingConstants.LEFT);
        t.setIconTextGap(10);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 20f));
        t.setForeground(Color.WHITE);
        p.add(t, BorderLayout.CENTER);
        if (subtitulo != null) {
            JLabel s = new JLabel(subtitulo);
            s.setForeground(TEXTO_CLARO);
            s.setBorder(BorderFactory.createEmptyBorder(0, 38, 0, 0));
            p.add(s, BorderLayout.SOUTH);
        }
        return p;
    }

    /** Título de seção (ex.: "Filtros"). */
    public static JLabel tituloSecao(String texto, Icones icone) {
        JLabel l = new JLabel(texto, icone.icone(), SwingConstants.LEFT);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        l.setForeground(ROXO);
        return l;
    }

    /** Cartão branco com borda suave, usado para agrupar campos. */
    public static JPanel cartao(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.putClientProperty(FlatClientProperties.STYLE, "background: #FFFFFF; border: 10,12,10,12,#E3DDF0,1,12");
        return p;
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setRowHeight(30);
        tabela.setFillsViewportHeight(true);
        tabela.setAutoCreateRowSorter(true);
        tabela.setShowVerticalLines(false);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "font: bold; background: #EFEAF8; foreground: #2E1A57; height: 32");
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        tabela.setDefaultRenderer(Object.class, r);
        tabela.setDefaultRenderer(Long.class, r);
    }

    /** Nome do componente: usado pelos testes E2E para localizá-lo na janela. */
    public static <T extends JComponent> T comNome(T componente, String nome) {
        componente.setName(nome);
        return componente;
    }

    public static Icon iconeApp(int pixels) {
        return new javax.swing.ImageIcon(new javax.swing.ImageIcon(Tema.class.getResource("/icons/app-icon.png"))
                .getImage().getScaledInstance(pixels, pixels, Image.SCALE_SMOOTH));
    }

    /** Painel com fundo em degradê roxo (identidade visual). */
    static class PainelDegrade extends JPanel {
        PainelDegrade(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, ROXO, getWidth(), getHeight(), ROXO_ESCURO));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
