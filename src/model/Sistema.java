package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Ponto de entrada das operações do serviço de compartilhamento de veículos.
 * Reúne as estações, os veículos, os usuários e as viagens, e oferece as
 * operações de cadastro, uso e consulta. quem usa essa classe, como as tela,
 * identifica os objetos por texto.
 * Pode ser grava em disco por meio de Persistencia.
 * Todas as operações lançam RegraDeNegocioException quando uma regra de
 * negócio é violada.
 */
public class Sistema implements Serializable {

    private final ArrayList<Estacao> estacoes = new ArrayList<>();
    private final ArrayList<Veiculo> veiculos = new ArrayList<>();
    private final ArrayList<Usuario> usuarios = new ArrayList<>();
    private final ArrayList<Viagem> viagens = new ArrayList<>();

    /**
     * Busca uma estação pelo nome.
     *
     * @param nome Nome da estação sem identificar maiúsculas de minúsculas
     * @return estação encontrada
     * @throws RegraDeNegocioException se não existir estação com esse nome
     */
    public Estacao buscarEstacao(String nome) {
        for (Estacao e : estacoes) {
            if (e.getNome().equalsIgnoreCase(nome)) {
                return e;
            }
        }
        throw new RegraDeNegocioException("Estação não encontrada.");
    }

    /**
     * Busca um usuário pelo e-mail.
     *
     * @param email E-mail do usuário sem identificar maiúsculas e minúsculas
     * @return usuário encontrado
     * @throws RegraDeNegocioException se não existir usuário com esse email
     */
    public Usuario buscarUsuario(String email) {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        throw new RegraDeNegocioException("Usuário não encontrado.");
    }

