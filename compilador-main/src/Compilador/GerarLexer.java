package Compilador;

public class GerarLexer {

    public static void main(String[] args) {
        String path = "C:\\Users\\bruno\\Downloads\\compilador-main\\compilador-main\\src\\Compilador\\especificacao.flex";
        gerarLexer(path);
    }

    public static void gerarLexer(String path) {
        try {
            String[] jflexArgs = { path };
            jflex.Main.generate(jflexArgs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
