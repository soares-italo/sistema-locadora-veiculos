package cliente;

import java.util.Scanner;

public class MenuCliente {

    public static void main(String[] args) {
        ClienteDAO dao = new ClienteDAO();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n========================================");
                System.out.println("        LOCADORA DE VEÍCULOS");
                System.out.println("         Gestão de clientes");
                System.out.println("========================================");
                System.out.println("1 - Cadastrar cliente");
                System.out.println("2 - Listar clientes");
                System.out.println("3 - Atualizar contato");
                System.out.println("4 - Excluir cliente");
                System.out.println("0 - Sair");

                int opcao = lerNumero(scanner, "Escolha uma opção: ");

                switch (opcao) {
                    case 1:
                        System.out.println("\n--- Novo cliente ---");
                        System.out.print("CPF (11 dígitos): ");
                        String cpf = scanner.nextLine().trim();
                        if (!cpf.matches("[0-9]{11}")) {
                            System.out.println("Informe um CPF com 11 números.");
                            break;
                        }
                        System.out.print("Nome completo: ");
                        String nome = scanner.nextLine().trim();
                        if (nome.isEmpty()) {
                            System.out.println("O nome não pode ficar vazio.");
                            break;
                        }
                        System.out.print("Telefone: ");
                        String telefone = scanner.nextLine().trim();
                        System.out.print("E-mail: ");
                        String email = scanner.nextLine().trim();
                        dao.cadastrarCliente(new Cliente(0, cpf, nome, telefone, email));
                        break;
                    case 2:
                        System.out.println("\n--- Clientes cadastrados ---");
                        dao.listarClientes();
                        break;
                    case 3:
                        System.out.println("\n--- Atualizar contato ---");
                        int id = lerNumero(scanner, "Código do cliente: ");
                        if (id <= 0) {
                            System.out.println("Código inválido.");
                            break;
                        }
                        System.out.print("Novo telefone: ");
                        String novoTelefone = scanner.nextLine().trim();
                        System.out.print("Novo e-mail: ");
                        String novoEmail = scanner.nextLine().trim();
                        dao.atualizarCliente(id, novoTelefone, novoEmail);
                        break;
                    case 4:
                        System.out.println("\n--- Excluir cliente ---");
                        int idExcluir = lerNumero(scanner, "Código do cliente: ");
                        if (idExcluir <= 0) {
                            System.out.println("Código inválido.");
                            break;
                        }
                        System.out.print("Confirma a exclusão? (S/N): ");
                        if (scanner.nextLine().trim().equalsIgnoreCase("S")) {
                            dao.excluirCliente(idExcluir);
                        } else {
                            System.out.println("Exclusão cancelada.");
                        }
                        break;
                    case 0:
                        System.out.println("\nAtendimento encerrado. Até logo!");
                        return;
                    default:
                        System.out.println("Opção inválida. Escolha uma das opções do menu.");
                }
                System.out.print("\nPressione Enter para voltar ao menu...");
                scanner.nextLine();
            }
        }
    }

    // Validação de entrada
    private static int lerNumero(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }
}
