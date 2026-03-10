package com.neeols.verdancy.util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ConfigPathResolver {

    private ConfigPathResolver() {}

    public static List<Path> candidateDirectories(String... relativeParts) {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        Set<Path> dirs = new LinkedHashSet<>();

        dirs.add(cwd.resolve(Path.of("", relativeParts)).normalize());

        Path cwdFileName = cwd.getFileName();
        boolean cwdIsRun = cwdFileName != null && "run".equalsIgnoreCase(cwdFileName.toString());
        if (!cwdIsRun) {
            dirs.add(cwd.resolve("run").resolve(Path.of("", relativeParts)).normalize());
        }

        return new ArrayList<>(dirs);
    }

    public static Path preferredDirectory(String... relativeParts) {
        return candidateDirectories(relativeParts).get(0);
    }
}
