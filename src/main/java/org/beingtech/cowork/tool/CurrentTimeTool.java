package org.beingtech.cowork.tool;

import com.google.adk.tools.BaseTool;
import com.google.adk.tools.ToolContext;
import com.google.common.collect.ImmutableMap;
import com.google.genai.types.FunctionDeclaration;
import com.google.genai.types.Schema;
import com.google.inject.Singleton;
import io.reactivex.rxjava3.core.Single;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

@Singleton
public class CurrentTimeTool extends BaseTool {

    private static final String NAME = "CurrentTimeTool";
    private static final String DESCRIPTION = "Returns the current date and time.";

    public CurrentTimeTool() {
        super(NAME, DESCRIPTION);
    }

    @Override
    public Optional<FunctionDeclaration> declaration() {

        return Optional.of(
                FunctionDeclaration.builder()
                        .name(name())
                        .description(description())
                        .parameters(
                                Schema.builder()
                                        .type("OBJECT")
                                        .properties(ImmutableMap.of())
                                        .build())
                        .build());
    }

    @Override
    public Single<Map<String, Object>> runAsync(
            Map<String, Object> args,
            ToolContext toolContext) {

        String now = ZonedDateTime.now()
                .format(DateTimeFormatter.ISO_ZONED_DATE_TIME);

        return Single.just(
                Map.of(
                        "currentTime", now
                ));
    }
}