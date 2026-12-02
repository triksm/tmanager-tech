package br.com.tmanagertech.data;

import br.com.tmanagertech.model.Cliente;
import br.com.tmanagertech.model.Equipamento;
import br.com.tmanagertech.model.OrdemServico;
import br.com.tmanagertech.model.StatusOrdem;
import br.com.tmanagertech.model.Tecnico;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DadosBanco {
    public Cliente adicionarCliente(String nome, String telefone, String email) {
        Cliente validado = new Cliente(0, nome, telefone, email == null ? "" : email);
        String sql = "INSERT INTO cliente (nome, telefone, email) VALUES (?, ?, ?)";
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, validado.nome().trim());
            comando.setString(2, validado.telefone().trim());
            comando.setString(3, validado.email().trim());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    return new Cliente(chaves.getInt(1), validado.nome().trim(),
                            validado.telefone().trim(), validado.email().trim());
                }
            }
            throw new BancoException("O MySQL não retornou o código do cliente.", null);
        } catch (SQLException ex) {
            throw erro("Não foi possível cadastrar o cliente.", ex);
        }
    }

    public Equipamento adicionarEquipamento(Cliente cliente, String tipo, String marca,
                                              String modelo, String numeroSerie) {
        Equipamento validado = new Equipamento(0, cliente, tipo, marca, modelo,
                numeroSerie == null ? "" : numeroSerie);
        String sql = "INSERT INTO equipamento (id_cliente, tipo, marca, modelo, numero_serie) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, cliente.id());
            comando.setString(2, validado.tipo().trim());
            comando.setString(3, validado.marca().trim());
            comando.setString(4, validado.modelo().trim());
            comando.setString(5, validado.numeroSerie().trim());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    return new Equipamento(chaves.getInt(1), cliente, validado.tipo().trim(),
                            validado.marca().trim(), validado.modelo().trim(), validado.numeroSerie().trim());
                }
            }
            throw new BancoException("O MySQL não retornou o código do equipamento.", null);
        } catch (SQLException ex) {
            throw erro("Não foi possível cadastrar o equipamento.", ex);
        }
    }

    public OrdemServico adicionarOrdem(Equipamento equipamento, Tecnico tecnico, String problema) {
        OrdemServico validada = new OrdemServico(0, equipamento, tecnico, LocalDate.now(), problema);
        String sql = "INSERT INTO ordem_servico (id_equipamento, id_tecnico, data_abertura, problema_relatado, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setInt(1, equipamento.id());
            comando.setInt(2, tecnico.id());
            comando.setDate(3, Date.valueOf(validada.getDataAbertura()));
            comando.setString(4, validada.getProblemaRelatado().trim());
            comando.setString(5, validada.getStatus().name());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    return new OrdemServico(chaves.getInt(1), equipamento, tecnico,
                            validada.getDataAbertura(), validada.getProblemaRelatado());
                }
            }
            throw new BancoException("O MySQL não retornou o código da ordem.", null);
        } catch (SQLException ex) {
            throw erro("Não foi possível abrir a ordem de serviço.", ex);
        }
    }

    public void atualizarStatus(int idOrdem, StatusOrdem status) {
        String sql = "UPDATE ordem_servico SET status = ? WHERE id_ordem = ? "
                + "AND (? <> 'ENTREGUE' OR status = 'FINALIZADA')";
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, status.name());
            comando.setInt(2, idOrdem);
            comando.setString(3, status.name());
            if (comando.executeUpdate() == 0) {
                throw new BancoException("Ordem não encontrada ou entrega sem finalização prévia.", null);
            }
        } catch (SQLException ex) {
            throw erro("Não foi possível atualizar o status.", ex);
        }
    }

    public List<Cliente> getClientes() {
        String sql = "SELECT id_cliente, nome, telefone, email FROM cliente ORDER BY nome";
        List<Cliente> resultado = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet dados = comando.executeQuery()) {
            while (dados.next()) {
                resultado.add(new Cliente(dados.getInt("id_cliente"), dados.getString("nome"),
                        dados.getString("telefone"), dados.getString("email")));
            }
            return resultado;
        } catch (SQLException ex) {
            throw erro("Não foi possível consultar os clientes.", ex);
        }
    }

    public List<Equipamento> getEquipamentos() {
        String sql = """
                SELECT e.id_equipamento, e.tipo, e.marca, e.modelo, e.numero_serie,
                       c.id_cliente, c.nome, c.telefone, c.email
                  FROM equipamento e
                  JOIN cliente c ON c.id_cliente = e.id_cliente
                 ORDER BY c.nome, e.marca, e.modelo
                """;
        List<Equipamento> resultado = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet dados = comando.executeQuery()) {
            while (dados.next()) {
                Cliente cliente = clienteDoResultado(dados);
                resultado.add(new Equipamento(dados.getInt("id_equipamento"), cliente,
                        dados.getString("tipo"), dados.getString("marca"),
                        dados.getString("modelo"), dados.getString("numero_serie")));
            }
            return resultado;
        } catch (SQLException ex) {
            throw erro("Não foi possível consultar os equipamentos.", ex);
        }
    }

    public List<Tecnico> getTecnicos() {
        String sql = "SELECT id_tecnico, nome, especialidade, telefone FROM tecnico ORDER BY nome";
        List<Tecnico> resultado = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet dados = comando.executeQuery()) {
            while (dados.next()) {
                resultado.add(new Tecnico(dados.getInt("id_tecnico"), dados.getString("nome"),
                        dados.getString("especialidade"), dados.getString("telefone")));
            }
            return resultado;
        } catch (SQLException ex) {
            throw erro("Não foi possível consultar os técnicos.", ex);
        }
    }

    public List<OrdemServico> getOrdens() {
        String sql = """
                SELECT os.id_ordem, os.data_abertura, os.problema_relatado, os.status,
                       e.id_equipamento, e.tipo, e.marca, e.modelo, e.numero_serie,
                       c.id_cliente, c.nome, c.telefone, c.email,
                       t.id_tecnico, t.nome AS tecnico_nome, t.especialidade, t.telefone AS tecnico_telefone
                  FROM ordem_servico os
                  JOIN equipamento e ON e.id_equipamento = os.id_equipamento
                  JOIN cliente c ON c.id_cliente = e.id_cliente
                  JOIN tecnico t ON t.id_tecnico = os.id_tecnico
                 ORDER BY os.id_ordem DESC
                """;
        List<OrdemServico> resultado = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.abrir();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet dados = comando.executeQuery()) {
            while (dados.next()) {
                Cliente cliente = clienteDoResultado(dados);
                Equipamento equipamento = new Equipamento(dados.getInt("id_equipamento"), cliente,
                        dados.getString("tipo"), dados.getString("marca"), dados.getString("modelo"),
                        dados.getString("numero_serie"));
                Tecnico tecnico = new Tecnico(dados.getInt("id_tecnico"), dados.getString("tecnico_nome"),
                        dados.getString("especialidade"), dados.getString("tecnico_telefone"));
                OrdemServico ordem = new OrdemServico(dados.getInt("id_ordem"), equipamento, tecnico,
                        dados.getDate("data_abertura").toLocalDate(), dados.getString("problema_relatado"));
                ordem.setStatus(StatusOrdem.valueOf(dados.getString("status")));
                resultado.add(ordem);
            }
            return resultado;
        } catch (SQLException ex) {
            throw erro("Não foi possível consultar as ordens de serviço.", ex);
        }
    }

    private static Cliente clienteDoResultado(ResultSet dados) throws SQLException {
        return new Cliente(dados.getInt("id_cliente"), dados.getString("nome"),
                dados.getString("telefone"), dados.getString("email"));
    }

    private static BancoException erro(String mensagem, SQLException causa) {
        return new BancoException(mensagem + " Detalhe: " + causa.getMessage(), causa);
    }
}

