package com.teamehera.kiikick.app;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.regex.Pattern;

@Service
public class AppVersionService {

    static final String VERSION_FORMAT = "[0-9]+\\.[0-9]+\\.[0-9]+";
    private static final Pattern VERSION_PATTERN = Pattern.compile(VERSION_FORMAT);
    private static final Comparator<Version> VERSION_ORDER = Comparator
            .comparing(Version::major)
            .thenComparing(Version::minor)
            .thenComparing(Version::patch);

    private final String latestVersion;
    private final Version latest;

    public AppVersionService(@Value("${kiikick.app.ios.latest-version:}") String configuredVersion) {
        if (!configuredVersion.isEmpty() && !VERSION_PATTERN.matcher(configuredVersion).matches()) {
            throw new IllegalArgumentException("kiikick.app.ios.latest-version must use major.minor.patch format");
        }

        latestVersion = configuredVersion.isEmpty() ? null : configuredVersion;
        latest = latestVersion == null ? null : Version.parse(latestVersion);
    }

    AppVersionStatus check(String installedVersion) {
        // 출시 버전보다 앞선 TestFlight 빌드도 계속 사용할 수 있다.
        boolean updateRequired = latest != null
                && VERSION_ORDER.compare(Version.parse(installedVersion), latest) < 0;
        return new AppVersionStatus(latestVersion, updateRequired);
    }

    private record Version(BigInteger major, BigInteger minor, BigInteger patch) {

        static Version parse(String value) {
            String[] parts = value.split("\\.");
            return new Version(new BigInteger(parts[0]), new BigInteger(parts[1]), new BigInteger(parts[2]));
        }
    }
}
