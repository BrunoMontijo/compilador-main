package Compilador.Parser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AST {
    private AST() {
    }

    public abstract static class Node {
        public abstract String toTree(String indent);
    }

    public abstract static class Statement extends Node {
    }

    public abstract static class Expression extends Node {
    }

    public static final class Program extends Node {
        private final List<Statement> statements;

        public Program(List<Statement> statements) {
            this.statements = copy(statements);
        }

        public List<Statement> getStatements() {
            return statements;
        }

        @Override
        public String toTree(String indent) {
            StringBuilder sb = new StringBuilder();
            sb.append(indent).append("Program\n");
            for (Statement statement : statements) {
                sb.append(statement.toTree(indent + "  "));
            }
            return sb.toString();
        }
    }

    public static final class Block extends Statement {
        private final List<Statement> statements;

        public Block(List<Statement> statements) {
            this.statements = copy(statements);
        }

        public List<Statement> getStatements() {
            return statements;
        }

        @Override
        public String toTree(String indent) {
            StringBuilder sb = new StringBuilder();
            sb.append(indent).append("Block\n");
            for (Statement statement : statements) {
                sb.append(statement.toTree(indent + "  "));
            }
            return sb.toString();
        }
    }

    public static final class Assignment extends Statement {
        private final String identifier;
        private final Expression expression;

        public Assignment(String identifier, Expression expression) {
            this.identifier = identifier;
            this.expression = expression;
        }

        public String getIdentifier() {
            return identifier;
        }

        public Expression getExpression() {
            return expression;
        }

        @Override
        public String toTree(String indent) {
            return indent + "Assignment " + identifier + "\n"
                    + expression.toTree(indent + "  ");
        }
    }

    public static final class Print extends Statement {
        private final Expression expression;

        public Print(Expression expression) {
            this.expression = expression;
        }

        public Expression getExpression() {
            return expression;
        }

        @Override
        public String toTree(String indent) {
            return indent + "Print\n" + expression.toTree(indent + "  ");
        }
    }

    public static final class If extends Statement {
        private final Expression condition;
        private final Block thenBlock;
        private final Block elseBlock;

        public If(Expression condition, Block thenBlock, Block elseBlock) {
            this.condition = condition;
            this.thenBlock = thenBlock;
            this.elseBlock = elseBlock;
        }

        public Expression getCondition() {
            return condition;
        }

        public Block getThenBlock() {
            return thenBlock;
        }

        public Block getElseBlock() {
            return elseBlock;
        }

        @Override
        public String toTree(String indent) {
            StringBuilder sb = new StringBuilder();
            sb.append(indent).append("If\n");
            sb.append(indent).append("  Condition\n");
            sb.append(condition.toTree(indent + "    "));
            sb.append(indent).append("  Then\n");
            sb.append(thenBlock.toTree(indent + "    "));
            if (elseBlock != null) {
                sb.append(indent).append("  Else\n");
                sb.append(elseBlock.toTree(indent + "    "));
            }
            return sb.toString();
        }
    }

    public static final class For extends Statement {
        private final Assignment initializer;
        private final Expression condition;
        private final Assignment update;
        private final Block body;

        public For(Assignment initializer, Expression condition, Assignment update, Block body) {
            this.initializer = initializer;
            this.condition = condition;
            this.update = update;
            this.body = body;
        }

        public Assignment getInitializer() {
            return initializer;
        }

        public Expression getCondition() {
            return condition;
        }

        public Assignment getUpdate() {
            return update;
        }

        public Block getBody() {
            return body;
        }

        @Override
        public String toTree(String indent) {
            return indent + "For\n"
                    + indent + "  Init\n" + initializer.toTree(indent + "    ")
                    + indent + "  Condition\n" + condition.toTree(indent + "    ")
                    + indent + "  Update\n" + update.toTree(indent + "    ")
                    + indent + "  Body\n" + body.toTree(indent + "    ");
        }
    }

    public static final class ErrorStatement extends Statement {
        private final String message;

        public ErrorStatement(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toTree(String indent) {
            return indent + "ErrorStatement " + message + "\n";
        }
    }

    public static final class Binary extends Expression {
        private final String operator;
        private final Expression left;
        private final Expression right;

        public Binary(String operator, Expression left, Expression right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
        }

        public String getOperator() {
            return operator;
        }

        public Expression getLeft() {
            return left;
        }

        public Expression getRight() {
            return right;
        }

        @Override
        public String toTree(String indent) {
            return indent + "Binary " + operator + "\n"
                    + left.toTree(indent + "  ")
                    + right.toTree(indent + "  ");
        }
    }

    public static final class Identifier extends Expression {
        private final String name;

        public Identifier(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toTree(String indent) {
            return indent + "Identifier " + name + "\n";
        }
    }

    public static final class Literal extends Expression {
        private final Object value;

        public Literal(Object value) {
            this.value = value;
        }

        public Object getValue() {
            return value;
        }

        @Override
        public String toTree(String indent) {
            return indent + "Literal " + value + "\n";
        }
    }

    private static List<Statement> copy(List<Statement> statements) {
        return Collections.unmodifiableList(new ArrayList<Statement>(statements));
    }
}
