package org.beingtech.cowork.chat;

import com.google.adk.events.Event;
import com.google.adk.runner.Runner;
import com.google.adk.sessions.BaseSessionService;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.reactivex.rxjava3.core.Flowable;
import org.beingtech.cowork.agent.HelloWorldAgent;
import org.beingtech.cowork.agent.adversarial.SnowflakeAdversarialQueryGeneratorAgent;
import org.beingtech.cowork.agent.github.GitHubAssistant;
import org.beingtech.cowork.agent.rag.JimCorbettAgent;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.plugin.AdkTracingPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

@Singleton
public class ChatSession {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ChatSession.class);

    private final Runner runner;
    private final BaseSessionService sessionService;
    private final AppConfig appConfig;
    private final GitHubAssistant gitHubAssistant;
    private final JimCorbettAgent jimCorbettAgent;
    private final SnowflakeAdversarialQueryGeneratorAgent snowflakeAdversarialQueryGeneratorAgent;

    @Inject
    public ChatSession(
            HelloWorldAgent helloWorldAgent,
            GitHubAssistant gitHubAssistant,
            SnowflakeAdversarialQueryGeneratorAgent snowflakeAdversarialQueryGeneratorAgent,
            JimCorbettAgent jimCorbettAgent,
            BaseSessionService sessionService,
            AppConfig appConfig,
            AdkTracingPlugin  adkTracingPlugin) {
        this.gitHubAssistant = gitHubAssistant;
        this.snowflakeAdversarialQueryGeneratorAgent = snowflakeAdversarialQueryGeneratorAgent;
        this.jimCorbettAgent = jimCorbettAgent;
        this.sessionService = sessionService;
        this.appConfig = appConfig;
        this.runner = Runner.builder()
                //.agent(helloWorldAgent.getAgent())
                //.agent(gitHubAssistant.getAgent())
                //.agent(jimCorbettAgent.getAgent())
                .agent(snowflakeAdversarialQueryGeneratorAgent.getAgent())
                .appName(appConfig.getApplicationName())
                .sessionService(sessionService)
                .plugins(adkTracingPlugin)
                .build();
    }

    public void start() {
        Session session = createSession();
        Scanner scanner = new Scanner(System.in);

        System.out.println("----------------------------------------");
        System.out.println(" BeingTech Cowork");
        System.out.println(" Type 'exit' to quit.");
        System.out.println("----------------------------------------");

        while (true) {

            System.out.print("\nYou : ");

            String prompt = scanner.nextLine();

            if ("exit".equalsIgnoreCase(prompt)) {
                scanner.close();
                break;
            }
            Content userMessage = Content.fromParts(Part.fromText(prompt));
            Flowable<Event> events = runner.runAsync(session.sessionKey(), userMessage);
            events.blockingForEach(this::printEvent);
        }
        LOGGER.info("closing ChatSession");
        runner.close().blockingAwait();
        //gitHubAssistant.close();
        LOGGER.info("ChatSession Closed");
    }

    private Session createSession() {
        return sessionService.createSession(
                        appConfig.getApplicationName(),
                        "vipin",
                        null,
                        "session-1")
                .blockingGet();
    }

    private void printEvent(Event event) {
        System.out.println();
        System.out.println("Agent : " + event.author());
        event.content().ifPresent(content ->
                content.parts().ifPresent(parts ->
                        parts.forEach(part ->
                                part.text().ifPresent(text ->
                                        System.out.println(text)
                                )
                        )
                )
        );
    }
}