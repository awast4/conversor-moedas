package org.example;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Conversor {


    private static final String MINHA_CHAVE_API = "1bc2757b8e59ed744a66615c";
    private static final String URL_BASE = "https://v6.exchangerate-api.com/v6/";


    private static final HttpClient cliente = HttpClient.newHttpClient();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean rodando = true;

        while (rodando) {

            System.out.println("\n******************************************");
            System.out.println("### Bem-vindo ao Conversor de Moedas ###");
            System.out.println("Escolha uma das 6 opções de conversão:");
            System.out.println("1. Real (BRL) -> Dólar (USD)");
            System.out.println("2. Dólar (USD) -> Real (BRL)");
            System.out.println("3. Real (BRL) -> Euro (EUR)");
            System.out.println("4. Euro (EUR) -> Real (BRL)");
            System.out.println("5. Real (BRL) -> Iene (JPY)");
            System.out.println("6. Dólar (USD) -> Euro (EUR)");
            System.out.println("7. Sair do programa");
            System.out.println("******************************************");
            System.out.print("Digite sua escolha (1-7): ");

            try {
                int escolha = scanner.nextInt();
                scanner.nextLine();


                if (escolha == 7) {
                    rodando = false;
                    continue;
                }


                if (escolha < 1 || escolha > 7) {
                    System.out.println("!!! Opção inválida. Por favor, escolha um número entre 1 e 7.");
                    continue;
                }

                System.out.print("Digite o valor que deseja converter: ");
                double valor = scanner.nextDouble();
                scanner.nextLine();


                switch (escolha) {
                    case 1:
                        fazerConversao("BRL", "USD", valor);
                        break;
                    case 2:
                        fazerConversao("USD", "BRL", valor);
                        break;
                    case 3:
                        fazerConversao("BRL", "EUR", valor);
                        break;
                    case 4:
                        fazerConversao("EUR", "BRL", valor);
                        break;
                    case 5:
                        fazerConversao("BRL", "JPY", valor);
                        break;
                    case 6:
                        fazerConversao("USD", "EUR", valor);
                        break;
                }

            } catch (InputMismatchException e) {
                System.out.println("!!! Erro: Entrada inválida. Você deve digitar um número.");
                scanner.nextLine();
            }
        }

        System.out.println("\nObrigado por usar o conversor. Programa finalizado!");
        scanner.close();
    }


    public static void fazerConversao(String moedaDe, String moedaPara, double valor) {

        String urlCompleta = URL_BASE + MINHA_CHAVE_API + "/pair/" + moedaDe + "/" + moedaPara + "/" + valor;



        try {

            HttpRequest requisicao = HttpRequest.newBuilder()
                    .uri(URI.create(urlCompleta))
                    .build();

            HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());


            System.out.println("DEBUG: Resposta da API = " + resposta.body());


            JsonObject jsonObjeto = JsonParser.parseString(resposta.body()).getAsJsonObject();



            if (resposta.statusCode() == 200 && jsonObjeto.get("result").getAsString().equals("success")) {

                double valorConvertido = jsonObjeto.get("conversion_result").getAsDouble();


                System.out.println("----------------------------------------");
                System.out.printf("RESULTADO: %.2f %s = %.2f %s%n",
                        valor, moedaDe, valorConvertido, moedaPara);
                System.out.println("----------------------------------------");
            } else {

                String tipoErro = jsonObjeto.get("error-type").getAsString();
                System.out.println("!!! Erro da API: " + tipoErro);
            }

        } catch (Exception e) {

            System.out.println("!!! Ocorreu um erro durante a requisição: " + e.getMessage());
        }
    }
}