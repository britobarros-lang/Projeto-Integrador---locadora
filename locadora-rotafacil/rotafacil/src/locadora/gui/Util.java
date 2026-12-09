package locadora.gui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import locadora.excecoes.DadosInvalidosException;

/** Conversões e formatação usadas pelas telas (a lógica de negócio fica fora da GUI). */
final class Util {
    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Util() { }

    static LocalDate data(String texto) throws DadosInvalidosException {
        try {
            return LocalDate.parse(texto == null ? "" : texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException("Data inválida: use o formato dd/mm/aaaa (exemplo: 07/12/2026).");
        }
    }

    static String data(LocalDate d) {
        return d == null ? "" : DATA.format(d);
    }

    static int inteiro(String campo, String texto) throws DadosInvalidosException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new DadosInvalidosException("O campo \"" + campo + "\" deve ser um número inteiro.");
        }
    }

    static double decimal(String campo, String texto) throws DadosInvalidosException {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new DadosInvalidosException("O campo \"" + campo + "\" deve ser um número (exemplo: 150,00).");
        }
    }

    static String moeda(double v) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", v);
    }

    static DefaultTableModel modeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    static JTable tabela(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(22);
        return t;
    }
}
