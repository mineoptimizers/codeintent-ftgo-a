package net.chrisrichardson.ftgo.orderservice.api.events;

public enum OrderState {
  APPROVAL_PENDING,
  APPROVED,
  REJECTED,
  CANCELLATION_PENDING,
  CANCELLED,
  REVISION_PENDING,
}
