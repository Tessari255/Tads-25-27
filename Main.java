/*
 * Trabalho em Dupla
 * Aluno 1: Gabriel Tessari de Andrade
 * Aluno 2: Ricardo Ribavene Mestre
 */

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);
        SistemaAtendimento sistema = new SistemaAtendimento();

        int escolha = -1;

        System.out.println(">>> Simulador de Atendimento Bancario <<<");

        // menu principal
        while (escolha != 0) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Chegada de novo cliente");
            System.out.println("2. Chamar proximo da fila");
            System.out.println("3. Reverter ultimo atendimento");
            System.out.println("4. Exibir relatorio");
            System.out.println("0. Fechar programa");
            System.out.print("Opcao: ");

            try {
                escolha = Integer.parseInt(leitor.nextLine());
            } catch (Exception e) {
                System.out.println("Digite apenas numeros!");
                escolha = -1; // força voltar pro menu
            }

            if (escolha == 1) {
                adicionarCliente(leitor, sistema);
            } else if (escolha == 2) {
                System.out.print("Nome do atendente: ");
                String atendente = leitor.nextLine();
                sistema.chamarProximoCliente(atendente);
            } else if (escolha == 3) {
                sistema.desfazerUltimoAtendimento();
            } else if (escolha == 4) {
                sistema.gerarRelatorio();
            } else if (escolha == 0) {
                System.out.println("Encerrando programa...");
            } else {
                System.out.println("Opcao invalida!");
            }
        }

        leitor.close();
    }

    // função para ler e adicionar cliente
    public static void adicionarCliente(Scanner leitor, SistemaAtendimento sistema) {
        System.out.print("Nome do cliente: ");
        String nome = leitor.nextLine();

        System.out.print("Tipo de atendimento (1-Comum, 2-Prioritario): ");
        int tipo = Integer.parseInt(leitor.nextLine());

        Cliente novoCliente;
        if (tipo == 2) {
            novoCliente = new Cliente(nome, "Prioritario");
        } else {
            novoCliente = new Cliente(nome, "Comum");
        }

        sistema.adicionarCliente(novoCliente);
    }
}

// --------------------------- CLASSES ------------------------------

class SistemaAtendimento {
    private FilaEncadeada filaComum;
    private FilaEncadeada filaPrioritaria;
    private PilhaEncadeada historico;
    private int totalAtendidos;

    public SistemaAtendimento() {
        filaComum = new FilaEncadeada();
        filaPrioritaria = new FilaEncadeada();
        historico = new PilhaEncadeada();
        totalAtendidos = 0;
    }

    public void adicionarCliente(Cliente c) {
        if (c.getPrioridade() == 1) {
            filaPrioritaria.inserir(c);
            System.out.println("Cliente " + c.getNome() + " entrou na fila PRIORITARIA");
        } else {
            filaComum.inserir(c);
            System.out.println("Cliente " + c.getNome() + " entrou na fila COMUM");
        }
    }

    public void chamarProximoCliente(String atendente) {
        Cliente c;
        if (!filaPrioritaria.estaVazia()) {
            c = (Cliente) filaPrioritaria.remover();
        } else if (!filaComum.estaVazia()) {
            c = (Cliente) filaComum.remover();
        } else {
            System.out.println("Nenhum cliente na fila!");
            return;
        }

        c.setAtendente(atendente);
        totalAtendidos++;
        historico.empurrar(c);

        System.out.println("\nChamando: " + c.getNome() + " (" + c.getTipoAtendimento() + ")");
        System.out.println("Atendente: " + atendente);
    }

    public void desfazerUltimoAtendimento() {
        if (historico.estaVazia()) {
            System.out.println("Nao ha atendimento para desfazer.");
            return;
        }

        Cliente c = (Cliente) historico.puxar();
        c.setAtendente(null);

        if (c.getPrioridade() == 1) {
            filaPrioritaria.inserir(c);
        } else {
            filaComum.inserir(c);
        }

        totalAtendidos--;
        System.out.println("Atendimento de " + c.getNome() + " foi desfeito e voltou para a fila.");
    }

    public void gerarRelatorio() {
        System.out.println("\n--- Relatorio ---");
        System.out.println("Total atendidos: " + totalAtendidos);
        System.out.println("Na fila comum: " + filaComum.tamanho());
        System.out.println("Na fila prioritaria: " + filaPrioritaria.tamanho());
    }
}

class Cliente {
    private String nome;
    private String tipoAtendimento;
    private int prioridade; // 0 = comum, 1 = prioritario
    private String atendente;

    public Cliente(String nome, String tipoAtendimento) {
        this.nome = nome;
        this.tipoAtendimento = tipoAtendimento;
        this.prioridade = tipoAtendimento.equalsIgnoreCase("Prioritario") ? 1 : 0;
        this.atendente = null;
    }

    public String getNome() { return nome; }
    public String getTipoAtendimento() { return tipoAtendimento; }
    public int getPrioridade() { return prioridade; }
    public void setAtendente(String atendente) { this.atendente = atendente; }
}

class No {
    Object dado;
    No proximo;

    public No(Object dado) {
        this.dado = dado;
    }
}

// fila encadeada
class FilaEncadeada {
    private No inicio;
    private No fim;
    private int qtd;

    public void inserir(Object dado) {
        No novo = new No(dado);
        if (fim != null) fim.proximo = novo;
        fim = novo;
        if (inicio == null) inicio = novo;
        qtd++;
    }

    public Object remover() {
        if (inicio == null) return null;
        Object valor = inicio.dado;
        inicio = inicio.proximo;
        if (inicio == null) fim = null;
        qtd--;
        return valor;
    }

    public boolean estaVazia() {
        return inicio == null;
    }

    public int tamanho() {
        return qtd;
    }
}

// pilha encadeada
class PilhaEncadeada {
    private No topo;

    public boolean estaVazia() {
        return topo == null;
    }

    public void empurrar(Object dado) {
        No novo = new No(dado);
        novo.proximo = topo;
        topo = novo;
    }

    public Object puxar() {
        if (estaVazia()) return null;
        Object valor = topo.dado;
        topo = topo.proximo;
        return valor;
    }
}