package net.chrisrichardson.ftgo.orderservice.sagaparticipants;

import net.chrisrichardson.ftgo.kitchenservice.api.CreateTicketReply;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class KitchenServiceProxyTest {

  @Test
  public void shouldReturnTheLastTicketReplyRecordedForAnOrder() {
    KitchenServiceProxy proxy = new KitchenServiceProxy();
    proxy.recordTicketReply(1L, new CreateTicketReply(10L));
    proxy.recordTicketReply(1L, new CreateTicketReply(11L));

    assertEquals(11L, proxy.getLastTicketReply(1L).getTicketId());
    assertNull(proxy.getLastTicketReply(2L));
  }

  @Test
  public void shouldKeepOnlyTheMostRecentReplies() {
    KitchenServiceProxy proxy = new KitchenServiceProxy();
    int max = KitchenServiceProxy.MAX_RECENT_TICKET_REPLIES;
    for (long orderId = 1; orderId <= max + 1; orderId++)
      proxy.recordTicketReply(orderId, new CreateTicketReply(orderId));

    assertNull(proxy.getLastTicketReply(1L));
    assertEquals(max + 1, proxy.getLastTicketReply(max + 1).getTicketId());
  }
}
