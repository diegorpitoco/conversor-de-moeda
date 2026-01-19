import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Principal {
    public static void main(String[] args) {
        Locale ptBr = Locale.forLanguageTag("pt-BR");
        Scanner leitura = new Scanner(System.in).useLocale(ptBr);

        String apiKey = lerApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("Digite sua chave da API (ExchangeRate-API): ");
            apiKey = leitura.nextLine().trim();
        }
        if (apiKey.isEmpty()) {
            System.out.println("Chave da API vazia. Encerrando.");
            leitura.close();
            return;
        }

        ConsultaCambio consultaCambio = new ConsultaCambio(apiKey);
        GeradorDeArquivo gerador = new GeradorDeArquivo();
        List<String> historico = new ArrayList<>();
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        int opcao = -1;
        while (opcao != 0) {
            System.out.println();
            System.out.println("===== Conversor de Moedas =====");
            System.out.println("1) USD -> BRL");
            System.out.println("2) BRL -> USD");
            System.out.println("3) USD -> ARS");
            System.out.println("4) USD -> COP");
            System.out.println("5) BRL -> CLP");
            System.out.println("6) BOB -> USD");
            System.out.println("7) Ver historico");
            System.out.println("0) Sair");
            System.out.print("Escolha uma opcao: ");

            opcao = lerInteiro(leitura);

            if (opcao == 0) {
                break;
            }

            if (opcao == 7) {
                if (historico.isEmpty()) {
                    System.out.println("Nenhuma conversao realizada ainda.");
                } else {
                    System.out.println("===== Historico =====");
                    for (String item : historico) {
                        System.out.println(item);
                    }
                }
                continue;
            }

            String base = null;
            String alvo = null;
            String label = null;

            switch (opcao) {
                case 1:
                    base = "USD";
                    alvo = "BRL";
                    label = "USD para BRL";
                    break;
                case 2:
                    base = "BRL";
                    alvo = "USD";
                    label = "BRL para USD";
                    break;
                case 3:
                    base = "USD";
                    alvo = "ARS";
                    label = "USD para ARS";
                    break;
                case 4:
                    base = "USD";
                    alvo = "COP";
                    label = "USD para COP";
                    break;
                case 5:
                    base = "BRL";
                    alvo = "CLP";
                    label = "BRL para CLP";
                    break;
                case 6:
                    base = "BOB";
                    alvo = "USD";
                    label = "BOB para USD";
                    break;
                default:
                    System.out.println("Opcao invalida.");
                    continue;
            }

            System.out.print("Digite o valor para converter: ");
            double valor = lerDouble(leitura);

            try {
                Cambio cambio = consultaCambio.buscaCambio(base, alvo);
                double convertido = valor * cambio.conversion_rate();
                System.out.printf(ptBr, "Conversao %s: %.2f -> %.2f%n", label, valor, convertido);
                gerador.salvaJson(cambio);
                String dataHora = LocalDateTime.now().format(formatoData);
                String registro = dataHora + " - " + label + " - " + String.format(ptBr, "%.2f -> %.2f", valor, convertido);
                historico.add(registro);
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
                System.out.println("Finalizando a aplicacao.");
                break;
            } catch (IOException e) {
                System.out.println("Nao foi possivel salvar o arquivo.");
            }
        }

        System.out.println("Programa finalizado.");
        leitura.close();
    }

    private static int lerInteiro(Scanner leitura) {
        while (true) {
            String texto = leitura.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.print("Opcao invalida. Digite um numero inteiro: ");
            }
        }
    }

    private static double lerDouble(Scanner leitura) {
        while (true) {
            String texto = leitura.nextLine().trim();
            if (texto.contains(",")) {
                texto = texto.replace(",", ".");
            }
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.print("Valor invalido. Digite um numero: ");
            }
        }
    }

    private static String lerApiKey() {
        try {
            Path caminho = Path.of("api-key.txt");
            if (Files.exists(caminho)) {
                String conteudo = Files.readString(caminho).trim();
                if (!conteudo.isEmpty()) {
                    return conteudo;
                }
            }
        } catch (IOException e) {
            // se falhar, o programa pede a chave no console
        }

        String chaveEnv = System.getenv("EXCHANGE_RATE_API_KEY");
        if (chaveEnv != null && !chaveEnv.isBlank()) {
            return chaveEnv.trim();
        }

        return "";
    }
}
