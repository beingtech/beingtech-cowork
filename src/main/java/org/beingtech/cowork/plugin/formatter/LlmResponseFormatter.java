package org.beingtech.cowork.plugin.formatter;

import com.google.adk.models.LlmResponse;
import com.google.genai.types.Part;
import com.google.inject.Singleton;

import java.util.List;

public final class LlmResponseFormatter {

    private LlmResponseFormatter() {
    }

    public static String format(LlmResponse response) {

        StringBuilder builder = new StringBuilder();

        builder.append("LlmResponse")
                .append('\n');

        builder.append("----------------------------------------")
                .append('\n');

        builder.append("Model : ")
                .append(response.modelVersion().orElse("<unknown>"))
                .append('\n');

        builder.append("Finish Reason : ")
                .append(response.finishReason()
                        .map(Object::toString)
                        .orElse("<unknown>"))
                .append('\n');

        builder.append('\n');

        response.content().ifPresent(content -> {

            builder.append("Content")
                    .append('\n');

            builder.append("Role : ")
                    .append(content.role().orElse("unknown"))
                    .append('\n')
                    .append('\n');

            for (Part part : content.parts().orElse(List.of())) {

                indent(builder,
                        PartFormatter.format(part),
                        "");

                builder.append('\n');
            }
        });

        response.errorMessage().ifPresent(error -> {

            builder.append("Error")
                    .append('\n');

            builder.append("-----")
                    .append('\n');

            builder.append(error)
                    .append('\n')
                    .append('\n');
        });

        response.usageMetadata().ifPresent(usage -> {

            builder.append("Usage")
                    .append('\n');

            builder.append("Prompt Tokens     : ")
                    .append(usage.promptTokenCount().orElse(0))
                    .append('\n');

            builder.append("Response Tokens   : ")
                    .append(usage.candidatesTokenCount().orElse(0))
                    .append('\n');

            usage.thoughtsTokenCount().ifPresent(thoughts ->
                    builder.append("Thought Tokens    : ")
                            .append(thoughts)
                            .append('\n'));

            builder.append("Total Tokens      : ")
                    .append(usage.totalTokenCount().orElse(0))
                    .append('\n');
        });

        return builder.toString();
    }

    private static void indent(
            StringBuilder builder,
            String text,
            String prefix) {

        for (String line : text.split("\\R")) {
            builder.append(prefix)
                    .append(line)
                    .append('\n');
        }
    }
}