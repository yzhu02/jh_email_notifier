---- Execute following statement whenever a sale order status changed from non 70 to 70
---- to trigger SALE_ORDER event.
---- It expects a parameter passed from salorder.salordicode
---- to indicate which contextual sale order the event represents.
INSERT INTO tq_notification (
  name,
  ref_id,
  alt_ref_id
)
SELECT 
  'SALE_ORDER',
  o.salordicode,
  o.salordcode
FROM salorder o
WHERE o.salordicode=?	-- on the contextual sale order
