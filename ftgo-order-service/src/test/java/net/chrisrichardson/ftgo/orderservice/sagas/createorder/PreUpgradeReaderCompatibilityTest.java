package net.chrisrichardson.ftgo.orderservice.sagas.createorder;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import io.eventuate.common.json.mapper.JSonMapper;
import io.eventuate.tram.sagas.orchestration.SagaDataSerde;
import net.chrisrichardson.ftgo.common.CommonJsonMapperInitializer;
import net.chrisrichardson.ftgo.common.Money;
import net.chrisrichardson.ftgo.common.MoneyModule;
import net.chrisrichardson.ftgo.kitchenservice.api.CreateTicketReply;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;

import static net.chrisrichardson.ftgo.orderservice.OrderDetailsMother.CHICKEN_VINDALOO_ORDER_DETAILS;
import static net.chrisrichardson.ftgo.orderservice.OrderDetailsMother.ORDER_ID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * During a rolling deploy, services that have not been upgraded yet still read Money with the old deserializer,
 * which accepts only strings. With the default setting, what the upgraded order service writes must stay readable
 * by them.
 */
public class PreUpgradeReaderCompatibilityTest {

  /** The Money deserializer before this change: strings only. */
  static class PreUpgradeMoneyDeserializer extends StdScalarDeserializer<Money> {
    PreUpgradeMoneyDeserializer() {
      super(Money.class);
    }

    @Override
    public Money deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
      if (jp.getCurrentToken() == JsonToken.VALUE_STRING) {
        String str = jp.getText().trim();
        return str.isEmpty() ? null : new Money(str);
      }
      throw ctxt.mappingException(getValueClass());
    }
  }

  /** Same shape as the accounting service's AuthorizeCommand and the consumer service's ValidateOrderByConsumer. */
  public static class OrderTotalCommand {
    public long consumerId;
    public long orderId;
    public Money orderTotal;
  }

  private static final ObjectMapper preUpgradeReader = new ObjectMapper()
          .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
          .registerModule(new SimpleModule().addDeserializer(Money.class, new PreUpgradeMoneyDeserializer()));

  @BeforeClass
  public static void registerMoneyModule() {
    CommonJsonMapperInitializer.registerMoneyModule();
  }

  private CreateOrderSagaState sagaState() {
    CreateOrderSagaState state = new CreateOrderSagaState(ORDER_ID, CHICKEN_VINDALOO_ORDER_DETAILS);
    state.handleCreateTicketReply(new CreateTicketReply(ORDER_ID));
    return state;
  }

  @Test
  public void preUpgradeServicesCanReadCommandsWrittenByDefault() throws IOException {
    CreateOrderSagaState state = sagaState();
    for (Object command : new Object[]{state.makeAuthorizeCommand(), state.makeValidateOrderByConsumerCommand()}) {
      OrderTotalCommand read = preUpgradeReader.readValue(JSonMapper.toJson(command), OrderTotalCommand.class);
      assertEquals(new Money("61.70"), read.orderTotal);
    }
  }

  @Test
  public void preUpgradeServicesCanReadSagaStateWrittenByDefault() throws IOException {
    String json = SagaDataSerde.serializeSagaData(sagaState()).getSagaDataJSON();
    CreateOrderSagaState read = preUpgradeReader.readValue(json, CreateOrderSagaState.class);
    assertEquals(new Money("61.70"), read.getOrderDetails().getOrderTotal());
  }

  @Test
  public void numbersAreOnlyReadableByUpgradedServices() throws IOException {
    String json = new ObjectMapper().registerModule(new MoneyModule(true))
            .writeValueAsString(sagaState().makeAuthorizeCommand());
    try {
      preUpgradeReader.readValue(json, OrderTotalCommand.class);
      fail("a service that has not been upgraded should not be able to read the number form");
    } catch (IOException expected) {
      // why writing numbers must wait until every service has been upgraded
    }
  }
}
