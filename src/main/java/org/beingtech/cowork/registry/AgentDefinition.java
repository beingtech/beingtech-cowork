
package org.beingtech.cowork.registry;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.adk.agents.BaseAgent;

public record AgentDefinition(
        String id,
        String name,
        String description,
        String category,
        @JsonIgnore
        BaseAgent agent
) {
}
