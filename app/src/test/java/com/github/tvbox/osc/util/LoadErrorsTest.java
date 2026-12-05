package com.github.tvbox.osc.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

public class LoadErrorsTest {

    @Before
    public void reset() {
        LoadErrors.clear();
    }

    @Test
    public void reasonIsReportedOncePerKey() {
        LoadErrors.record("site1", "下载失败 HTTP 404");
        assertEquals("下载失败 HTTP 404", LoadErrors.consumeOnce("site1"));
        assertNull(LoadErrors.consumeOnce("site1"));
    }

    @Test
    public void unknownReasonStillReportedOnce() {
        assertEquals(LoadErrors.UNKNOWN, LoadErrors.consumeOnce("site2"));
        assertNull(LoadErrors.consumeOnce("site2"));
    }

    @Test
    public void clearAllowsReportingAgain() {
        LoadErrors.record("site3", "r");
        LoadErrors.consumeOnce("site3");
        LoadErrors.clear();
        LoadErrors.record("site3", "r2");
        assertEquals("r2", LoadErrors.consumeOnce("site3"));
    }

    @Test
    public void changedReasonIsReportedAgain() {
        LoadErrors.record("site4", "下载 jar 失败：HTTP 404");
        LoadErrors.consumeOnce("site4");
        LoadErrors.record("site4", "创建爬虫 Demo 失败：ClassNotFoundException");
        assertEquals("创建爬虫 Demo 失败：ClassNotFoundException", LoadErrors.consumeOnce("site4"));
        assertNull(LoadErrors.consumeOnce("site4"));
    }

    @Test
    public void nullKeyIsIgnored() {
        LoadErrors.record(null, "r");
        assertNull(LoadErrors.consumeOnce(null));
    }
}
