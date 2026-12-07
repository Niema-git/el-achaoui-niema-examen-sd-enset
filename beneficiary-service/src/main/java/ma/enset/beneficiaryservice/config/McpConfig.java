package ma.enset.beneficiaryservice.config;

import ma.enset.beneficiaryservice.query.tools.BeneficiaryTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {
    @Bean
    public ToolCallbackProvider beneficiaryToolCallbacks(BeneficiaryTools beneficiaryTools) {
        return MethodToolCallbackProvider.builder().toolObjects(beneficiaryTools).build();
    }
}
