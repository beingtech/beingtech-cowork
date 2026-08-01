package org.beingtech.cowork.plugin;

import com.google.adk.agents.CallbackContext;
import com.google.adk.agents.InvocationContext;
import com.google.adk.events.Event;
import com.google.adk.models.LlmRequest;
import com.google.adk.models.LlmResponse;
import com.google.adk.plugins.BasePlugin;
import com.google.adk.tools.BaseTool;
import com.google.adk.tools.ToolContext;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import org.beingtech.cowork.plugin.formatter.JsonFormatter;
import org.beingtech.cowork.plugin.formatter.LlmRequestFormatter;
import org.beingtech.cowork.plugin.formatter.LlmResponseFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@Singleton
public class AdkTracingPlugin extends BasePlugin {
    /**
     * Constructs a new plugin with the given name.
     *
     * @param name The name of the plugin.
     */
    private static final String name = "beingtech-tracing-plugin";
    @Inject
    public AdkTracingPlugin() {
        super(name);
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(AdkTracingPlugin.class);

    @Override
    public Maybe<LlmResponse> beforeModelCallback(
            CallbackContext callbackContext,
            LlmRequest.Builder llmRequest) {

        LOGGER.info("========== BEFORE MODEL ==========");
        LOGGER.info("{}", LlmRequestFormatter.format(llmRequest.build()));
        return Maybe.empty();
    }

    @Override
    public Maybe<LlmResponse> afterModelCallback(
            CallbackContext callbackContext,
            LlmResponse llmResponse) {

        LOGGER.info("========== AFTER MODEL ==========");
        LOGGER.info("{}", LlmResponseFormatter.format(llmResponse));

        return Maybe.empty();
    }

    @Override
    public Maybe<Map<String, Object>> beforeToolCallback(
            BaseTool tool,
            Map<String, Object> toolArgs,
            ToolContext toolContext) {

        LOGGER.info("========== BEFORE TOOL ==========");
        LOGGER.info("Tool : {}", tool.name());
        LOGGER.info("Args : {}", toolArgs);

        return Maybe.empty();
    }

    @Override
    public Maybe<Map<String, Object>> afterToolCallback(
            BaseTool tool,
            Map<String, Object> toolArgs,
            ToolContext toolContext,
            Map<String, Object> result) {

        LOGGER.info("========== AFTER TOOL ==========");
        LOGGER.info("Tool   : {}", tool.name());
        LOGGER.info("Args   : {}", toolArgs);
        LOGGER.info("Result : {}", result);

        return Maybe.empty();
    }

    @Override
    public Maybe<LlmResponse> onModelErrorCallback(
            CallbackContext callbackContext,
            LlmRequest.Builder llmRequest,
            Throwable error) {

        LOGGER.error("MODEL ERROR", error);
        return Maybe.empty();
    }

    @Override
    public Maybe<Map<String, Object>> onToolErrorCallback(
            BaseTool tool,
            Map<String, Object> toolArgs,
            ToolContext toolContext,
            Throwable error) {

        LOGGER.error("TOOL ERROR : {}", tool.name(), error);
        return Maybe.empty();
    }

    @Override
    public Maybe<Event> onEventCallback(
            InvocationContext invocationContext,
            Event event) {

        LOGGER.debug("EVENT : {}", JsonFormatter.format(event));
        return Maybe.empty();
    }

    @Override
    public Completable afterRunCallback(
            InvocationContext invocationContext) {

        LOGGER.info("Run completed");
        return Completable.complete();
    }
}
