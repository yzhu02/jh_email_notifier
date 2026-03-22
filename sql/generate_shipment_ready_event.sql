---- Execute following statement whenever a ship order status changed from non 70 to 70 and redflags2 != 1
---- to trigger SHIPMENT_READY event.
---- It expects a parameter passed from salorder.salordicode
---- to indicate which contextual ship order the event represents.
INSERT INTO tq_notification (
  name,
  ref_id,
  alt_ref_id
)
SELECT 
  'SHIPMENT_READY',
  o.salshipicode,
  o.salshipcode
FROM salshiporder o
WHERE o.salshipicode=?	-- on the contextual ship order
