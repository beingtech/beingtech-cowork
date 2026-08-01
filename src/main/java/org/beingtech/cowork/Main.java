package org.beingtech.cowork;

import com.google.inject.Guice;
import com.google.inject.Injector;

public class Main {
    public static void main(String[] args) {
        Injector injector = Guice.createInjector(new CoworkModule());
        injector.getInstance(CoworkApplication.class)
                .start();
    }
}