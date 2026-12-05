package com.github.tvbox.osc.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ErrorInfoTest {

    @Test
    public void describesRootCauseWithTypeAndMessage() {
        Throwable t = new RuntimeException("wrapper", new ClassNotFoundException("com.github.catvod.spider.Demo"));
        assertEquals("ClassNotFoundException: com.github.catvod.spider.Demo", ErrorInfo.describe(t));
    }

    @Test
    public void describesTypeOnlyWhenMessageMissing() {
        assertEquals("NullPointerException", ErrorInfo.describe(new NullPointerException()));
    }

    @Test
    public void truncatesLongMessage() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 500; i++) sb.append('x');
        String text = ErrorInfo.describe(new IllegalStateException(sb.toString()));
        assertTrue(text.length() <= ErrorInfo.MAX_LENGTH);
        assertTrue(text.endsWith("…"));
    }

    @Test
    public void nullThrowableGivesUnknown() {
        assertEquals("未知错误", ErrorInfo.describe(null));
    }

    @Test
    public void survivesSelfReferencingCauseChain() {
        Exception a = new Exception("a");
        Exception b = new Exception("b", a);
        a.initCause(b);
        assertTrue(ErrorInfo.describe(b).startsWith("Exception: "));
    }
}