    /**
     * Busca um veículo pelo código.
     *
     * @param codigo Código do veículo, sem diferenciar maiúsculas de minúsculas
     * @return veículo encontrado
     * @throws RegraDeNegocioException se não existir veículo com esse código
     */
    public Veiculo buscarVeiculo(String codigo) {
        for (Veiculo v : veiculos) {
            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                return v;
            }
        }
        throw new RegraDeNegocioException("Veículo não encontrado.");
    }

    /**
     * Cadastra uma nova estação, vazia.
     *
     * @param nome Nome da estação deve ser único
     * @param vagas Quantidade de vagas deve eer maior que zero
     * @throws RegraDeNegocioException se já existir uma estação com esse
     *                                 nome, ou se o nome ou as vagas
     *                                 forem inválidos
     */
    public void cadastrarEstacao(String nome, int vagas) {
        for (Estacao e : estacoes) {
            if (e.getNome().equalsIgnoreCase(nome)) {
                throw new RegraDeNegocioException("Já existe uma estação com esse nome.");
            }
        }

        Estacao novaEstacao = new Estacao(nome, vagas);
        estacoes.add(novaEstacao);
    }

    /**
     * Cadastra um novo usuário, com saldo zero.
     *
     * @param nome Nome do usuário
     * @param email E-mail do usuário deve ser único
     * @param plano Plano contratado pelo usuário
     * @throws RegraDeNegocioException se já existir um usuário com esse
     *                                 e-mail ou se algum dado for inválido
     */
    public void cadastrarUsuario(String nome, String email, Plano plano) {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new RegraDeNegocioException("Já existe um usuário com esse e-mail.");
            }
        }

        Usuario novoUsuario = new Usuario(nome, email, plano);
        usuarios.add(novoUsuario);
    }

    /**
     * Cadsatra um novo veículo em uma estação, já disponível.
     *
     * @param tipo Tipo do veículo
     * @param codigo Código do veículo deve ser único
     * @param modelo Modelo do veículo
     * @param nomeEstacao Nome da estação onde o veículo será colocado
     * @param bateria Carga inicial da bateria de 0 a 100. É ignorada para
     *                veículos sem bateria
     * @throws RegraDeNegocioException se o tipo, o código ou o modelo não
     *         forem informados, se já existor um veículo com esse código, se
     *         a estação não existir ou não tive vagas, ou se a bateria for
     *         inválida
     */
    public void cadastrarVeiculo(TipoVeiculo tipo, String codigo, String modelo, String nomeEstacao, int bateria) {
        if (tipo == null) {
            throw new RegraDeNegocioException("Tipo obrigatório.");
        }
        if (codigo == null || codigo.isBlank()) {
            throw new RegraDeNegocioException("Código obrigatório.");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new RegraDeNegocioException("Modelo obrigatório.");
        }

        for (Veiculo v : veiculos) {
            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                throw new RegraDeNegocioException("Já existe um veículo com esse código.");
            }
        }

        Estacao estacao = buscarEstacao(nomeEstacao);
        Veiculo novoVeiculo = tipo.criar(codigo, modelo, estacao, bateria);
        veiculos.add(novoVeiculo);
    }

    /**
     * Adiciona cédito ao saldo de um usuário.
     *
     * @param email E-mail do usuário
     * @param valor Valor da recarga em reias deve ser positivo
     * @param dataHora Data e hora da recarga
     * @throws RegraDeNegocioException se o usuário não existir ou se o
     *         valor ou a data e hora forem inválidos
     */
    public void registrarRecarga(String email, BigDecimal valor, LocalDateTime dataHora) {
        Usuario usuario = buscarUsuario(email);
        usuario.recarregar(valor, dataHora);
    }

    /**
     * Inicia uma viagem de um usuário com um veículo e a registra no sistema.
     *
     * @param email E-mail do usuário
     * @param codigoVeiculo Código do veículo a ser usado
     * @param inicio Data e hora do início
     * @return viagem iniciada
     * @throws RegraDeNegocioException se o usuário ou o veículo não existirem,
     *         ou se a viagem não puder começar
     */
    public Viagem iniciarViagem(String email, String codigoVeiculo, LocalDateTime inicio) {
        Usuario usuario = buscarUsuario(email);
        Veiculo veiculo = buscarVeiculo(codigoVeiculo);

        Viagem viagem = new Viagem(usuario, veiculo, inicio);
        viagens.add(viagem);
        return viagem;
    }

    /**
     * Encerra a viagem em andamento de um usuário, devolvendo o veículo na
     * estação de destino e debitando o valor do saldo.
     *
     * @param email E-mail do usuário
     * @param nomeEstacaoDestino Nome da estação onde o veículo é devolvido
     * @param termino Data e hora do término
     * @return viagem encerrada já com duração e valor calculados
     * @throws RegraDeNegocioException se o usuário ou a estação não existirem,
     *         se o usuário não tive viagem em andamento ou se a viagem não
     *         puder ser encerrada
     */
    public Viagem encerrarViagem(String email, String nomeEstacaoDestino, LocalDateTime termino) {
        Usuario usuario = buscarUsuario(email);

        Viagem viagem = usuario.getViagemAtual();
        if (viagem == null) {
            throw new RegraDeNegocioException("O usuário não possui viagem em andamento.");
        }

        Estacao destino = buscarEstacao(nomeEstacaoDestino);
        viagem.encerrar(destino, termino);
        return viagem;
    }

    /**
     * Envia o veículo para manutenção.
     *
     * @param codigo Código do veículo
     * @throws RegraDeNegocioException se o veículo não existir ou estiver em uso
     */
    public void enviarParaManutencao(String codigo) {
        buscarVeiculo(codigo).enviarParaManutencao();
    }

    /**
     * Conclui a manutenção de um veículo e o deixa disponpivel.
     *
     * @param codigo Código do veículo
     * @throws RegraDeNegocioException se o veícuçp não existir ou não
     *                                 tiver em manutenção
     */
    public void concluirManutencao(String codigo) {
        buscarVeiculo(codigo).concluirManutencao();
    }

    /**
     * Recarrega a bateria de um veículo elétrico até 100%.
     *
     * @param codigo Código do veículo
     * @throws RegraDeNegocioException se o veículo não existir, não tiver
     *                                 bateria ou estiver em uso
     */
    public void recarregarBateria(String codigo) {
        buscarVeiculo(codigo).recarregar();
    }

    /**
     * Lista os veículos disponíveis em uma estação.
     *
     * @param nomeEstacao Nome da estação
     * @return texto com a descrição de cada veículo disponível, uma por
     *         linha, ou "Nenhum veículo disponível nesta estação" se não
     *         houver nenhum
     * @throws RegraDeNegocioException se a estação não existir
     */
    public String consultarDisponiveis(String nomeEstacao) {
        Estacao estacao = buscarEstacao(nomeEstacao);
        ArrayList<Veiculo> disponiveis = estacao.getDisponiveis();

        if (disponiveis.isEmpty()) {
            return "Nenhum veículo disponível nesta estação";
        }

        StringBuilder texto = new StringBuilder();
        for (Veiculo v : disponiveis) {
            texto.append(v.descricao());
            texto.append("\n");
        }

        return texto.toString();
    }

    /**
     * Emite o extrato da conta de um usuário.
     *
     * @param email E-mail do usuário
     * @return texto do extrato no formato descrito em Usuario.emitirExtrato()
     * @throws RegraDeNegocioException se o usuário não existir
     */
    public String emitirExtrato(String email) {
        Usuario usuario = buscarUsuario(email);
        return usuario.emitirExtrato();
    }

    /**
     * Consulta o faturamento das viagens encerradas em um período, agrupado
     * por tipo de veículo. Cada viagem entra no dia em que terminou, e as duas
     * datas do período são incluídas. Viagens ainda em andamento não são contadas.
     *
     * @param inicial Primeiro dia do período
     * @param fim  Último dia do período, não pode ser anterior ao inicial
     * @return texto com o faturamento por tipo de veículo e o total geral
     * @throws RegraDeNegocioException se alguma data for nula se a data final
     *                                 for anterior a inicial
     */
    public String consultarFaturamento(LocalDate inicial, LocalDate fim) {
        if (inicial == null || fim == null) {
            throw new RegraDeNegocioException("Informe a data inicial e a data fim.");
        }
        if (fim.isBefore(inicial)) {
            throw new RegraDeNegocioException("A data final não pode ser anterior à inicial.");
        }

        StringBuilder texto = new StringBuilder();
        int quantidadeGeral = 0;
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (TipoVeiculo tipo : TipoVeiculo.values()) {
            int quantidade = 0;
            BigDecimal total = BigDecimal.ZERO;

            for (Viagem v : viagens) {
                if (!v.isEncerrada()) {
                    continue;
                }
                if (v.getVeiculo().tipo() != tipo) {
                    continue;
                }
                LocalDate dia = v.getTermino().toLocalDate();
                if (dia.isBefore(inicial) || dia.isAfter(fim)) {
                    continue;
                }

                quantidade++;
                total = total.add(v.getValorPago());
            }

            texto.append(tipo);
            texto.append(": ");
            texto.append(quantidade);
            texto.append(" viagem(ns) - R$ ");
            texto.append(String.format("%.2f", total));
            texto.append("\n");

            quantidadeGeral += quantidade;
            totalGeral = totalGeral.add(total);
        }

        texto.append("TOTAL GERAL: ");
        texto.append(quantidadeGeral);
        texto.append(" viagem(ns) - R$ ");
        texto.append(String.format("%.2f", totalGeral));
        texto.append("\n");

        return texto.toString();
    }
}
