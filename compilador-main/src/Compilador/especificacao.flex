package Compilador;
import java_cup.runtime.Symbol;
import Compilador.Parser.sym;

%%

%class Lex
%cup
%public
%line
%column

%{
    private static final boolean DEBUG_TOKENS = false;

    private void imprimir(String token, String lexema){
        if (DEBUG_TOKENS) {
            System.out.println(lexema + " ===> " + token);
        }
    }


    private Symbol symbol(int type) {
            return new Symbol(type, yyline + 1, yycolumn + 1);
    }


    private Symbol symbol(int type, Object value) {
            return new Symbol(type, yyline + 1, yycolumn + 1, value);
    }
%}

maiuscula  = [A-Z]
minuscula  = [a-z]
digito     = [0-9]
letra      = ({maiuscula}|{minuscula})
camelCase  = {minuscula}+({maiuscula}{minuscula}*)*
identificador = {camelCase}
int        = {digito}+
float      = {digito}+\.{digito}+
branco     = [ \t\n\r]+

%%

"printf" { imprimir("IMPRIME", yytext()); return symbol(sym.IMPRIME); }
"if"     { imprimir("IF", yytext());      return symbol(sym.IF); }
"else"   { imprimir("ELSE", yytext());    return symbol(sym.ELSE); }
"for"    { imprimir("FOR", yytext());     return symbol(sym.FOR); }




"+"  { imprimir("MAIS", yytext());           return symbol(sym.MAIS); }
"-"  { imprimir("MENOS", yytext());          return symbol(sym.MENOS); }
"*"  { imprimir("MULTIPLICAÇÃO", yytext());  return symbol(sym.MULT); }
"/"  { imprimir("DIVISÃO", yytext());       return symbol(sym.DIV); }
"="  { imprimir("ATRIBUIÇÃO", yytext());     return symbol(sym.ATRIB); }
">=" { imprimir("MAIOR IGUAL", yytext());    return symbol(sym.MAIOR_IGUAL); }
"<=" { imprimir("MENOR IGUAL", yytext());    return symbol(sym.MENOR_IGUAL); }
"==" { imprimir("IGUAL", yytext());          return symbol(sym.IGUAL); }
"<"  { imprimir("MENOR", yytext());          return symbol(sym.MENOR); }
">"  { imprimir("MAIOR", yytext());          return symbol(sym.MAIOR); }
"("  { imprimir("PARÊNTESES ESQ", yytext()); return symbol(sym.EPARENT); }
")"  { imprimir("PARÊNTESES DIR", yytext()); return symbol(sym.DPARENT); }
"{"  { imprimir("CHAVES ESQ", yytext());     return symbol(sym.ECHAVES); }
"}"  { imprimir("CHAVES DIR", yytext());     return symbol(sym.DCHAVES); }
"["  { imprimir("COLCHETES ESQ", yytext());  return symbol(sym.ECOLCHETES); }
"]"  { imprimir("COLCHETES DIR", yytext());  return symbol(sym.DCOLCHETES); }
";"  { imprimir("PONTO DE CHAVE", yytext()); return symbol(sym.SEMI); }


"true"  { imprimir("TRUE", yytext());        return symbol(sym.TRUE, Boolean.TRUE); }
"false" { imprimir("FALSE", yytext());       return symbol(sym.FALSE, Boolean.FALSE); }

{branco} { /* ignora */ }
{identificador} { imprimir("IDENTIFICADOR", yytext());  return symbol(sym.IDENTIFICADOR, yytext());}
{float}         { imprimir("FLOAT", yytext());          return symbol(sym.FLOAT, Double.valueOf(yytext()));}
{int}           { imprimir("INT", yytext());            return symbol(sym.INT, Integer.valueOf(yytext()));}
. { imprimir("ERRO_LEXICO", yytext()); return symbol(sym.ERROR); }

<<EOF>> { return symbol(sym.EOF); }
