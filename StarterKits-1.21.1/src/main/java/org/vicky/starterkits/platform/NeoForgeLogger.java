package org.vicky.starterkits.platform;

import org.vicky.core.starterkits.platform.Logger;

public class NeoForgeLogger implements Logger {
    private final org.apache.logging.log4j.Logger LOGGER;

    public NeoForgeLogger(org.apache.logging.log4j.Logger logger) {
        LOGGER = logger;
    }

    @Override
    public void error(String s, Object... entries) {
        LOGGER.error(s, entries);
    }

    @Override
    public void error(String s) {
        LOGGER.error(s);
    }

    @Override
    public void info(String s, Object... entries) {
        LOGGER.info(s, entries);
    }

    @Override
    public void info(String s) {
        LOGGER.info(s);
    }

    @Override
    public void debug(String s, Object... entries) {
        LOGGER.debug(s, entries);
    }

    @Override
    public void debug(String s) {
        LOGGER.error(s);
    }

    @Override
    public void warn(String s, Object... entries) {
        LOGGER.debug(s, entries);
    }

    @Override
    public void warn(String s) {
        LOGGER.warn(s);
    }

}
