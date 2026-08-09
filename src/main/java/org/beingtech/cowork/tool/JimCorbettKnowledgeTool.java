package org.beingtech.cowork.tool;

import com.google.adk.tools.BaseTool;
import com.google.adk.tools.ToolContext;
import com.google.common.collect.ImmutableMap;
import com.google.genai.types.FunctionDeclaration;
import com.google.genai.types.Schema;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.reactivex.rxjava3.core.Single;
import org.beingtech.cowork.rag.document.SearchResultRetriever;
import org.beingtech.cowork.rag.document.chunk.ChunkSearchResult;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class JimCorbettKnowledgeTool extends BaseTool {
    private static final String NAME = "JimCorbettKnowledgeTool";
    private static final String DESCRIPTION = "Search the indexed Jim Corbett books and documents for information relevant to the user's question. Use this tool whenever the question relates to Jim Corbett, his writings, experiences, people, places, wildlife, or events covered in the available documents. Use the retrieved passages as context when formulating the answer.";

    private final SearchResultRetriever searchResultRetriever;

    @Inject
    public JimCorbettKnowledgeTool(SearchResultRetriever searchResultRetriever) {
        super(NAME, DESCRIPTION);
        this.searchResultRetriever = searchResultRetriever;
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
                                        .properties(
                                                ImmutableMap.of(
                                                        "query",
                                                        Schema.builder()
                                                                .type("STRING")
                                                                .description(
                                                                        "The question or information to search for in the Jim Corbett knowledge base.")
                                                                .build()))
                                        .required(java.util.List.of("query"))
                                        .build())
                        .build());
    }

    @Override
    public Single<Map<String, Object>> runAsync(Map<String, Object> args, ToolContext toolContext) {
        String query = (String) args.get("query");
        List<ChunkSearchResult> searchResults = searchResultRetriever.retrieve(query, 5);
        List<String> results = searchResults.stream()
                .map(result -> result.chunk().getText())
                .toList();

        return Single.just(
                Map.of("results", results)
        );
    }
}
