package Compilador.Parser;

import Compilador.Lex;
import java_cup.runtime.Symbol;
import javax.swing.*;
import java.awt.*;
import java.io.StringReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FormCompilador extends JFrame {

    private JTextArea txtEditor;
    private JTextArea txtConsole;
    private JButton btnCompilar;
    private JButton btnDicaSLM;
    private JButton btnAplicarCorrecao;

    // Guarda o último erro encontrado para passar para a IA
    private String ultimoErro = "";
    private String codigoPendente = "";

    public FormCompilador() {
        setTitle("Compilador com SLM Local (Llama 3)");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Estilizando o Editor de Código
        txtEditor = new JTextArea();
        txtEditor.setFont(new Font("Consolas", Font.PLAIN, 15));
        txtEditor.setBackground(new Color(30, 30, 30)); // Tema Escuro estilo VS Code
        txtEditor.setForeground(new Color(220, 220, 220));
        txtEditor.setCaretColor(Color.WHITE);
        JScrollPane scrollEditor = new JScrollPane(txtEditor);
        scrollEditor.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Editor de Código"));

        // Estilizando o Console
        txtConsole = new JTextArea();
        txtConsole.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtConsole.setEditable(false);
        txtConsole.setBackground(new Color(0, 0, 0));
        txtConsole.setForeground(new Color(0, 255, 0));
        JScrollPane scrollConsole = new JScrollPane(txtConsole);
        scrollConsole.setPreferredSize(new Dimension(950, 250));
        scrollConsole.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY), "Terminal / Saída"));

        // Painel de Controle Superior
        JPanel painelControle = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelControle.setBackground(new Color(45, 45, 45));

        btnCompilar = new JButton("▶ Rodar Compilador");
        btnCompilar.setBackground(new Color(0, 122, 204)); // Azul VS Code
        btnCompilar.setForeground(Color.WHITE);

        btnDicaSLM = new JButton("💡 Quick Fix (Corrigir com IA)");
        btnDicaSLM.setBackground(new Color(204, 122, 0));
        btnDicaSLM.setForeground(Color.WHITE);
        btnDicaSLM.setEnabled(false); // Só ativa se o compilador achar erro

        btnAplicarCorrecao = new JButton(" Aplicar Correção");
        btnAplicarCorrecao.setBackground(new Color(34, 197, 94)); // Verde
        btnAplicarCorrecao.setForeground(Color.WHITE);
        btnAplicarCorrecao.setVisible(false); // Fica invisível até a IA responder

        painelControle.add(btnCompilar);
        painelControle.add(btnDicaSLM);
        painelControle.add(btnAplicarCorrecao);

        add(painelControle, BorderLayout.NORTH);
        add(scrollEditor, BorderLayout.CENTER);
        add(scrollConsole, BorderLayout.SOUTH);

        // Redireciona os "prints" do Interpreter (IntelliJ) para o nosso terminal na tela
        redirecionarSaidaTerminal();

        configurarEventos();

        // Código inicial compatível com o seu Lexer
        txtEditor.setText("x = 10;\nvalorSoma = x + 5;\nprintf(z);");
    }


    private void redirecionarSaidaTerminal() {
        java.io.PrintStream printStream = new java.io.PrintStream(new java.io.OutputStream() {
            @Override
            public void write(int b) {
                SwingUtilities.invokeLater(() -> txtConsole.append(String.valueOf((char) b)));
            }

            @Override
            public void write(byte[] b, int off, int len) {
                String text = new String(b, off, len);
                SwingUtilities.invokeLater(() -> txtConsole.append(text));
            }
        });
        System.setOut(printStream); // Tudo que usar System.out.print cai aqui
        System.setErr(printStream); // Erros internos também caem aqui
    }

    private void configurarEventos() {
        for(java.awt.event.ActionListener al : btnCompilar.getActionListeners()) btnCompilar.removeActionListener(al);
        for(java.awt.event.ActionListener al : btnDicaSLM.getActionListeners()) btnDicaSLM.removeActionListener(al);
        for(java.awt.event.ActionListener al : btnAplicarCorrecao.getActionListeners()) btnAplicarCorrecao.removeActionListener(al);

        // Ação do Botão Rodar
        btnCompilar.addActionListener(e -> {
            if (!btnCompilar.isEnabled()) return;
            btnCompilar.setEnabled(false);

            txtConsole.setText("");
            btnDicaSLM.setEnabled(false);
            btnAplicarCorrecao.setVisible(false);
            codigoPendente = "";
            ultimoErro = "";

            String codigoFonte = txtEditor.getText();
            if (codigoFonte.trim().isEmpty()) {
                txtConsole.setText("Terminal: Nenhum código para compilar.");
                btnCompilar.setEnabled(true);
                return;
            }

            try {
                StringReader leitorString = new StringReader(codigoFonte);
                Lex lexer = new Lex(leitorString);
                Parser p = new Parser(lexer);
                Symbol resultado = p.parse();

                if (p.hasErrors()) {
                    txtConsole.setForeground(Color.RED);
                    txtConsole.append("Erros sintáticos encontrados:\n");

                    java.util.Set<String> errosUnicos = new java.util.LinkedHashSet<>(p.getErrors());
                    for (String erro : errosUnicos) {
                        txtConsole.append("- " + erro + "\n");
                    }
                    ultimoErro = "Erro Sintatico: " + errosUnicos.iterator().next();

                    btnDicaSLM.setEnabled(true);
                    btnCompilar.setEnabled(true);
                    return;
                }

                AST.Program ast = (AST.Program) resultado.value;
                SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
                semanticAnalyzer.analyze(ast);

                if (semanticAnalyzer.hasErrors()) {
                    txtConsole.setForeground(Color.RED);
                    txtConsole.append("Erros semânticos encontrados:\n");

                    java.util.Set<String> errosUnicosSem = new java.util.LinkedHashSet<>(semanticAnalyzer.getErrors());
                    for (String erro : errosUnicosSem) {
                        txtConsole.append("- " + erro + "\n");
                    }
                    ultimoErro = "Erro Semantico: " + errosUnicosSem.iterator().next();

                    btnDicaSLM.setEnabled(true);
                    btnCompilar.setEnabled(true);
                    return;
                }

                // EXECUÇÃO SE TUDO ESTIVER CORRETO
                txtConsole.setForeground(Color.GREEN);
                txtConsole.append("Análise concluída com sucesso.\nSaída do programa:\n");

                Interpreter interpreter = new Interpreter();
                interpreter.execute(ast);

            } catch (Exception ex) {
                txtConsole.setForeground(Color.RED);
                txtConsole.setText("Erro interno do compilador: " + ex.getMessage());
            }

            btnCompilar.setEnabled(true);
        });

        // Ação do Botão Quick Fix (Chama a IA)
        btnDicaSLM.addActionListener(e -> {
            // PROTEÇÃO 3: Previne cliques "encavalados" disparando 2 pedidos para a IA local
            if (!btnDicaSLM.isEnabled()) return;
            btnDicaSLM.setEnabled(false);

            String codigoAtual = txtEditor.getText();
            txtConsole.setForeground(Color.ORANGE);
            txtConsole.append("\n\n[SLM Local] Analisando regras da linguagem e pensando na solução...\n(Aguarde alguns segundos)");

            new Thread(() -> {
                try {
                    // INJEÇÃO DE CONTEXTO ULTRA ESTRITO COM DICAS
                    String regrasDaLinguagem = "REGRAS ESTRITAS DA LINGUAGEM CUSTOMIZADA DO ALUNO:\n"
                            + "- Declaração e Casting: NÃO existem palavras-chave de tipo (int, float). É ESTRITAMENTE PROIBIDO usar casting (como '(int)1' ou '(float)x').\n"
                            + "- Ponto e Vírgula: OBRIGATÓRIO no final de TODOS os comandos. PROIBIDO deixar um ';' solto em uma linha vazia.\n"
                            + "- Nomes de Variáveis: Os identificadores DEVEM começar com letra minúscula e conter APENAS LETRAS.\n"
                            + "- Tipos e Matemática: NUNCA faça operações matemáticas com Booleanos. Se o erro mencionar 'exige INT ou FLOAT, mas recebeu BOOLEAN', VOCÊ DEVE OBRIGATORIAMENTE alterar a declaração original das variáveis de 'false' para '0' e de 'true' para '1'. NÃO USE CASTING.\n"
                            + "- Estruturas de Blocos: TODO 'if' ou 'for' que abrir chaves '{' DEVE OBRIGATORIAMENTE ser fechado com '}'. Nunca retorne código pela metade.\n"
                            + "- Impressão na tela: A sintaxe OBRIGATÓRIA e ÚNICA é 'printf(variavel);'. É EXPRESSAMENTE PROIBIDO o uso de aspas ou formatadores do C (como %d, %s, %f).\n"
                            + "- DICA SOBRE 'EOF': Se o erro disser \"proximo de 'EOF'\", adicione o ';' que falta ou feche a chave '}'.\n"
                            + "- Comentários: Não gerar linhas com // ou /* */ no código corrigido.\n"
                            + "RESTRICAO ABSOLUTA: PROIBIDO usar classes, funções, casting e sintaxe de C/Java não listada acima.";

                    String promptModificacao = "Você é um professor de programação auxiliando um aluno. "
                            + "RESPONDA EM PORTUGUÊS (PT-BR). Garanta que o código retornado está COMPLETO e FUNCIONAL, com as chaves fechadas.\n\n"
                            + regrasDaLinguagem + "\n\n"
                            + "O código atual do usuário é:\n"
                            + codigoAtual + "\n\nO compilador encontrou o erro: '" + ultimoErro
                            + "'. Siga EXATAMENTE este formato na resposta:\n\n"
                            + "[Sua explicação curta aqui]\n"
                            + "===CODIGO===\n"
                            + "[O código fonte completo e corrigido aqui]\n\n"
                            + "REGRA VITAL: O código DEVE ser a ÚLTIMA coisa na resposta. NENHUMA palavra, observação ou texto pode ser escrito DEPOIS do código.";

                    String respostaIARaw = AIConsultantObterCodigo(promptModificacao);

                    SwingUtilities.invokeLater(() -> {
                        String respostaIA = respostaIARaw;

                        if (respostaIA != null && respostaIA.startsWith("ERRO_SLM:")) {
                            txtConsole.setForeground(Color.RED);
                            txtConsole.append("\n[FALHA NA IA] " + respostaIA.replace("ERRO_SLM: ", ""));
                            btnDicaSLM.setEnabled(true);
                            return;
                        }

                        String explicacao = "Solução sugerida pela IA encontrada.";
                        String codigoFinal = respostaIA;

                        if (respostaIA != null) {
                            respostaIA = respostaIA.replaceAll("(?i)===\\s*(CÓDIGO CORRIGIDO|CODIGO CORRIGIDO|CÓDIGO)\\s*===", "===CODIGO===");
                            respostaIA = respostaIA.replace("===ANÁLISE DE ERRO===", "").replace("===ANALISE DE ERRO===", "").trim();

                            if (respostaIA.contains("===CODIGO===")) {
                                String[] partes = respostaIA.split("===CODIGO===");
                                explicacao = partes[0].trim();

                                String codigoLimpo = partes[1].replaceAll("//.*", "");
                                codigoLimpo = codigoLimpo.replaceAll("(?s)/\\*.*?\\*/", "");

                                codigoLimpo = codigoLimpo.replaceAll("printf\\s*\\(\\s*\"[^\"]*\"\\s*,\\s*([^)]+)\\s*\\)", "printf($1)");

                                codigoLimpo = codigoLimpo.replaceAll("\\(\\s*(int|float)\\s*\\)\\s*true", "1");
                                codigoLimpo = codigoLimpo.replaceAll("\\(\\s*(int|float)\\s*\\)\\s*false", "0");

                                codigoLimpo = codigoLimpo.replaceAll("\\(\\s*(int|float|boolean)\\s*\\)", "");

                                codigoLimpo = codigoLimpo.replaceAll("(?m)^\\s*;\\s*$", "").trim();


                                int ultimoPontoVirgula = codigoLimpo.lastIndexOf(';');
                                int ultimaChave = codigoLimpo.lastIndexOf('}');
                                int ultimoCaractereValido = Math.max(ultimoPontoVirgula, ultimaChave);

                                if (ultimoCaractereValido != -1) {
                                    codigoFinal = codigoLimpo.substring(0, ultimoCaractereValido + 1).trim();
                                } else {
                                    codigoFinal = codigoLimpo.trim();
                                }
                            }
                        }

                        txtConsole.setForeground(new Color(0, 200, 255)); // Azul claro
                        txtConsole.append("\n\n[DICA DA IA]:\n" + explicacao);
                        txtConsole.append("\n\n-> Se desejar aplicar esta correção, clique no botão ' Aplicar Correção' no topo da tela.");

                        codigoPendente = codigoFinal;
                        btnAplicarCorrecao.setVisible(true);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        txtConsole.setForeground(Color.RED);
                        txtConsole.append("\nErro ao aplicar Quick Fix: " + ex.getMessage());
                        btnDicaSLM.setEnabled(true);
                    });
                }
            }).start();
        });

        // Ação do Botão Aplicar Correção
        btnAplicarCorrecao.addActionListener(e -> {
            if (!codigoPendente.isEmpty()) {
                txtEditor.setText(codigoPendente);

                txtConsole.setText("");
                txtConsole.setForeground(Color.GREEN);
                txtConsole.append("Código corrigido aplicado com sucesso!\n");
                txtConsole.append("------------------------------------------\n");
                txtConsole.append("O código está pronto para nova análise.\n");
                txtConsole.append("Clique em ' Rodar Compilador'.");

                btnAplicarCorrecao.setVisible(false);
                btnDicaSLM.setEnabled(true);
                codigoPendente = "";
            }
        });
    }


    private String decodificarUnicode(String texto) {
        Matcher m = Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(texto);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, Character.toString((char) Integer.parseInt(m.group(1), 16)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private String AIConsultantObterCodigo(String prompt) {
        try {
            // Escapa caracteres perigosos para o JSON
            String promptSeguro = prompt.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");

            String jsonBody = "{\"model\": \"llama3\",\"prompt\": \"" + promptSeguro + "\",\"stream\": false}";

            java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder()
                    .connectTimeout(java.time.Duration.ofSeconds(60))
                    .build();

            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create("http://localhost:11434/api/generate"))
                    .header("Content-Type", "application/json")
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String body = response.body();
                String aiResponse = body.split("\"response\":\"")[1].split("\",\"done\"")[0];

                aiResponse = decodificarUnicode(aiResponse);

                aiResponse = aiResponse.replace("\\n", "\n").replace("\\\"", "\"").replace("\\t", " ");

                aiResponse = aiResponse.replace("```java", "")
                        .replace("```c", "")
                        .replace("```", "")
                        .trim();

                return aiResponse;
            } else {
                throw new Exception("Status " + response.statusCode() + " do servidor local.");
            }
        } catch (Exception e) {
            return "ERRO_SLM: " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormCompilador().setVisible(true));
    }
}