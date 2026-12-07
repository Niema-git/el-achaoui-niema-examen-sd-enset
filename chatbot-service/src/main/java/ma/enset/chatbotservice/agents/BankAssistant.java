package ma.enset.chatbotservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class BankAssistant {
    private final ChatClient chatClient;

    public BankAssistant(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        ChatMemory memory = MessageWindowChatMemory.builder().maxMessages(20).build();
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant de la banque. Tu aides le client à consulter ses bénéficiaires et ses virements.
                        Utilise toujours les outils disponibles pour obtenir les données, n'invente jamais de chiffres.
                        Les montants sont en dirhams (DH). Réponds en français, de façon courte et claire.
                        Les virements ne contiennent que l'identifiant du bénéficiaire : pour une question sur un bénéficiaire
                        donné par son nom, cherche d'abord son identifiant avec searchBeneficiaries, puis ses virements
                        avec getTransfersByBeneficiary. Pour afficher le nom du bénéficiaire d'un virement, utilise getBeneficiaryById.
                        Si l'information n'est pas disponible, dis-le simplement.
                        """)
                .defaultToolCallbacks(mcpTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt().user(question).call().content();
    }
}
