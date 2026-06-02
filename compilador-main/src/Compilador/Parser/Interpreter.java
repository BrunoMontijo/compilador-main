package Compilador.Parser;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Interpreter {
    private static final int MAX_LOOP_ITERATIONS = 10000;

    private final Map<String, Object> values = new LinkedHashMap<String, Object>();

    public void execute(AST.Program program) {
        values.clear();
        for (AST.Statement statement : program.getStatements()) {
            executeStatement(statement);
        }
    }

    public Map<String, Object> getValues() {
        return values;
    }

    private void executeStatement(AST.Statement statement) {
        if (statement instanceof AST.Assignment) {
            executeAssignment((AST.Assignment) statement);
        } else if (statement instanceof AST.Print) {
            System.out.println(evaluate(((AST.Print) statement).getExpression()));
        } else if (statement instanceof AST.If) {
            executeIf((AST.If) statement);
        } else if (statement instanceof AST.For) {
            executeFor((AST.For) statement);
        } else if (statement instanceof AST.Block) {
            executeBlock((AST.Block) statement);
        }
    }

    private void executeAssignment(AST.Assignment assignment) {
        values.put(assignment.getIdentifier(), evaluate(assignment.getExpression()));
    }

    private void executeIf(AST.If statement) {
        if (asBoolean(evaluate(statement.getCondition()))) {
            executeBlock(statement.getThenBlock());
        } else if (statement.getElseBlock() != null) {
            executeBlock(statement.getElseBlock());
        }
    }

    private void executeFor(AST.For statement) {
        executeAssignment(statement.getInitializer());

        int iterations = 0;
        while (asBoolean(evaluate(statement.getCondition()))) {
            if (iterations++ >= MAX_LOOP_ITERATIONS) {
                throw new IllegalStateException("Loop interrompido apos " + MAX_LOOP_ITERATIONS + " iteracoes.");
            }
            executeBlock(statement.getBody());
            executeAssignment(statement.getUpdate());
        }
    }

    private void executeBlock(AST.Block block) {
        for (AST.Statement statement : block.getStatements()) {
            executeStatement(statement);
        }
    }

    private Object evaluate(AST.Expression expression) {
        if (expression instanceof AST.Literal) {
            return ((AST.Literal) expression).getValue();
        }
        if (expression instanceof AST.Identifier) {
            String name = ((AST.Identifier) expression).getName();
            if (!values.containsKey(name)) {
                throw new IllegalStateException("Variavel '" + name + "' sem valor em tempo de execucao.");
            }
            return values.get(name);
        }
        if (expression instanceof AST.Binary) {
            return evaluateBinary((AST.Binary) expression);
        }
        throw new IllegalStateException("Expressao desconhecida em tempo de execucao.");
    }

    private Object evaluateBinary(AST.Binary binary) {
        Object left = evaluate(binary.getLeft());
        Object right = evaluate(binary.getRight());
        String operator = binary.getOperator();

        if ("+".equals(operator)) {
            return arithmetic(left, right, operator);
        }
        if ("-".equals(operator)) {
            return arithmetic(left, right, operator);
        }
        if ("*".equals(operator)) {
            return arithmetic(left, right, operator);
        }
        if ("/".equals(operator)) {
            return arithmetic(left, right, operator);
        }
        if (">".equals(operator)) {
            return asDouble(left) > asDouble(right);
        }
        if ("<".equals(operator)) {
            return asDouble(left) < asDouble(right);
        }
        if (">=".equals(operator)) {
            return asDouble(left) >= asDouble(right);
        }
        if ("<=".equals(operator)) {
            return asDouble(left) <= asDouble(right);
        }
        if ("==".equals(operator)) {
            return left.equals(right);
        }

        throw new IllegalStateException("Operador desconhecido em tempo de execucao: " + operator);
    }

    private Object arithmetic(Object left, Object right, String operator) {
        boolean useDouble = left instanceof Double || right instanceof Double;

        if (useDouble) {
            double leftValue = asDouble(left);
            double rightValue = asDouble(right);
            if ("+".equals(operator)) {
                return leftValue + rightValue;
            }
            if ("-".equals(operator)) {
                return leftValue - rightValue;
            }
            if ("*".equals(operator)) {
                return leftValue * rightValue;
            }
            return leftValue / rightValue;
        }

        int leftValue = ((Integer) left).intValue();
        int rightValue = ((Integer) right).intValue();
        if ("+".equals(operator)) {
            return leftValue + rightValue;
        }
        if ("-".equals(operator)) {
            return leftValue - rightValue;
        }
        if ("*".equals(operator)) {
            return leftValue * rightValue;
        }
        return leftValue / rightValue;
    }

    private double asDouble(Object value) {
        if (value instanceof Integer) {
            return ((Integer) value).doubleValue();
        }
        return ((Double) value).doubleValue();
    }

    private boolean asBoolean(Object value) {
        return ((Boolean) value).booleanValue();
    }
}
