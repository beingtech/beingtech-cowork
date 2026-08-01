package org.beingtech.cowork;

import com.google.adk.sessions.BaseSessionService;
import com.google.adk.sessions.InMemorySessionService;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

public class CoworkModule extends AbstractModule {

    @Override
    protected void configure() {
        // Nothing to configure yet.
    }

    @Provides
    @Singleton
    BaseSessionService provideSessionService() {
        return new InMemorySessionService();
    }
}
