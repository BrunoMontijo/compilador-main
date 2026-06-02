package Compilador.Parser;

import Compilador.AIConsultant;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SemanticAnalyzer {
    public enum Type {
        INT,
        FLOAT,
        BOOLEAN,
        ERROR
    }

    private final Map<String, Type> symbols = new LinkedHashMap<String, Type>();
    private final List<String> errors = new ArrayList<String>();

    public void analyze(AST.Program program) {
        symbols.clear();
        errors.clear();


        for (AST.Statement statement : program.getStatements()) {
            analyzeStatement(statement);
        }
        if (!errors.isEmpty()) {
            System.out.println("\n O Analisador Semântico encontrou erros!");
            for (String erro : errors) {
                System.out.println("- " + erro);
            }

            String primeiroErro = errors.get(0);
            AIConsultant.askLlama(primeiroErro);
        }
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<String> getErrors() {
        return errors;
    }

    public Map<String, Type> getSymbols() {
        return symbols;
    }

    private void analyzeStatement(AST.Statement statement) {
        if (statement instanceof AST.Assignment) {
            analyzeAssignment((AST.Assignment) statement);
        } else if (statement instanceof AST.Print) {
            inferExpression(((AST.Print) statement).getExpression());
        } else if (statement instanceof AST.If) {
            analyzeIf((AST.If) statement);
        } else if (statement instanceof AST.For) {
            analyzeFor((AST.For) statement);
        } else if (statement instanceof AST.Block) {
            analyzeBlock((AST.Block) statement);
        } else if (statement instanceof AST.ErrorStatement) {
            errors.add("Comando invalido na AST: " + ((AST.ErrorStatement) statement).getMessage());
        }
    }

    private void analyzeAssignment(AST.Assignment assignment) {
        Type expressionType = inferExpression(assignment.getExpression());
        String name = assignment.getIdentifier();
        if (expressionType == Type.ERROR) {
            if (!symbols.containsKey(name)) {
                symbols.put(name, Type.ERROR);
            }
            return;
        }

        Type currentType = symbols.get(name);
        if (currentType == null || currentType == Type.ERROR) {
            symbols.put(name, expressionType);
            return;
        }

        if (currentType != expressionType) {
            errors.add("Variavel '" + name + "' ja foi definida como " + currentType
                    + ", mas recebeu valor " + expressionType + ".");
        }
    }

    private void analyzeIf(AST.If statement) {
        requireBoolean(statement.getCondition(), "if");
        analyzeBlock(statement.getThenBlock());
        if (statement.getElseBlock() != null) {
            analyzeBlock(statement.getElseBlock());
        }
    }

    private void analyzeFor(AST.For statement) {
        analyzeAssignment(statement.getInitializer());
        requireBoolean(statement.getCondition(), "for");
        analyzeAssignment(statement.getUpdate());
        analyzeBlock(statement.getBody());
    }

    private void analyzeBlock(AST.Block block) {
        for (AST.Statement statement : block.getStatements()) {
            analyzeStatement(statement);
        }
    }

    private void requireBoolean(AST.Expression expression, String commandName) {
        Type conditionType = inferExpression(expression);
        if (conditionType != Type.BOOLEAN && conditionType != Type.ERROR) {
            errors.add("Condicao do '" + commandName + "' deve ser BOOLEAN, mas recebeu " + conditionType + ".");
        }
    }

    private Type inferExpression(AST.Expression expression) {
        if (expression instanceof AST.Literal) {
            return inferLiteral((AST.Literal) expression);
        }
        if (expression instanceof AST.Identifier) {
            return inferIdentifier((AST.Identifier) expression);
        }
        if (expression instanceof AST.Binary) {
            return inferBinary((AST.Binary) expression);
        }

        errors.add("Expressao desconhecida na AST.");
        return Type.ERROR;
    }

    private Type inferLiteral(AST.Literal literal) {
        Object value = literal.getValue();
        if (value instanceof Integer) {
            return Type.INT;
        }
        if (value instanceof Double) {
            return Type.FLOAT;
        }
        if (value instanceof Boolean) {
            return Type.BOOLEAN;
        }

        errors.add("Literal com tipo nao reconhecido: " + value + ".");
        return Type.ERROR;
    }

    private Type inferIdentifier(AST.Identifier identifier) {
        Type type = symbols.get(identifier.getName());
        if (type == null) {
            errors.add("Variavel '" + identifier.getName() + "' usada antes de receber valor.");
            return Type.ERROR;
        }
        if (type == Type.ERROR) {
            return Type.ERROR;
        }
        return type;
    }

    private Type inferBinary(AST.Binary binary) {
        Type leftType = inferExpression(binary.getLeft());
        Type rightType = inferExpression(binary.getRight());
        if (leftType == Type.ERROR || rightType == Type.ERROR) {
            return Type.ERROR;
        }

        String operator = binary.getOperator();
        if (isArithmetic(operator)) {
            return inferArithmetic(operator, leftType, rightType);
        }
        if (isComparison(operator)) {
            return inferComparison(operator, leftType, rightType);
        }

        errors.add("Operador desconhecido: '" + operator + "'.");
        return Type.ERROR;
    }

    private Type inferArithmetic(String operator, Type leftType, Type rightType) {
        if (!isNumeric(leftType) || !isNumeric(rightType)) {
            errors.add("Operador '" + operator + "' exige INT ou FLOAT, mas recebeu "
                    + leftType + " e " + rightType + ".");
            return Type.ERROR;
        }
        if (leftType == Type.FLOAT || rightType == Type.FLOAT) {
            return Type.FLOAT;
        }
        return Type.INT;
    }

    private Type inferComparison(String operator, Type leftType, Type rightType) {
        if ("==".equals(operator)) {
            if (leftType != rightType) {
                errors.add("Operador '==' exige tipos iguais, mas recebeu "
                        + leftType + " e " + rightType + ".");
                return Type.ERROR;
            }
            return Type.BOOLEAN;
        }

        if (!isNumeric(leftType) || !isNumeric(rightType)) {
            errors.add("Operador '" + operator + "' exige INT ou FLOAT, mas recebeu "
                    + leftType + " e " + rightType + ".");
            return Type.ERROR;
        }
        return Type.BOOLEAN;
    }

    private boolean isArithmetic(String operator) {
        return "+".equals(operator) || "-".equals(operator)
                || "*".equals(operator) || "/".equals(operator);
    }

    private boolean isComparison(String operator) {
        return ">".equals(operator) || "<".equals(operator)
                || ">=".equals(operator) || "<=".equals(operator)
                || "==".equals(operator);
    }

    private boolean isNumeric(Type type) {
        return type == Type.INT || type == Type.FLOAT;
    }
}
