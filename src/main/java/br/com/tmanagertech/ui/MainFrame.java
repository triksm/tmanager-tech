package br.com.tmanagertech.ui;

import br.com.tmanagertech.data.DadosBanco;
import br.com.tmanagertech.model.Cliente;
import br.com.tmanagertech.model.Equipamento;
import br.com.tmanagertech.model.OrdemServico;
import br.com.tmanagertech.model.StatusOrdem;
import br.com.tmanagertech.model.Tecnico;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;

public class MainFrame extends JFrame {
    private static final Color AZUL_ESCURO = new Color(22, 50, 79);
    private static final Color AZUL = new Color(31, 111, 235);
    private static final Color FUNDO = new Color(244, 247, 250);
    private static final Color TEXTO = new Color(23, 32, 51);

    private final DadosBanco dados = new DadosBanco();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JLabel titulo = new JLabel("Painel operacional");
    private final JLabel totalAbertas = metricValue();
    private final JLabel totalAndamento = metricValue();
    private final JLabel totalFinalizadas = metricValue();
    private final DefaultTableModel clientesModel = readOnlyModel("ID", "Nome", "Telefone", "E-mail");
    private final DefaultTableModel equipamentosModel = readOnlyModel("ID", "Cliente", "Tipo", "Marca", "Modelo", "Série");
    private final DefaultTableModel ordensModel = readOnlyModel("OS", "Cliente", "Equipamento", "Técnico", "Abertura", "Status");
    private final DefaultTableModel recentesModel = readOnlyModel("OS", "Cliente", "Equipamento", "Status");
    private final JComboBox<Cliente> equipamentoCliente = new JComboBox<>();
    private final JComboBox<Equipamento> ordemEquipamento = new JComboBox<>();
    private final JComboBox<Tecnico> ordemTecnico = new JComboBox<>();
    private final JComboBox<StatusOrdem> novoStatus = new JComboBox<>(StatusOrdem.values());
    private final JTable ordensTable = table(ordensModel);

