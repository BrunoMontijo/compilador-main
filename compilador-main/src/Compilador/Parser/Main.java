package Compilador.Parser;

import Compilador.Lex;
import java_cup.runtime.Symbol;

import Compilador.AIConsultant;

import java.io.FileReader;
import java.io.Reader;

public class Main {
    public static void main(String[] args) {
        String caminho = args.length > 0
                ? args[0]
                : "C:\\Users\\bruno\\Downloads\\compilador-main\\compilador-main\\src\\Compilador\\Programa\\programa.txt";

        try {
            Reader arquivo = new FileReader(caminho);
            Lex lexer = new Lex(arquivo);
            Parser p = new Parser(lexer);
            Symbol resultado = p.parse();

            if (p.hasErrors()) {
                System.out.println("Erros sintaticos encontrados:");
                for (String erro : p.getErrors()) {
                    System.out.println("- " + erro);
                }


                AIConsultant.askLlama("Erro Sintatico: " + p.getErrors().get(0));
                return;
            }

            AST.Program ast = (AST.Program) resultado.value;
            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.analyze(ast);


            if (semanticAnalyzer.hasErrors()) {
                System.out.println("Erros semanticos encontrados:");
                for (String erro : semanticAnalyzer.getErrors()) {
                    System.out.println("- " + erro);
                }


                AIConsultant.askLlama("Erro Semantico: " + semanticAnalyzer.getErrors().get(0));
                return;
            }

            System.out.println("Analise semantica concluida.");
            System.out.println("Saida do programa:");
            Interpreter interpreter = new Interpreter();
            interpreter.execute(ast);
            System.out.println();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}