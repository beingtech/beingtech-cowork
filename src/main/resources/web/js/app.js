
const API_BASE_URL = "/api";

let selectedAgent = null;
let isSending = false;

document.addEventListener("DOMContentLoaded", () => {
    loadAgents();

    document.getElementById("send-button")
            .addEventListener("click", sendMessage);

        document.getElementById("message-input")
            .addEventListener("keydown", event => {
                if (event.key === "Enter" && !event.shiftKey) {
                    event.preventDefault();
                    sendMessage();
                }
            });
});

async function loadAgents() {
    const agentList = document.getElementById("agent-list");
    const agentCount = document.getElementById("agent-count");

    try {
        const response = await fetch(`${API_BASE_URL}/agents`);

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const result = await response.json();
        const agents = result.agents;

        agentCount.textContent = agents.length;

        if (!agents || agents.length === 0) {
            agentList.textContent = "No agents registered.";
            return;
        }

        agentList.replaceChildren();

        agents.forEach(agent => {
            const button = document.createElement("button");

            button.type = "button";
            button.className = "agent-item";

            const name = document.createElement("span");
            name.className = "agent-name";
            name.textContent = agent.name;

            const category = document.createElement("span");
            category.className = "agent-category";
            category.textContent = agent.category ?? "";

            button.append(name, category);

            button.addEventListener("click", () => {
                selectAgent(agent, button);
            });

            agentList.appendChild(button);
        });

    } catch (error) {
        console.error("Unable to load agents:", error);

        agentCount.textContent = "Error";
        agentList.textContent = "Unable to load agents.";
    }
}

function selectAgent(agent, selectedButton) {
    selectedAgent = agent;
    clearChat();
    document.querySelectorAll(".agent-item")
        .forEach(button => button.classList.remove("active"));

    selectedButton.classList.add("active");

    document.getElementById("welcome-screen")
        .classList.add("hidden");

    document.getElementById("agent-details")
        .classList.remove("hidden");

    document.getElementById("selected-agent-name")
        .textContent = agent.name;

    document.getElementById("selected-agent-description")
        .textContent = agent.description;

    document.getElementById("selected-agent-category")
        .textContent = agent.category ?? "";
}

function appendMessage(type, text = "") {

    const messages = document.getElementById("chat-messages");

    // Remove initial welcome message
    const emptyChat = messages.querySelector(".empty-chat");

    if (emptyChat) {
        emptyChat.remove();
    }

    const message = document.createElement("div");
    message.className = `message ${type}`;
    message.textContent = text;

    messages.appendChild(message);

    messages.scrollTop = messages.scrollHeight;

    return message;
}

function createAgentMessage() {
    const messages = document.getElementById("chat-messages");

    const emptyChat = messages.querySelector(".empty-chat");
    if (emptyChat) {
        emptyChat.remove();
    }

    const message = document.createElement("div");
    message.className = "message agent";

    // Collapsible tool activity
    const toolActivity = document.createElement("details");
    toolActivity.className = "tool-activity hidden";

    const summary = document.createElement("summary");
    summary.textContent = "Tool activity";

    const toolList = document.createElement("ul");
    toolList.className = "tool-list";

    toolActivity.append(summary, toolList);

    // Actual assistant response
    const response = document.createElement("div");
    response.className = "agent-response";

    const activity = document.createElement("div");
    activity.className = "agent-activity";

    const dots = document.createElement("div");
    dots.className = "activity-dots";

    for (let i = 0; i < 3; i++) {
        dots.appendChild(document.createElement("span"));
    }

    const activityText = document.createElement("span");
    activityText.textContent = "Thinking...";

    activity.append(dots, activityText);

    message.append(toolActivity, response, activity);
    messages.appendChild(message);

    scrollToBottom();

    return {
        message,
        response,
        toolActivity,
        toolList,
        toolNames: new Set(),
        activity,
        activityText
    };
}

