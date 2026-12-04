package consultas;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Scanner;

import conectaBD.ConectaPostgres;

public class ConsultasLocadora {

    private static final NumberFormat MOEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        try (Connection con = ConectaPostgres.conectar();
             Scanner scanner = new Scanner(System.in)) {

            while (true) {
                System.out.println("\n========================================");
                System.out.println("        LOCADORA DE VEÍCULOS");
                System.out.println("         Central de consultas");
                System.out.println("========================================");
                System.out.println("1 - Locações realizadas");
                System.out.println("2 - Histórico de clientes");
                System.out.println("3 - Acessórios contratados");
                System.out.println("4 - Clientes recorrentes");
                System.out.println("5 - Relatório geral de locações");
                System.out.println("6 - Valores das locações");
                System.out.println("7 - Devoluções em atraso");
                System.out.println("8 - Pagamentos realizados");
                System.out.println("9 - Simular devolução de veículo");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");

                int opcao;
                try {
                    opcao = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Digite uma opção numérica válida.");
                    continue;
                }

                try {
                    switch (opcao) {
                        case 1: innerJoin(con); break;
                        case 2: leftJoin(con); break;
                        case 3: relacionamentoNN(con); break;
                        case 4: agrupamento(con); break;
                        case 5: consultarView(con); break;
                        case 6: consultarFunction(con); break;
                        case 7: consultarAtrasos(con); break;
                        case 8: consultarPagamentos(con); break;
                        case 9: demonstrarProcedure(con); break;
                        case 0:
                            System.out.println("\nConsultas encerradas. Até logo!");
                            return;
                        default:
                            System.out.println("Opção inválida. Tente novamente.");
                    }
                } catch (SQLException e) {
                    System.out.println("Não foi possível concluir a operação: " + e.getMessage());
                }
                System.out.print("\nPressione Enter para voltar ao menu...");
                scanner.nextLine();
            }
        } catch (SQLException e) {
            System.out.println("Não foi possível conectar ao banco: " + e.getMessage());
        }
    }

    // INNER JOIN
    private static void innerJoin(Connection con) throws SQLException {
        consultar(con, "Locações realizadas", """
            SELECT l.id_loc AS "Código da locação",
                   c.nome_cliente AS "Cliente",
                   v.modelo_veiculo AS "Veículo",
                   l.valor_loc AS "Valor da locação"
            FROM locacao l
            INNER JOIN cliente c ON l.id_cliente = c.id_cliente
            INNER JOIN veiculo v ON l.id_veiculo = v.id_veiculo
            ORDER BY l.id_loc
            """);
        System.out.println("Todas as locações registradas, com seus clientes e veículos.");
    }

    // LEFT JOIN
    private static void leftJoin(Connection con) throws SQLException {
        consultar(con, "Histórico de clientes", """
            SELECT c.nome_cliente AS "Cliente",
                   COUNT(l.id_loc) AS "Total de locações"
            FROM cliente c
            LEFT JOIN locacao l ON c.id_cliente = l.id_cliente
            GROUP BY c.id_cliente, c.nome_cliente
            ORDER BY c.id_cliente
            """);
        System.out.println("Clientes sem locações também aparecem, com total zero.");
    }

    //N:N
    private static void relacionamentoNN(Connection con) throws SQLException {
        consultar(con, "Acessórios contratados", """
            SELECT l.id_loc AS "Código da locação",
                   a.nome_acessorio AS "Acessório",
                   a.valor_acessorio AS "Valor do acessório"
            FROM locacao l
            INNER JOIN locacao_acessorio la ON l.id_loc = la.id_loc
            INNER JOIN acessorio a ON la.id_acessorio = a.id_acessorio
            ORDER BY l.id_loc
            """);
        System.out.println("Cada registro mostra um acessório contratado em uma locação.");
    }

    // GROUP BY e HAVING
    private static void agrupamento(Connection con) throws SQLException {
        consultar(con, "Clientes recorrentes", """
            SELECT c.nome_cliente AS "Cliente",
                   COUNT(l.id_loc) AS "Total de locações",
                   SUM(l.valor_loc) AS "Total gasto"
            FROM cliente c
            INNER JOIN locacao l ON c.id_cliente = l.id_cliente
            WHERE l.data_devolucao_loc IS NOT NULL
            GROUP BY c.id_cliente, c.nome_cliente
            HAVING COUNT(l.id_loc) >= 2
            ORDER BY SUM(l.valor_loc) DESC
            """);
        System.out.println("Clientes com pelo menos duas locações finalizadas, do maior para o menor gasto.");
    }

    // VIEW
    private static void consultarView(Connection con) throws SQLException {
        consultar(con, "Relatório geral de locações", """
            SELECT id_loc AS "Código da locação",
                   nome_cliente AS "Cliente",
                   placa_veiculo AS "Placa",
                   modelo_veiculo AS "Modelo",
                   nome_categoria AS "Categoria",
                   data_retirada_loc AS "Retirada",
                   data_prevista_loc AS "Devolução prevista",
                   data_devolucao_loc AS "Devolução realizada",
                   valor_loc AS "Valor da locação"
            FROM vw_relatorio_locacoes
            ORDER BY id_loc
            """);
        System.out.println("Visão consolidada dos clientes, veículos, categorias, datas e valores.");
    }

    // FUNCTION
    private static void consultarFunction(Connection con) throws SQLException {
        consultar(con, "Valores das locações", """
            SELECT l.id_loc AS "Código da locação",
                   c.nome_cliente AS "Cliente",
                   calcular_valor_locacao(l.id_loc) AS "Valor calculado"
            FROM locacao l
            INNER JOIN cliente c ON l.id_cliente = c.id_cliente
            ORDER BY l.id_loc
            """);
        System.out.println("O cálculo considera diárias, tarifa especial a partir de sete dias,");
        System.out.println("acessórios e multas por atraso, quando aplicáveis.");
    }

    private static void consultarAtrasos(Connection con) throws SQLException {
        consultar(con, "Devoluções em atraso", """
            SELECT l.id_loc AS "Código da locação",
                   c.nome_cliente AS "Cliente",
                   l.data_prevista_loc AS "Devolução prevista",
                   l.data_devolucao_loc AS "Devolução realizada",
                   l.data_devolucao_loc - l.data_prevista_loc AS "Dias de atraso",
                   l.valor_loc AS "Valor final"
            FROM locacao l
            INNER JOIN cliente c ON l.id_cliente = c.id_cliente
            WHERE l.data_devolucao_loc > l.data_prevista_loc
            ORDER BY l.data_devolucao_loc - l.data_prevista_loc DESC
            """);
        System.out.println("Somente veículos devolvidos após a data prevista aparecem nesta consulta.");
    }

    private static void consultarPagamentos(Connection con) throws SQLException {
        consultar(con, "Pagamentos realizados", """
            SELECT p.id_pagamento AS "Código do pagamento",
                   l.id_loc AS "Código da locação",
                   c.nome_cliente AS "Cliente",
                   p.tipo_pagamento AS "Forma de pagamento",
                   p.data_pagamento AS "Data do pagamento",
                   p.valor_pagamento AS "Valor pago"
            FROM pagamento p
            INNER JOIN locacao l ON p.id_loc = l.id_loc
            INNER JOIN cliente c ON l.id_cliente = c.id_cliente
            ORDER BY p.id_pagamento
            """);
        System.out.println("Pagamentos registrados e vinculados às respectivas locações.");
    }

    // PROCEDURE
    private static void demonstrarProcedure(Connection con) throws SQLException {
        System.out.println("\n--- Simulação de devolução ---");
        System.out.println("Locação de teste: 4 | Devolução: 22/11/2026");
        System.out.println("Esta simulação não altera os dados permanentemente.");

        con.setAutoCommit(false);
        try (Statement stmt = con.createStatement()) {
            int linhas = stmt.executeUpdate("""
                UPDATE locacao
                SET data_devolucao_loc = NULL, valor_loc = 0
                WHERE id_loc = 4
                """);
            if (linhas == 0) {
                System.out.println("Locação de teste não encontrada.");
                return;
            }

            consultar(con, "Antes da devolução (simulação)", """
                SELECT id_loc AS "Código da locação",
                       data_retirada_loc AS "Retirada",
                       data_prevista_loc AS "Devolução prevista",
                       data_devolucao_loc AS "Devolução realizada",
                       valor_loc AS "Valor registrado"
                FROM locacao WHERE id_loc = 4
                """);

            stmt.execute("CALL registrar_devolucao(4, DATE '2026-11-22')");

            consultar(con, "Após a devolução (simulação)", """
                SELECT id_loc AS "Código da locação",
                       data_retirada_loc AS "Retirada",
                       data_prevista_loc AS "Devolução prevista",
                       data_devolucao_loc AS "Devolução realizada",
                       data_devolucao_loc - data_prevista_loc AS "Diferença em dias",
                       valor_loc AS "Valor final"
                FROM locacao WHERE id_loc = 4
                """);
            System.out.println("Devolução simulada com sucesso. O valor final foi recalculado.");
        } finally {
            con.rollback();
            con.setAutoCommit(true);
            System.out.println("Simulação encerrada. Os dados originais foram preservados.");
        }
    }

    // Exibir resultados
    private static void consultar(Connection con, String titulo, String sql)
            throws SQLException {
        System.out.println("\n--- " + titulo + " ---");
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int total = 0;
            while (rs.next()) {
                total++;
                System.out.println("----------------------------------------");
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    String campo = meta.getColumnLabel(i);
                    String valor = rs.getString(i);
                    if (valor == null) {
                        valor = "Não informado";
                    } else if (meta.getColumnType(i) == Types.DATE) {
                        valor = rs.getDate(i).toLocalDate().format(DATA);
                    } else if (campo.startsWith("Valor") || campo.equals("Total gasto")) {
                        valor = MOEDA.format(rs.getBigDecimal(i));
                    } else if (campo.equals("Forma de pagamento")) {
                        switch (valor) {
                            case "CARTAO_CREDITO": valor = "Cartão de crédito"; break;
                            case "CARTAO_DEBITO": valor = "Cartão de débito"; break;
                            case "DINHEIRO": valor = "Dinheiro"; break;
                            default: break;
                        }
                    }
                    System.out.println(campo + ": " + valor);
                }
            }
            System.out.println("----------------------------------------");
            if (total == 0) {
                System.out.println("Nenhum registro encontrado.");
            } else {
                System.out.println("Registros encontrados: " + total);
            }
        }
    }
}
