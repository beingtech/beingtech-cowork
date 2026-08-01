package org.beingtech.cowork.plugin.formatter;

import com.google.adk.models.LlmRequest;
import com.google.genai.types.Content;
import com.google.genai.types.Part;

import java.util.List;

public final class LlmRequestFormatter {

    private LlmRequestFormatter() {
    }

    public static String format(LlmRequest request) {

        StringBuilder builder = new StringBuilder();

        builder.append("LlmRequest")
                .append('\n');

        builder.append("----------------------------------------")
                .append('\n');

        builder.append("Model : ")
                .append(request.model().orElse("<default>"))
                .append('\n');

        builder.append('\n');

        List<String> instructions = request.getSystemInstructions();

        if (!instructions.isEmpty()) {

            builder.append("System Instructions")
                    .append('\n');

            for (String instruction : instructions) {
                builder.append("  - ")
                        .append(instruction)
                        .append('\n');
            }

            builder.append('\n');
        }

        builder.append("Contents")
                .append('\n');

        int index = 1;

        for (Content content : request.contents()) {

            builder.append("  [")
                    .append(index++)
                    .append("] Role = ")
                    .append(content.role().orElse("unknown"))
                    .append('\n');

            for (Part part : content.parts().orElse(List.of())) {

                indent(builder,
                        PartFormatter.format(part),
                        "      ");

                builder.append('\n');
            }
        }

        builder.append('\n');

        builder.append("Tools")
                .append('\n');

        if (request.tools().isEmpty()) {

            builder.append("  <none>")
                    .append('\n');
        }
        else {

            request.tools().values().forEach(tool ->
                    builder.append("  - ")
                            .append(tool.name())
                            .append('\n'));
        }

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