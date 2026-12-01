package net.chrisrichardson.ftgo.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

/**
 * A customer's payment token. It travels as a plain JSON string, but is never written out in full by
 * {@link #toString()}, so it stays out of logs.
 */
public class PaymentToken {

  private final String value;

  @JsonCreator
  public PaymentToken(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof PaymentToken && Objects.equals(value, ((PaymentToken) o).value);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(value);
  }

  @Override
  public String toString() {
    return "****";
  }
}
