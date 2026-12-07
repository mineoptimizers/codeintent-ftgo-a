package net.chrisrichardson.ftgo.kitchenservice.domain;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface TicketRepository extends CrudRepository<Ticket, Long> {

  Optional<Ticket> findByOrderId(Long orderId);
}
