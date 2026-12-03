package net.chrisrichardson.ftgo.orderservice.sagas.cancelorder;

import net.chrisrichardson.ftgo.accountservice.api.AccountingServiceChannels;
import net.chrisrichardson.ftgo.accountservice.api.ReverseAuthorizationCommand;
import net.chrisrichardson.ftgo.common.CommonJsonMapperInitializer;
import net.chrisrichardson.ftgo.common.Money;
import net.chrisrichardson.ftgo.kitchenservice.api.BeginCancelTicketCommand;
import net.chrisrichardson.ftgo.kitchenservice.api.KitchenServiceChannels;
import net.chrisrichardson.ftgo.kitchenservice.api.UndoBeginCancelTicketCommand;
import net.chrisrichardson.ftgo.orderservice.api.OrderServiceChannels;
import net.chrisrichardson.ftgo.orderservice.sagaparticipants.BeginCancelCommand;
import net.chrisrichardson.ftgo.orderservice.sagaparticipants.UndoBeginCancelCommand;
import org.junit.BeforeClass;
import org.junit.Test;

import static io.eventuate.tram.sagas.testing.SagaUnitTestSupport.given;

public class CancelOrderSagaTest {

  private static final long CONSUMER_ID = 1511300065921L;
  private static final long ORDER_ID = 99L;
  private static final long RESTAURANT_ID = 1L;
  private static final Money ORDER_TOTAL = new Money("61.70");

  @BeforeClass
  public static void initialize() {
    CommonJsonMapperInitializer.registerMoneyModule();
  }

  @Test
  public void failedCancelUndoesTheTicketsPendingCancellation() {
    CancelOrderSaga saga = new CancelOrderSaga();
    saga.initializeSagaDefinition();
    CancelOrderSagaData data = new CancelOrderSagaData(CONSUMER_ID, ORDER_ID, ORDER_TOTAL);
    data.setRestaurantId(RESTAURANT_ID);

    given().saga(saga, data)
            .expect().command(new BeginCancelCommand(ORDER_ID)).to(OrderServiceChannels.COMMAND_CHANNEL)
            .andGiven().successReply()
            .expect().command(new BeginCancelTicketCommand(RESTAURANT_ID, ORDER_ID)).to(KitchenServiceChannels.COMMAND_CHANNEL)
            .andGiven().successReply()
            .expect().command(new ReverseAuthorizationCommand(CONSUMER_ID, ORDER_ID, ORDER_TOTAL))
            .to(AccountingServiceChannels.accountingServiceChannel)
            .andGiven().failureReply()
            .expect().command(new UndoBeginCancelTicketCommand(RESTAURANT_ID, ORDER_ID)).to(KitchenServiceChannels.COMMAND_CHANNEL)
            .andGiven().successReply()
            .expect().command(new UndoBeginCancelCommand(ORDER_ID)).to(OrderServiceChannels.COMMAND_CHANNEL)
            .andGiven().successReply()
            .expectRolledBack();
  }
}
