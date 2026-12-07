package net.chrisrichardson.ftgo.common;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdScalarSerializer;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Reads Money from a JSON number or a JSON string. Writes it as a JSON number only when
 * {@value #WRITE_AS_NUMBER_PROPERTY} (or the {@value #WRITE_AS_NUMBER_ENV} environment variable) is true;
 * otherwise it keeps writing the string form. Turn it on only after every service runs a version that reads
 * numbers, so services that have not been upgraded yet never receive a number.
 */
public class MoneyModule extends SimpleModule {

  public static final String WRITE_AS_NUMBER_PROPERTY = "ftgo.money.write-as-number";
  public static final String WRITE_AS_NUMBER_ENV = "FTGO_MONEY_WRITE_AS_NUMBER";

  class MoneyDeserializer extends StdScalarDeserializer<Money> {

    protected MoneyDeserializer() {
      super(Money.class);
    }

    @Override
    public Money deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException, JsonProcessingException {
      JsonToken token = jp.getCurrentToken();
      if (token == JsonToken.VALUE_NUMBER_INT || token == JsonToken.VALUE_NUMBER_FLOAT)
        return new Money(jp.getDecimalValue());
      // Money used to be written as a string ("12.34"): keep reading it, so stored saga state,
      // messages in flight and string-typed API fields still deserialize.
      if (token == JsonToken.VALUE_STRING) {
        String str = jp.getText().trim();
        if (str.isEmpty())
          return null;
        else
          return new Money(str);
      } else
        throw ctxt.mappingException(getValueClass());
    }
  }

  class MoneySerializer extends StdScalarSerializer<Money> {
    public MoneySerializer() {
      super(Money.class);
    }

    @Override
    public void serialize(Money value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
      if (writeAsNumber)
        jgen.writeNumber(new BigDecimal(value.asString()));
      else
        jgen.writeString(value.asString());
    }
  }

  // The API-spec money fields (AuthorizeCommand, ValidateOrderByConsumer, MenuItem) are BigDecimals;
  // they follow the same setting, so their wire format switches together with Money's.
  class MoneyAmountSerializer extends StdScalarSerializer<BigDecimal> {
    public MoneyAmountSerializer() {
      super(BigDecimal.class);
    }

    @Override
    public void serialize(BigDecimal value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
      if (writeAsNumber)
        jgen.writeNumber(value);
      else
        jgen.writeString(value.toPlainString());
    }
  }

  private final boolean writeAsNumber;

    @Override
  public String getModuleName() {
    return "FtgoCommonMOdule";
  }

  public MoneyModule() {
    this(writeAsNumberSetting());
  }

  public MoneyModule(boolean writeAsNumber) {
    this.writeAsNumber = writeAsNumber;
    addDeserializer(Money.class, new MoneyDeserializer());
    addSerializer(Money.class, new MoneySerializer());
    addSerializer(BigDecimal.class, new MoneyAmountSerializer());
  }

  static boolean writeAsNumberSetting() {
    String value = System.getProperty(WRITE_AS_NUMBER_PROPERTY);
    if (value == null)
      value = System.getenv(WRITE_AS_NUMBER_ENV);
    return Boolean.parseBoolean(value);
  }

}
