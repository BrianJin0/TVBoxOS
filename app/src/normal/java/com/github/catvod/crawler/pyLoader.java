package com.github.catvod.crawler;

import com.github.tvbox.osc.util.LoadErrors;

import android.util.Log;

import com.github.catvod.crawler.python.IPyLoader;

import java.util.Map;

public class pyLoader implements IPyLoader {

    @Override
    public void clear() {
        Log.i("PyLoader", "java flavor: clear() called, Python is not supported.");
    }

    @Override
    public void setConfig(String jsonStr) {
        Log.i("PyLoader", "java flavor: setConfig() called, Python is not supported.");
    }

    @Override
    public void setRecentPyKey(String key) {
        Log.i("PyLoader", "java flavor: setRecentPyKey() called, Python is not supported.");
    }

    @Override
    public Spider getSpider(String key, String cls, String ext) {
        Log.i("PyLoader", "java flavor: getSpider() called, Python is not supported.");
        LoadErrors.record(key, "这是 Python 站点，当前为 java 版，需安装 python 版才能使用");
        return new SpiderNull();
    }

    @Override
    public Object[] proxyInvoke(Map<String, String> params) {
        Log.i("PyLoader", "java flavor: proxyInvoke(params) called, Python is not supported.");
        return null;
    }

    @Override
    public Object[] proxyInvoke(Map<String, String> params, String key) {
        Log.i("PyLoader", "java flavor: proxyInvoke(params, key) called, Python is not supported.");
        return null;
    }
}
