package application.usecases;

import application.repositories.SupportTicketQueue;
import domain.entities.SupportTicket;
import domain.exceptions.BusinessException;

public class AtenderTicketUseCase {
    private final SupportTicketQueue ticketQueue;

    public AtenderTicketUseCase(SupportTicketQueue ticketQueue) {
        this.ticketQueue = ticketQueue;
    }

    public SupportTicket executar() {
        if (ticketQueue.isEmpty()) {
            throw new BusinessException("Nao ha tickets pendentes na fila.");
        }
        return ticketQueue.nextTicket();
    }
}
