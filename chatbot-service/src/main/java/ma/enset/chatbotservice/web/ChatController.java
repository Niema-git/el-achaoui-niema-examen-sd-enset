package ma.enset.chatbotservice.web;

import ma.enset.chatbotservice.agents.BankAssistant;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {
    private final BankAssistant bankAssistant;

    public ChatController(BankAssistant bankAssistant) {
        this.bankAssistant = bankAssistant;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam String query) {
        return bankAssistant.ask(query);
    }
}
