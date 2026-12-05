package com.github.tvbox.osc.util;

/** 把异常转成一行给用户看的原因（根因类型 + 信息），用于配置/插件加载失败提示。 */
public final class ErrorInfo {
    public static final int MAX_LENGTH = 200;

    private ErrorInfo() {
    }

    public static String describe(Throwable t) {
        if (t == null) return "未知错误";
        Throwable root = t;
        for (int i = 0; i < 10 && root.getCause() != null && root.getCause() != root; i++) {
            root = root.getCause();
        }
        String msg = root.getMessage();
        String text = root.getClass().getSimpleName() + (msg == null || msg.trim().isEmpty() ? "" : ": " + msg.trim());
        if (text.length() > MAX_LENGTH) text = text.substring(0, MAX_LENGTH - 1) + "…";
        return text;
    }
}
