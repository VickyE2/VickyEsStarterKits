package org.vicky.core.starterkits.platform;

public interface Logger {

    void error(String s, Object... entries);

    void error(String s);

    void info(String s, Object... entries);

    void info(String s);

    void debug(String s, Object... entries);

    void debug(String s);

    void warn(String s, Object... entries);

    void warn(String s);
}
