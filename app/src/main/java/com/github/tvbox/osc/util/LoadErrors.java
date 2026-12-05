package com.github.tvbox.osc.util;

import java.util.concurrent.ConcurrentHashMap;

/** 记录站点插件加载失败原因；同一站点同一原因只提示一次，避免反复弹 Toast，原因变化时再次提示。 */
public final class LoadErrors {
    public static final String UNKNOWN = "插件加载失败（原因未知，可能是 jar/js 地址失效）";

    private static final ConcurrentHashMap<String, String> reasons = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> reported = new ConcurrentHashMap<>();

    private LoadErrors() {
    }

    public static void record(String key, String reason) {
        if (key == null || reason == null) return;
        reasons.put(key, reason);
    }

    /** 返回该站点的失败原因；同一原因已提示过则返回 null。 */
    public static String consumeOnce(String key) {
        if (key == null) return null;
        String reason = reasons.get(key);
        if (reason == null) reason = UNKNOWN;
        return reason.equals(reported.put(key, reason)) ? null : reason;
    }

    public static void clear() {
        reasons.clear();
        reported.clear();
    }
}
