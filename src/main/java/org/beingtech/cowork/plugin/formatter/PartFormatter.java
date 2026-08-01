package org.beingtech.cowork.plugin.formatter;

import com.google.inject.Singleton;
import com.google.genai.types.FunctionCall;
import com.google.genai.types.FunctionResponse;
import com.google.genai.types.Part;

import java.util.Map;

@Singleton
public final class PartFormatter {

    private PartFormatter() {
    }

    public static String format(Part part) {

        StringBuilder builder = new StringBuilder();

        if (part.text().isPresent()) {
            formatText(builder, part.text().get());
        }
        else if (part.functionCall().isPresent()) {
            formatFunctionCall(builder, part.functionCall().get());
        }
        else if (part.functionResponse().isPresent()) {
            formatFunctionResponse(builder, part.functionResponse().get());
        }
        else {
            formatUnknown(builder, part);
        }

        return builder.toString();
    }

    private static void formatText(
            StringBuilder builder,
            String text) {

        heading(builder, "Text");

        builder.append(text)
                .append('\n');
    }

    private static void formatFunctionCall(
            StringBuilder builder,
            FunctionCall functionCall) {

        heading(builder, "Function Call");

        builder.append("Name : ")
                .append(functionCall.name())
                .append('\n');

        blankLine(builder);

        heading(builder, "Arguments");

        builder.append(
                JsonFormatter.format(
                        functionCall.args().orElse(Map.of())
                ));
    }

    private static void formatFunctionResponse(
            StringBuilder builder,
            FunctionResponse functionResponse) {

        heading(builder, "Function Response");

        builder.append("Name : ")
                .append(functionResponse.name())
                .append('\n');

        blankLine(builder);

        heading(builder, "Response");

        builder.append(
                JsonFormatter.format(
                        functionResponse.response().orElse(Map.of())
                ));
    }

    private static void formatUnknown(
            StringBuilder builder,
            Part part) {

        heading(builder, "Unknown Part");

        builder.append(JsonFormatter.format(part));
    }

    private static void heading(
            StringBuilder builder,
            String title) {

        builder.append(title)
                .append('\n');

        builder.append("-".repeat(title.length()))
                .append('\n');
    }

    private static void blankLine(StringBuilder builder) {
        builder.append('\n');
    }
}
