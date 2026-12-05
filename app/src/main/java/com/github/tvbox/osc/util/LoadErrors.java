package com.github.tvbox.osc.util;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 记录站点插件加载失败原因；同一站点每次配置加载只提示一次，避免反复弹 Toast。 */
public final class LoadErrors {
    public static final String UNKNOWN = "插件加载失败（原因未知，可能是 jar/js 地址失效）";

    private static final ConcurrentHashMap<String, String> reasons = new ConcurrentHashMap<>();
    private static final Set<String> reported = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>()); // newKeySet 需 API 24，minSdk 为 19

    private LoadErrors() {
    }

    public static void record(String key, String reason) {
        if (key == null || reason == null) return;
        reasons.put(key, reason);
    }

    /** 返回该站点的失败原因；已提示过则返回 null。 */
    public static String consumeOnce(String key) {
        if (key == null || !reported.add(key)) return null;
        String reason = reasons.get(key);
        return reason == null ? UNKNOWN : reason;
    }

    public static void clear() {
        reasons.clear();
        reported.clear();
    }
}
