package com.newapi.yzjs.billing;

import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.dto.PricingContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量计费表达式引擎。
 * 支持变量：input_tokens / output_tokens / cache_read_tokens / cache_write_tokens /
 *          image_count / audio_seconds / video_seconds / calls / context_length
 * 支持运算：+ - * / ( ) min() max() ceil() floor()，以及数字常量。
 * 不使用脚本引擎，仅做算术求值，禁止反射与网络访问。
 */
@Slf4j
@Component
public class BillingExpressionEngine {

    private static final Pattern NUMBER = Pattern.compile("\\d+(\\.\\d+)?");
    private static final Pattern IDENT = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");
    private static final Set<String> ALLOWED_FUNCS = Set.of("min", "max", "ceil", "floor");

    /** 判断表达式是否启用 */
    public boolean isEnabled(String expr) {
        return expr != null && !expr.isBlank() && !expr.trim().isEmpty();
    }

    /** 计算表达式，返回最终费用（已按 6 位小数取整） */
    public BigDecimal evaluate(String expr, PricingContext ctx) {
        if (!isEnabled(expr)) throw new BusinessException("计费表达式为空");
        Map<String, BigDecimal> vars = buildVariables(ctx);
        try {
            Parser parser = new Parser(expr, vars);
            BigDecimal result = parser.parseExpression();
            return result.setScale(6, RoundingMode.HALF_UP);
        } catch (RuntimeException e) {
            log.warn("计费表达式求值失败: {} - {}", expr, e.getMessage());
            throw new BusinessException("计费表达式求值失败: " + e.getMessage());
        }
    }

    private Map<String, BigDecimal> buildVariables(PricingContext ctx) {
        Map<String, BigDecimal> v = new HashMap<>();
        v.put("input_tokens", bd(ctx.getInputTokens()));
        v.put("output_tokens", bd(ctx.getOutputTokens()));
        v.put("cache_read_tokens", bd(ctx.getCacheReadTokens()));
        v.put("cache_write_tokens", bd(ctx.getCacheWriteTokens()));
        v.put("image_count", bd(ctx.getOutputImageCount() != null ? ctx.getOutputImageCount() : ctx.getInputImageCount()));
        v.put("audio_seconds", bd(ctx.getOutputSeconds()));
        v.put("video_seconds", bd(ctx.getVideoSeconds()));
        v.put("calls", BigDecimal.ONE);
        long contextLen = bd(ctx.getInputTokens()).longValue() + bd(ctx.getOutputTokens()).longValue();
        v.put("context_length", BigDecimal.valueOf(contextLen));
        return v;
    }

    private BigDecimal bd(Number n) { return n == null ? BigDecimal.ZERO : BigDecimal.valueOf(n.doubleValue()); }

    /** 递归下降解析器：支持 + - * /、括号、函数、变量、数字 */
    private static class Parser {
        private final String input;
        private final Map<String, BigDecimal> vars;
        private int pos = 0;

        Parser(String input, Map<String, BigDecimal> vars) {
            this.input = input;
            this.vars = vars;
        }

        BigDecimal parseExpression() {
            BigDecimal v = parseTerm();
            while (true) {
                skipWs();
                char c = peek();
                if (c == '+') { pos++; v = v.add(parseTerm()); }
                else if (c == '-') { pos++; v = v.subtract(parseTerm()); }
                else break;
            }
            return v;
        }

        private BigDecimal parseTerm() {
            BigDecimal v = parseFactor();
            while (true) {
                skipWs();
                char c = peek();
                if (c == '*') { pos++; v = v.multiply(parseFactor()); }
                else if (c == '/') {
                    pos++;
                    BigDecimal d = parseFactor();
                    if (d.compareTo(BigDecimal.ZERO) == 0) throw new BusinessException("除数为零");
                    v = v.divide(d, 10, RoundingMode.HALF_UP);
                }
                else break;
            }
            return v;
        }

        private BigDecimal parseFactor() {
            skipWs();
            char c = peek();
            if (c == '-') { pos++; return parseFactor().negate(); }
            if (c == '+') { pos++; return parseFactor(); }
            if (c == '(') {
                pos++;
                BigDecimal v = parseExpression();
                skipWs();
                if (peek() != ')') throw new BusinessException("缺少右括号");
                pos++;
                return v;
            }
            // 函数或变量或数字
            Matcher ident = IDENT.matcher(input);
            ident.region(pos, input.length());
            if (ident.lookingAt()) {
                String name = ident.group();
                pos += name.length();
                skipWs();
                if (peek() == '(') {
                    if (!ALLOWED_FUNCS.contains(name)) throw new BusinessException("不支持的函数: " + name);
                    pos++;
                    List<BigDecimal> args = new ArrayList<>();
                    if (peek() != ')') {
                        args.add(parseExpression());
                        while (peek() == ',') { pos++; args.add(parseExpression()); }
                    }
                    if (peek() != ')') throw new BusinessException("函数缺少右括号");
                    pos++;
                    return applyFunc(name, args);
                }
                if (!vars.containsKey(name)) throw new BusinessException("未知变量: " + name);
                return vars.get(name);
            }
            Matcher num = NUMBER.matcher(input);
            num.region(pos, input.length());
            if (num.lookingAt()) {
                String n = num.group();
                pos += n.length();
                return new BigDecimal(n);
            }
            throw new BusinessException("表达式语法错误，位置 " + pos);
        }

        private BigDecimal applyFunc(String name, List<BigDecimal> args) {
            if (args.isEmpty()) throw new BusinessException("函数缺少参数: " + name);
            switch (name) {
                case "min": return args.stream().min(BigDecimal::compareTo).get();
                case "max": return args.stream().max(BigDecimal::compareTo).get();
                case "ceil": return args.get(0).setScale(0, RoundingMode.CEILING);
                case "floor": return args.get(0).setScale(0, RoundingMode.FLOOR);
                default: throw new BusinessException("不支持的函数: " + name);
            }
        }

        private void skipWs() { while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) pos++; }
        private char peek() { return pos < input.length() ? input.charAt(pos) : '\0'; }
    }
}
