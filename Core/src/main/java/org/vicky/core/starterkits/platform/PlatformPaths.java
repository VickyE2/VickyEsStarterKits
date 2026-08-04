package org.vicky.core.starterkits.platform;

import java.nio.file.Path;

public interface PlatformPaths {

    Path configDirectory();

    Path dataDirectory();

    Path cacheDirectory();

}