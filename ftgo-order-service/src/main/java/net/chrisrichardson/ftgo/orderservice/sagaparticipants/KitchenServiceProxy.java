package net.chrisrichardson.ftgo.orderservice.sagaparticipants;

import io.eventuate.tram.commands.common.Success;
import io.eventuate.tram.sagas.simpledsl.CommandEndpoint;
import io.eventuate.tram.sagas.simpledsl.CommandEndpointBuilder;
import net.chrisrichardson.ftgo.kitchenservice.api.*;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class KitchenServiceProxy {

  // Bounded: only the most recent replies are kept, so memory use doesn't grow with order volume.
  static final int MAX_RECENT_TICKET_REPLIES = 1000;

  private final Map<Long, CreateTicketReply> recentTicketReplies = Collections.synchronizedMap(
          new LinkedHashMap<Long, CreateTicketReply>() {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, CreateTicketReply> eldest) {
              return size() > MAX_RECENT_TICKET_REPLIES;
            }
          });

  public final CommandEndpoint<CreateTicket> create = CommandEndpointBuilder
          .forCommand(CreateTicket.class)
          .withChannel(KitchenServiceChannels.COMMAND_CHANNEL)
          .withReply(CreateTicketReply.class)
          .build();

  public void recordTicketReply(long orderId, CreateTicketReply reply) {
    recentTicketReplies.put(orderId, reply);
  }

  public CreateTicketReply getLastTicketReply(long orderId) {
    return recentTicketReplies.get(orderId);
  }

  public final CommandEndpoint<ConfirmCreateTicket> confirmCreate = CommandEndpointBuilder
          .forCommand(ConfirmCreateTicket.class)
          .withChannel(KitchenServiceChannels.COMMAND_CHANNEL)
          .withReply(Success.class)
          .build();
  public final CommandEndpoint<CancelCreateTicket> cancel = CommandEndpointBuilder
          .forCommand(CancelCreateTicket.class)
          .withChannel(KitchenServiceChannels.COMMAND_CHANNEL)
          .withReply(Success.class)
          .build();

}