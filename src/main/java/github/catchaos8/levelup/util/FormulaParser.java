package github.catchaos8.levelup.util;

import github.catchaos8.levelup.LevelUP;

public class FormulaParser
{
    private String expression;
    private int pos;
    
    private FormulaParser(final String expression) {
        this.expression = expression.replaceAll("\\s+", "");
        this.pos = 0;
    }
    
    public static double evaluate(final String formula, final double x) {
        try {
            final String prepared = formula.replaceAll("\\s+", "").replace((CharSequence)"x", "(" + x + ")");
            return new FormulaParser(prepared).parseExpression();
        }
        catch (final Exception e) {
            LevelUP.LOGGER.info("Falling Back to default equation");
            return 0.5 * Math.pow(2.0, x / 10.0) + 25.0;
        }
    }
    
    private double parseExpression() {
        double result = this.parseTerm();
        while (this.pos < this.expression.length()) {
            final char op = this.expression.charAt(this.pos);
            if (op == '+') {
                ++this.pos;
                result += this.parseTerm();
            }
            else {
                if (op != '-') {
                    break;
                }
                ++this.pos;
                result -= this.parseTerm();
            }
        }
        return result;
    }
    
    private double parseTerm() {
        double result = this.parsePower();
        while (this.pos < this.expression.length()) {
            final char op = this.expression.charAt(this.pos);
            if (op == '*') {
                ++this.pos;
                result *= this.parsePower();
            }
            else {
                if (op != '/') {
                    break;
                }
                ++this.pos;
                result /= this.parsePower();
            }
        }
        return result;
    }
    
    private double parsePower() {
        final double base = this.parseFactor();
        if (this.pos < this.expression.length() && this.expression.charAt(this.pos) == '^') {
            ++this.pos;
            final double exponent = this.parsePower();
            return Math.pow(base, exponent);
        }
        return base;
    }
    
    private double parseFactor() {
        final char c = this.expression.charAt(this.pos);
        if (c == '-') {
            ++this.pos;
            return -this.parseFactor();
        }
        if (c == '(') {
            ++this.pos;
            final double result = this.parseExpression();
            ++this.pos;
            return result;
        }
        final int start = this.pos;
        while (this.pos < this.expression.length() && (Character.isDigit(this.expression.charAt(this.pos)) || this.expression.charAt(this.pos) == '.')) {
            ++this.pos;
        }
        return Double.parseDouble(this.expression.substring(start, this.pos));
    }
}
