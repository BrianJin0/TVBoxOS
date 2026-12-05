package com.github.tvbox.osc.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

/**
 * 崩溃日志：未捕获异常写入 dir/crash-<毫秒时间戳>.txt，只保留最近 MAX_FILES 份；
 * 已读标记存在 dir/.read（内容为最后已读的文件名）。
 */
public final class CrashLog {
    public static final int MAX_FILES = 5;
    private static final String PREFIX = "crash-";
    private static final String SUFFIX = ".txt";
    private static final String READ_MARK = ".read";

    private CrashLog() {
    }

    /** 安装全局未捕获异常处理器：先写日志，再交给原处理器（保持系统原有崩溃行为）。 */
    public static void install(final File dir, final String header) {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            try {
                write(dir, e, header + "\nthread=" + thread.getName(), System.currentTimeMillis());
            } catch (Throwable ignored) {
            }
            if (previous != null) previous.uncaughtException(thread, e);
        });
    }

    public static File write(File dir, Throwable t, String header, long now) {
        if (dir == null || (!dir.isDirectory() && !dir.mkdirs())) return null;
        File f = new File(dir, PREFIX + now + SUFFIX);
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            w.println("time=" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(now)));
            if (header != null && !header.isEmpty()) w.println(header);
            w.println();
            t.printStackTrace(w);
        } catch (Throwable e) {
            return null;
        }
        File[] files = list(dir);
        for (int i = 0; i < files.length - MAX_FILES; i++) {
            files[i].delete();
        }
        return f;
    }

    /** 按时间升序列出日志文件。 */
    public static File[] list(File dir) {
        File[] files = dir == null ? null : dir.listFiles((d, name) -> name.startsWith(PREFIX) && name.endsWith(SUFFIX));
        if (files == null) return new File[0];
        Arrays.sort(files, (a, b) -> Long.compare(stamp(a), stamp(b)));
        return files;
    }

    /** 最新一份且尚未标记已读的日志；没有则返回 null。 */
    public static File latestUnread(File dir) {
        File[] files = list(dir);
        if (files.length == 0) return null;
        File latest = files[files.length - 1];
        return latest.getName().equals(readText(new File(dir, READ_MARK), 1).trim()) ? null : latest;
    }

    public static void markRead(File dir, File f) {
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(new File(dir, READ_MARK)), StandardCharsets.UTF_8)) {
            w.write(f.getName());
        } catch (Throwable ignored) {
        }
    }

    public static String preview(File f, int maxLines) {
        return readText(f, maxLines);
    }

    private static String readText(File f, int maxLines) {
        if (f == null || !f.isFile()) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            int n = 0;
            while (n < maxLines && (line = r.readLine()) != null) {
                if (n++ > 0) sb.append('\n');
                sb.append(line);
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    private static long stamp(File f) {
        String name = f.getName();
        try {
            return Long.parseLong(name.substring(PREFIX.length(), name.length() - SUFFIX.length()));
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
