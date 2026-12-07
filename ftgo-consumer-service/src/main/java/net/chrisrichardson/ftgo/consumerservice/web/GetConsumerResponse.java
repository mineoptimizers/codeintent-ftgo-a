package net.chrisrichardson.ftgo.consumerservice.web;

import net.chrisrichardson.ftgo.common.PersonName;

public class GetConsumerResponse extends CreateConsumerResponse {
  private PersonName name;

  public PersonName getName() {
    return name;
  }

  @Override
  @com.fasterxml.jackson.annotation.JsonProperty("consumerId")
  public long getConsumerId() {
    return super.getConsumerId();
  }

  public GetConsumerResponse(long consumerId, PersonName name) {
    super(consumerId);
    this.name = name;
  }
}
