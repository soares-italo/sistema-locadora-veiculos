
package cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import conectaBD.ConectaPostgres;

public class ClienteDAO {

    // CREATE
    public void cadastrarCliente(Cliente cliente) {

        String sql = "INSERT INTO cliente "
                + "(cpf_cliente, nome_cliente, telefone_cliente, email_cliente) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = ConectaPostgres.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cliente.getCpfCliente());
            stmt.setString(2, cliente.getNomeCliente());
            stmt.setString(3, cliente.getTelefoneCliente());
            stmt.setString(4, cliente.getEmailCliente());

            stmt.executeUpdate();

            System.out.println("Cliente cadastrado com sucesso!");

        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar cliente!");
            e.printStackTrace();
        }
    }

    // READ
    public void listarClientes() {

        String sql = "SELECT * FROM cliente ORDER BY id_cliente";

        try (Connection con = ConectaPostgres.conectar();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println("-------------------------");
                System.out.println("ID: " + rs.getInt("id_cliente"));
                System.out.println("CPF: " + rs.getString("cpf_cliente"));
                System.out.println("Nome: " + rs.getString("nome_cliente"));
                System.out.println("Telefone: " + rs.getString("telefone_cliente"));
                System.out.println("Email: " + rs.getString("email_cliente"));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao consultar clientes!");
            e.printStackTrace();
        }
    }

    // UPDATE
    public void atualizarCliente(int idCliente,
                                  String telefone,
                                  String email) {

        String sql = "UPDATE cliente "
                + "SET telefone_cliente = ?, email_cliente = ? "
                + "WHERE id_cliente = ?";

        try (Connection con = ConectaPostgres.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, telefone);
            stmt.setString(2, email);
            stmt.setInt(3, idCliente);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Cliente atualizado com sucesso!");
            } else {
                System.out.println("Cliente não encontrado!");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar cliente!");
            e.printStackTrace();
        }
    }

    // DELETE
    public void excluirCliente(int idCliente) {

        String sql = "DELETE FROM cliente WHERE id_cliente = ?";

        try (Connection con = ConectaPostgres.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Cliente excluído com sucesso!");
            } else {
                System.out.println("Cliente não encontrado!");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao excluir cliente!");
            e.printStackTrace();
        }
    }
}