function appendToolCalls(agentMessage, toolCalls) {

    if (!Array.isArray(toolCalls) || toolCalls.length === 0) {
        return;
    }

    toolCalls.forEach(toolName => {

        if (!toolName || agentMessage.toolNames.has(toolName)) {
            return;
        }

        agentMessage.toolNames.add(toolName);

        const item = document.createElement("li");
        item.textContent = toolName;

        agentMessage.toolList.appendChild(item);
    });

    const count = agentMessage.toolNames.size;

    if (count > 0) {
        agentMessage.toolActivity.classList.remove("hidden");
        agentMessage.toolActivity.querySelector("summary").textContent =
            `Tool activity (${count})`;
    }

    scrollToBottom();
}


function scrollToBottom() {
    const messages = document.getElementById("chat-messages");
    messages.scrollTop = messages.scrollHeight;
}

async function streamAgentResponse(message, agentMessage) {

    const response = await fetch(
        `${API_BASE_URL}/agents/${encodeURIComponent(selectedAgent.id)}/chat`,
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Accept": "text/event-stream"
            },
            body: JSON.stringify({ message })
        }
    );

    if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${await response.text()}`);
    }

    if (!response.body) {
        throw new Error("Streaming response body is unavailable.");
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();

    let buffer = "";
    let receivedPartial = false;

    function processEvent(rawEvent) {

        let eventName = "message";
        const dataLines = [];

        rawEvent.split("\n").forEach(line => {

            if (line.startsWith("event:")) {
                eventName = line.substring(6).trim();
            }

            if (line.startsWith("data:")) {
                dataLines.push(line.substring(5).trimStart());
            }
        });

        const data = dataLines.join("\n");

        if (!data) return;

        if (eventName === "error") {
            let errorMessage = data;

            try {
                errorMessage = JSON.parse(data).message || data;
            } catch {
                // Keep original error text
            }

            throw new Error(errorMessage);
        }

        if (eventName !== "adk-event") return;

        const event = JSON.parse(data);

        // Tool invocation started
        if (event.toolCalls?.length) {
            agentMessage.activityText.textContent =
                `Running ${event.toolCalls.join(", ")}...`;
        }

        // Tool response or normal agent processing
        else if (event.text) {
            agentMessage.activityText.textContent = "Thinking...";
        }

        // Capture tool invocations
        appendToolCalls(agentMessage, event.toolCalls);

        // Capture assistant response text
        if (!event.text || !event.text.trim()) return;

        if (event.partial) {
            receivedPartial = true;
            agentMessage.response.textContent += event.text;
        }
        else if (!receivedPartial) {
            agentMessage.response.textContent += event.text;
        }

        scrollToBottom();
    }

    try {

        while (true) {

            const { value, done } = await reader.read();

            if (done) break;

            buffer += decoder.decode(value, { stream: true });

            const events = buffer.split(/\r?\n\r?\n/);

            buffer = events.pop();

            for (const event of events) {
                processEvent(event);
            }
        }

        buffer += decoder.decode();

        if (buffer.trim()) {
            processEvent(buffer);
        }

    } finally {
        reader.releaseLock();
    }
}

async function sendMessage() {

    if (!selectedAgent || isSending) {
        return;
    }

    const input = document.getElementById("message-input");
    const sendButton = document.getElementById("send-button");

    const message = input.value.trim();

    if (!message) {
        return;
    }

    isSending = true;
    input.disabled = true;
    sendButton.disabled = true;

    appendMessage("user", message);

    const agentMessage = createAgentMessage();

    input.value = "";

    try {

        await streamAgentResponse(message, agentMessage);

        if (!agentMessage.response.textContent.trim()) {
            agentMessage.response.textContent =
                "The agent returned no text response.";
        }
        agentMessage.activity.classList.add("hidden");

    } catch (error) {

        console.error("Chat error:", error);

        agentMessage.response.textContent =
            `Unable to complete request: ${error.message}`;
            agentMessage.activity.classList.add("hidden");

    } finally {

        isSending = false;
        input.disabled = false;
        sendButton.disabled = false;
        input.focus();

    }
}

function clearChat() {
    const messages = document.getElementById("chat-messages");

    messages.replaceChildren();

    const emptyChat = document.createElement("div");
    emptyChat.className = "empty-chat";
    emptyChat.textContent = "Start a conversation with your agent.";

    messages.appendChild(emptyChat);
}