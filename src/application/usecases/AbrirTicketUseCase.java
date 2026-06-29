package application.usecases;

import application.repositories.SupportTicketQueue;
import domain.entities.SupportTicket;
import domain.entities.User;

public class AbrirTicketUseCase {
    private final SupportTicketQueue ticketQueue;

    public AbrirTicketUseCase(SupportTicketQueue ticketQueue) {
        this.ticketQueue = ticketQueue;
    }

    public void executar(User user, String title, String message) {
        ticketQueue.addTicket(new SupportTicket(user, title, message));
    }
}
