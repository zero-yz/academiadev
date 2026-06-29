package infrastructure.persistence;

import application.repositories.SupportTicketQueue;
import domain.entities.SupportTicket;

import java.util.ArrayDeque;
import java.util.Queue;

public class SupportTicketQueueEmMemoria implements SupportTicketQueue {
    private final Queue<SupportTicket> fila = new ArrayDeque<>();

    @Override
    public void addTicket(SupportTicket ticket) {
        fila.add(ticket);
    }

    @Override
    public SupportTicket nextTicket() {
        return fila.poll();
    }

    @Override
    public boolean isEmpty() {
        return fila.isEmpty();
    }
}
