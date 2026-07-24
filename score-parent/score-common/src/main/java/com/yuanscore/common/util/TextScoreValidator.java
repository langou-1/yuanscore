package com.yuanscore.common.util;

public class TextScoreValidator {

    private static final String VALID_CHARS_REGEX = "[A-Z \\[\\]\\(\\)\\{\\}<>/]+";

    public static ParseResult validate(String content) {
        if (content == null || content.isBlank()) {
            return ParseResult.error(1, "文件内容为空");
        }

        String[] lines = content.split("\\R");
        if (lines.length == 0) {
            return ParseResult.error(1, "文件内容为空");
        }

        String firstLine = lines[0].trim();
        try {
            int speed = Integer.parseInt(firstLine);
            if (speed <= 0) {
                return ParseResult.error(1, "速度必须为正整数，当前值: " + firstLine);
            }
        } catch (NumberFormatException e) {
            return ParseResult.error(1, "第一行必须是正整数（速度），当前值: " + firstLine);
        }

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            if (line.isEmpty()) {
                continue;
            }

            for (int j = 0; j < line.length(); j++) {
                char c = line.charAt(j);
                if (c >= 'a' && c <= 'z') {
                    return ParseResult.error(i + 1, "第" + (i + 1) + "行第" + (j + 1) + "列: 包含小写字母 '" + c + "'，按键字母必须大写");
                }
            }

            if (!line.matches(VALID_CHARS_REGEX)) {
                StringBuilder invalidChars = new StringBuilder();
                for (int j = 0; j < line.length(); j++) {
                    char c = line.charAt(j);
                    if (!Character.isUpperCase(c) && c != ' ' && c != '(' && c != ')' && c != '[' && c != ']'
                            && c != '{' && c != '}' && c != '<' && c != '>' && c != '/') {
                        invalidChars.append(c);
                    }
                }
                return ParseResult.error(i + 1, "第" + (i + 1) + "行包含非法字符: " + invalidChars);
            }
        }

        if (!checkBrackets(content)) {
            return ParseResult.error(0, "括号不匹配，请检查 () [] {} <> 的配对");
        }

        return ParseResult.ok();
    }

    private static boolean checkBrackets(String content) {
        return checkPair(content, '(', ')') && checkPair(content, '[', ']')
                && checkPair(content, '{', '}') && checkPair(content, '<', '>');
    }

    private static boolean checkPair(String content, char open, char close) {
        int count = 0;
        for (char c : content.toCharArray()) {
            if (c == open) count++;
            if (c == close) count--;
            if (count < 0) return false;
        }
        return count == 0;
    }

    public record ParseResult(boolean valid, int errorLine, String errorMessage) {
        public static ParseResult ok() {
            return new ParseResult(true, 0, null);
        }

        public static ParseResult error(int line, String message) {
            return new ParseResult(false, line, message);
        }
    }
}
