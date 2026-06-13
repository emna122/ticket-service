package com.smartevent.ticketservice.listener;

import com.smartevent.ticketservice.dto.ReservationConfirmedEvent;
import com.smartevent.ticketservice.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationListener {

    private final TicketService ticketService;

    @RabbitListener(queues = "${rabbitmq.queues.reservation-confirmed}")
    public void handleReservationConfirmed(ReservationConfirmedEvent event) {
        log.info("Message reçu [reservation.confirmed] : reservationId={}, userId={}, eventId={}",
                event.getReservationId(), event.getUserId(), event.getEventId());
        try {
            ticketService.generateTicket(event);
            log.info("Ticket généré avec succès pour reservationId={}", event.getReservationId());
        } catch (Exception e) {
            log.error("Erreur lors de la génération du ticket pour reservationId={} : {}",
                    event.getReservationId(), e.getMessage(), e);
        }
    }
}