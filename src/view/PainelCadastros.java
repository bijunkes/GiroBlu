package view;

import model.*;

import javax.swing.*;
import java.awt.*;

// Aba "Cadastros": três formulários, um para estação, um para veículo e um para usuário.
public class PainelCadastros extends PainelBase {

    // Campos do formulário de estação
    private final JTextField campoNomeEstacao = new JTextField(15);
    private final JTextField campoVagas = new JTextField(4);

    // Campos do formulário de veículo. O combo é preenchido com todos os tipos existentes.
    private final JComboBox<TipoVeiculo> comboTipoVeiculo = new JComboBox<>(TipoVeiculo.values());
    private final JTextField campoCodigo = new JTextField(8);
    private final JTextField campoModelo = new JTextField(12);
    private final JTextField campoEstacaoVeiculo = new JTextField(12);
    // Bateria já vem preenchida com 100; é ignorada para bicicleta mecânica
    private final JTextField campoBateria = new JTextField("100", 4);

    // Campos do formulário de usuário. O combo é preenchido com todos os planos existentes.
    private final JTextField campoNomeUsuario = new JTextField(20);
    private  final JTextField campoEmail = new JTextField(20);
    private final JComboBox<TipoPlano> comboTipoPlano = new JComboBox<>(TipoPlano.values());

    public PainelCadastros(Sistema sistema, JTextArea saida) {
        super(sistema, saida);
        // Uma coluna só: cada formulário ocupa uma linha do painel
        setLayout(new GridLayout(0, 1));

        // Linha 1: estação
        JPanel linhaEstacao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaEstacao.add(new JLabel("Estação - Nome:"));
        linhaEstacao.add(campoNomeEstacao);
        linhaEstacao.add(new JLabel("Vagas:"));
        linhaEstacao.add(campoVagas);
        JButton botaoEstacao = new JButton("Cadastrar estação");
        // Ao clicar, chama o método cadastrarEstacao() abaixo
        botaoEstacao.addActionListener(e -> cadastrarEstacao());
        linhaEstacao.add(botaoEstacao);
        add(linhaEstacao);

        // Linha 2: veículo
        JPanel linhaVeiculo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaVeiculo.add(new JLabel("Tipo:"));
        linhaVeiculo.add(comboTipoVeiculo);
        linhaVeiculo.add(new JLabel("Código:"));
        linhaVeiculo.add(campoCodigo);
        linhaVeiculo.add(new JLabel("Modelo:"));
        linhaVeiculo.add(campoModelo);
        linhaVeiculo.add(new JLabel("Nome da estação:"));
        linhaVeiculo.add(campoEstacaoVeiculo);
        linhaVeiculo.add(new JLabel("Bateria: "));
        linhaVeiculo.add(campoBateria);
        JButton botaoVeiculo = new JButton("Cadastrar veículo");
        botaoVeiculo.addActionListener(e -> cadastrarVeiculo());
        linhaVeiculo.add(botaoVeiculo);
        add(linhaVeiculo);

        // Linha 3: usuário
        JPanel linhaUsuario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaUsuario.add(new JLabel("Usuário - Nome:"));
        linhaUsuario.add(campoNomeUsuario);
        linhaUsuario.add(new JLabel("E-mail:"));
        linhaUsuario.add(campoEmail);
        linhaUsuario.add(new JLabel("Plano:"));
        linhaUsuario.add(comboTipoPlano);
        JButton botaoUsuario = new JButton("Cadastrar usuário");
        botaoUsuario.addActionListener(e -> cadastrarUsuario());
        linhaUsuario.add(botaoUsuario);
        add(linhaUsuario);

    }

    // Lê os campos da estação, cadastra no sistema, salva em arquivo e limpa o formulário.
    // Se qualquer regra for violada, o erro cai no catch e vira uma janela de aviso.
    private void cadastrarEstacao() {
        try {
            sistema.cadastrarEstacao(campoNomeEstacao.getText(), lerInteiro(campoVagas.getText()));
            salvar();
            mostrar("Estação cadastrada: " + campoNomeEstacao.getText());
            campoNomeEstacao.setText("");
            campoVagas.setText("");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Mesmo roteiro do método acima, agora para o veículo
    private void cadastrarVeiculo() {
        try {
            // Pega o tipo escolhido no combo
            TipoVeiculo tipo = (TipoVeiculo) comboTipoVeiculo.getSelectedItem();
            sistema.cadastrarVeiculo(tipo, campoCodigo.getText(), campoModelo.getText(), campoEstacaoVeiculo.getText(), lerInteiro(campoBateria.getText()));
            salvar();
            mostrar("Veículo cadastrado: " + campoCodigo.getText());
            // Limpa só código e modelo; estação e bateria ficam para facilitar cadastros em sequência
            campoCodigo.setText("");
            campoModelo.setText("");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

    // Mesmo roteiro, agora para o usuário
    private void cadastrarUsuario() {
        try {
            TipoPlano tipoPlano = (TipoPlano) comboTipoPlano.getSelectedItem();
            // tipoPlano.criar() gera o objeto do plano escolhido (Avulso, Mensal ou Universitário)
            sistema.cadastrarUsuario(campoNomeUsuario.getText(), campoEmail.getText(), tipoPlano.criar());
            salvar();
            mostrar("Usuário cadastrado: " + campoNomeUsuario.getText());
            campoNomeUsuario.setText("");
            campoEmail.setText("");
        } catch (RegraDeNegocioException e) {
            mostrarErro(e);
        }
    }

}
