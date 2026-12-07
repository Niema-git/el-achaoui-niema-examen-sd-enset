package ma.enset.transferservice.config;

import ma.enset.transferservice.query.tools.TransferTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {
    @Bean
    public ToolCallbackProvider transferToolCallbacks(TransferTools transferTools) {
        return MethodToolCallbackProvider.builder().toolObjects(transferTools).build();
    }
}
