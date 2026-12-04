
package conectaBD;

import java.sql.Connection;
import java.sql.SQLException;

public class testeConexaoBD {

    public static void main(String[] args) {

        try {
            Connection con = ConectaPostgres.conectar();

            System.out.println("Conexão realizada com sucesso!");
            System.out.println("Banco de dados: locacao");

            con.close();

        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao banco!");
            e.printStackTrace();
        }
    }
}
