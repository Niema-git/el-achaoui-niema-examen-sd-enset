package ma.enset.transferservice.command.controllers;

import ma.enset.transferservice.command.commands.CreateTransferCommand;
import ma.enset.transferservice.command.commands.UpdateTransferStatusCommand;
import ma.enset.transferservice.command.dtos.TransferRequestDTO;
import ma.enset.transferservice.enums.TransferStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public TransferCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody TransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(UUID.randomUUID().toString(), request.beneficiaryId(),
                request.sourceRib(), request.amount(), request.description(), request.type()));
    }

    @PutMapping("/{id}/status/{status}")
    public CompletableFuture<Void> updateStatus(@PathVariable String id, @PathVariable TransferStatus status) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, status));
    }

    @GetMapping("/events/{id}")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(e -> (Object) e.getPayload()).toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handle(Exception exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
