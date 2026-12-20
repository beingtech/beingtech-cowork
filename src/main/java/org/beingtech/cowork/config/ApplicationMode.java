
package org.beingtech.cowork.config;

public enum ApplicationMode {
    CLI,
    BROWSER;

    public static ApplicationMode from(String value) {
        return ApplicationMode.valueOf(value.trim().toUpperCase());
    }
}