    public MainFrame() {
        super("T-Manager Tech");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 790);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FUNDO);
        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(createWorkspace(), BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(AZUL_ESCURO);
        sidebar.setBorder(new EmptyBorder(28, 18, 24, 18));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("T-MANAGER TECH");
        brand.setForeground(Color.WHITE);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 19f));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(35));
        sidebar.add(navButton("Painel", "painel", KeyEvent.VK_1));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("Clientes", "clientes", KeyEvent.VK_2));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("Equipamentos", "equipamentos", KeyEvent.VK_3));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navButton("Ordens de serviço", "ordens", KeyEvent.VK_4));
        sidebar.add(Box.createVerticalGlue());
        JLabel usuario = new JLabel("Ana Atendente");
        usuario.setForeground(new Color(220, 232, 243));
        usuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(usuario);
        return sidebar;
    }

    private JButton navButton(String texto, String card, int tecla) {
        JButton button = new JButton(texto);
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(31, 72, 108));
        button.setFocusPainted(true);
        button.setBorder(new EmptyBorder(10, 13, 10, 13));
        button.setMnemonic(tecla);
        button.getInputMap().put(KeyStroke.getKeyStroke(tecla, KeyEvent.ALT_DOWN_MASK), "click");
        button.getActionMap().put("click", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) { button.doClick(); }
        });
        button.addActionListener(event -> showCard(card, texto.equals("Painel") ? "Painel operacional" : texto));
        return button;
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(FUNDO);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FUNDO);
        header.setBorder(new EmptyBorder(25, 30, 18, 30));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 27f));
        titulo.setForeground(TEXTO);
        header.add(titulo, BorderLayout.WEST);
        workspace.add(header, BorderLayout.NORTH);

        cards.setBackground(FUNDO);
        cards.setBorder(new EmptyBorder(0, 30, 30, 30));
        cards.add(createDashboardPanel(), "painel");
        cards.add(createClientesPanel(), "clientes");
        cards.add(createEquipamentosPanel(), "equipamentos");
        cards.add(createOrdensPanel(), "ordens");
        workspace.add(cards, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setBackground(FUNDO);
        JPanel metrics = new JPanel(new GridLayout(1, 3, 18, 0));
        metrics.setBackground(FUNDO);
        metrics.add(metricCard("Ordens abertas", totalAbertas));
        metrics.add(metricCard("Em andamento", totalAndamento));
        metrics.add(metricCard("Finalizadas", totalFinalizadas));
        panel.add(metrics, BorderLayout.NORTH);

        JPanel tablePanel = surface(new BorderLayout(0, 12));
        JLabel label = new JLabel("Ordens recentes");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 19f));
        tablePanel.add(label, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table(recentesModel)), BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createClientesPanel() {
        JTextField nome = new JTextField();
        JTextField telefone = new JTextField();
        JTextField email = new JTextField();
        JPanel form = formPanel();
        GridBagConstraints c = constraints();
        addField(form, c, 0, "Nome completo", nome);
        addField(form, c, 1, "Telefone", telefone);
        addField(form, c, 2, "E-mail", email);
        JButton salvar = primaryButton("Salvar cliente");
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.EAST;
        form.add(salvar, c);
        salvar.addActionListener(event -> {
            try {
                dados.adicionarCliente(nome.getText(), telefone.getText(), email.getText());
                nome.setText(""); telefone.setText(""); email.setText("");
                refreshAll();
                message("Cliente cadastrado com sucesso.");
            } catch (RuntimeException ex) { error(ex.getMessage()); }
        });
        return split(form, tablePanel("Clientes cadastrados", table(clientesModel)));
    }

    private JPanel createEquipamentosPanel() {
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Notebook", "Desktop", "Outro"});
        JTextField marca = new JTextField();
        JTextField modelo = new JTextField();
        JTextField serie = new JTextField();
        JPanel form = formPanel();
        GridBagConstraints c = constraints();
        addField(form, c, 0, "Cliente", equipamentoCliente);
        addField(form, c, 1, "Tipo", tipo);
        addField(form, c, 2, "Marca", marca);
        addField(form, c, 3, "Modelo", modelo);
        addField(form, c, 4, "Número de série", serie);
        JButton salvar = primaryButton("Salvar equipamento");
        c.gridy = 5; c.gridx = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.EAST;
        form.add(salvar, c);
        salvar.addActionListener(event -> {
            try {
                dados.adicionarEquipamento((Cliente) equipamentoCliente.getSelectedItem(),
                        (String) tipo.getSelectedItem(), marca.getText(), modelo.getText(), serie.getText());
                marca.setText(""); modelo.setText(""); serie.setText("");
                refreshAll();
                message("Equipamento cadastrado com sucesso.");
            } catch (RuntimeException ex) { error(ex.getMessage()); }
        });
        return split(form, tablePanel("Equipamentos cadastrados", table(equipamentosModel)));
    }

    private JPanel createOrdensPanel() {
        JTextArea problema = new JTextArea(5, 22);
        problema.setLineWrap(true);
        problema.setWrapStyleWord(true);
        JPanel form = formPanel();
        GridBagConstraints c = constraints();
        addField(form, c, 0, "Equipamento", ordemEquipamento);
        addField(form, c, 1, "Técnico", ordemTecnico);
        addField(form, c, 2, "Problema relatado", new JScrollPane(problema));
        JButton abrir = primaryButton("Abrir ordem");
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.EAST;
        form.add(abrir, c);
        abrir.addActionListener(event -> {
            try {
                dados.adicionarOrdem((Equipamento) ordemEquipamento.getSelectedItem(),
                        (Tecnico) ordemTecnico.getSelectedItem(), problema.getText());
                problema.setText("");
                refreshAll();
                message("Ordem de serviço aberta com sucesso.");
            } catch (RuntimeException ex) { error(ex.getMessage()); }
        });

        JPanel right = tablePanel("Ordens de serviço", ordensTable);
        JPanel statusBar = new JPanel(new BorderLayout(10, 0));
        statusBar.setOpaque(false);
        statusBar.add(novoStatus, BorderLayout.CENTER);
        JButton atualizar = primaryButton("Atualizar status");
        statusBar.add(atualizar, BorderLayout.EAST);
        right.add(statusBar, BorderLayout.SOUTH);
        atualizar.addActionListener(event -> updateSelectedOrder());
        return split(form, right);
    }

    private void updateSelectedOrder() {
        int row = ordensTable.getSelectedRow();
        if (row < 0) {
            error("Selecione uma ordem na tabela.");
            return;
        }
        int id = (int) ordensModel.getValueAt(row, 0);
        StatusOrdem status = (StatusOrdem) novoStatus.getSelectedItem();
        try {
            dados.atualizarStatus(id, status);
            refreshAll();
            message("Status atualizado com sucesso.");
        } catch (RuntimeException ex) {
            error(ex.getMessage());
        }
    }

    private JPanel split(JPanel form, JPanel list) {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form, list);
        split.setResizeWeight(0.34);
        split.setBorder(null);
        split.setDividerSize(12);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FUNDO);
        panel.add(split);
        return panel;
    }

    private JPanel formPanel() {
        JPanel panel = surface(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(panel.getBorder(), new EmptyBorder(8, 2, 8, 2)));
        return panel;
    }

    private JPanel tablePanel(String title, JTable table) {
        JPanel panel = surface(new BorderLayout(0, 12));
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
        panel.add(label, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel surface(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(219, 227, 234)), new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    private JPanel metricCard(String label, JLabel value) {
        JPanel card = surface(new BorderLayout(0, 8));
        JLabel titleLabel = new JLabel(label);
        titleLabel.setForeground(new Color(82, 98, 114));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private static JLabel metricValue() {
        JLabel label = new JLabel("0");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 34f));
        label.setForeground(TEXTO);
        return label;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        return table;
    }

    private static GridBagConstraints constraints() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 5, 6, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        return c;
    }

    private static void addField(JPanel panel, GridBagConstraints c, int row, String label, Component field) {
        c.gridy = row; c.gridx = 0; c.gridwidth = 1; c.weightx = 0; c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1;
        if (field instanceof JScrollPane) c.fill = GridBagConstraints.BOTH; else c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
        c.fill = GridBagConstraints.HORIZONTAL;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setBackground(AZUL);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        return button;
    }

    private void showCard(String card, String titleText) {
        cardLayout.show(cards, card);
        titulo.setText(titleText);
        refreshAll();
    }

    private void refreshAll() {
        clientesModel.setRowCount(0);
        for (Cliente cliente : dados.getClientes()) {
            clientesModel.addRow(new Object[]{cliente.id(), cliente.nome(), cliente.telefone(), cliente.email()});
        }

        equipamentosModel.setRowCount(0);
        for (Equipamento equipamento : dados.getEquipamentos()) {
            equipamentosModel.addRow(new Object[]{equipamento.id(), equipamento.cliente().nome(), equipamento.tipo(),
                    equipamento.marca(), equipamento.modelo(), equipamento.numeroSerie()});
        }

        ordensModel.setRowCount(0);
        recentesModel.setRowCount(0);
        for (OrdemServico ordem : dados.getOrdens()) {
            Object[] full = {ordem.getId(), ordem.getEquipamento().cliente().nome(),
                    ordem.getEquipamento().marca() + " " + ordem.getEquipamento().modelo(),
                    ordem.getTecnico().nome(), ordem.getDataAbertura(), ordem.getStatus()};
            ordensModel.addRow(full);
            recentesModel.addRow(new Object[]{full[0], full[1], full[2], full[5]});
        }

        reloadCombo(equipamentoCliente, dados.getClientes().toArray(Cliente[]::new));
        reloadCombo(ordemEquipamento, dados.getEquipamentos().toArray(Equipamento[]::new));
        reloadCombo(ordemTecnico, dados.getTecnicos().toArray(Tecnico[]::new));

        long abertas = dados.getOrdens().stream().filter(o -> o.getStatus() == StatusOrdem.ABERTA).count();
        long andamento = dados.getOrdens().stream().filter(o -> o.getStatus() == StatusOrdem.EM_ANALISE
                || o.getStatus() == StatusOrdem.AGUARDANDO_APROVACAO || o.getStatus() == StatusOrdem.EM_MANUTENCAO).count();
        long finalizadas = dados.getOrdens().stream().filter(o -> o.getStatus() == StatusOrdem.FINALIZADA
                || o.getStatus() == StatusOrdem.ENTREGUE).count();
        totalAbertas.setText(Long.toString(abertas));
        totalAndamento.setText(Long.toString(andamento));
        totalFinalizadas.setText(Long.toString(finalizadas));
    }

    private static <T> void reloadCombo(JComboBox<T> combo, T[] items) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        for (T item : items) combo.addItem(item);
        if (selected != null) combo.setSelectedItem(selected);
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "T-Manager Tech", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String text) {
        JOptionPane.showMessageDialog(this, text, "Verifique os dados", JOptionPane.WARNING_MESSAGE);
    }
}

