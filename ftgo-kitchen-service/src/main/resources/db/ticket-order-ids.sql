-- Run at every startup by KitchenDomainConfiguration, after Hibernate has updated the schema. Each statement is safe to repeat.

-- Tickets created before tickets had their own IDs used their order's ID as their ID
UPDATE tickets SET order_id = id WHERE order_id IS NULL;

-- Start generated ticket IDs after the IDs that those tickets already hold
INSERT INTO ticket_ids (sequence_name, next_val)
  SELECT 'tickets', 1 FROM DUAL WHERE NOT EXISTS (SELECT * FROM ticket_ids WHERE sequence_name = 'tickets');
UPDATE ticket_ids SET next_val = (SELECT COALESCE(MAX(id), 0) + 1 FROM tickets)
  WHERE sequence_name = 'tickets' AND next_val <= (SELECT COALESCE(MAX(id), 0) FROM tickets);
