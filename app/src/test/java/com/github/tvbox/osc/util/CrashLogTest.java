package com.github.tvbox.osc.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;

public class CrashLogTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void writesHeaderAndStackTrace() throws Exception {
        File dir = tmp.newFolder("crash");
        File f = CrashLog.write(dir, new IllegalStateException("boom"), "version=1.0", 1000L);
        assertNotNull(f);
        String text = CrashLog.preview(f, 100);
        assertTrue(text.contains("version=1.0"));
        assertTrue(text.contains("IllegalStateException: boom"));
        assertTrue(text.contains("CrashLogTest"));
    }

    @Test
    public void keepsOnlyNewestFiles() throws Exception {
        File dir = tmp.newFolder("crash");
        for (int i = 0; i < CrashLog.MAX_FILES + 3; i++) {
            CrashLog.write(dir, new RuntimeException("e" + i), "", 1000L + i);
        }
        assertEquals(CrashLog.MAX_FILES, CrashLog.list(dir).length);
        assertTrue(CrashLog.preview(CrashLog.latestUnread(dir), 5).contains("e" + (CrashLog.MAX_FILES + 2)));
    }

    @Test
    public void latestUnreadIsClearedAfterMarkRead() throws Exception {
        File dir = tmp.newFolder("crash");
        assertNull(CrashLog.latestUnread(dir));
        File f = CrashLog.write(dir, new RuntimeException("x"), "", 2000L);
        assertEquals(f, CrashLog.latestUnread(dir));
        CrashLog.markRead(dir, f);
        assertNull(CrashLog.latestUnread(dir));
        File g = CrashLog.write(dir, new RuntimeException("y"), "", 3000L);
        assertEquals(g, CrashLog.latestUnread(dir));
    }

    @Test
    public void previewLimitsLines() throws Exception {
        File dir = tmp.newFolder("crash");
        File f = CrashLog.write(dir, new RuntimeException("x"), "h", 1L);
        // 第 3 行为空行，split 需保留末尾空串
        assertEquals(3, CrashLog.preview(f, 3).split("\n", -1).length);
    }

    @Test
    public void missingDirectoryIsHandled() {
        File dir = new File(tmp.getRoot(), "not-exist");
        assertNull(CrashLog.latestUnread(dir));
        assertEquals(0, CrashLog.list(dir).length);
    }
}
