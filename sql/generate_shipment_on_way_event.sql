---- Execute following statement whenever bolflags is changed from non 1 to 1
---- to trigger SHIPMENT_ON_WAY event.
---- It expects a parameter passed from salorder.salordicode
---- to indicate which contextual ship order the event represents.
INSERT INTO tq_notification (
  name,
  ref_id,
  alt_ref_id
)
SELECT 
  'SHIPMENT_ON_WAY',
  o.salshipicode,
  o.salshipcode
FROM salshiporder o
WHERE o.salshipicode=?	-- on the contextual ship order
