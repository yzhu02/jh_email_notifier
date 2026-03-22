---- sheetcode='1215601' in salshiporder table represents a delivery order.
---- sheetcode='1215901' in invoice table represents an invoice for an expected/receivable payment.
---- sheetcode='1218002' in invoice table represents an invoice that is actually paid already.
---- u_agency='02' in salshiporder table represents non-agent delivery order.
---- redflags IS NULL OR redflags=<>1 indicates an non-obsolete invoice.
---- bcleared IS NULL OR bcleared='02' indicates a non-cleared invoice


SELECT
	o.salshipicode,
	o.salshipcode,
	o.outordercode,
	ISNULL(o.usd, 0) expected_payment_amount,
	ISNULL(p.paid_amount, 0) paid_amount,
	ISNULL(o.usd, 0) - ISNULL(p.paid_amount, 0) AS unpaid_amount,
	o.rdate AS invoice_date,
	GETDATE() AS today,
	DATEDIFF(DAY, o.rdate, GETDATE()) AS overdue_days,
	c.ccode customer_code,
	c.cname customer_name,
	c.email customer_email,
	c.addr customer_addr,
	w.wcode sr_code,
	w.wname sr_name_zh,
	w.ewname sr_name_en,
	w.email sr_email
FROM salshiporder AS o
LEFT JOIN (
	SELECT
		g.invcodex,
		SUM(g.usd) AS paid_amount
	FROM invoiceg AS g
	LEFT JOIN invoice AS i ON i.invicode=g.invicode
	WHERE i.sheetcode='1218002' AND g.invcodex IS NOT NULL
	GROUP BY g.invcodex
) AS p ON p.invcodex=o.salshipcode
LEFT JOIN ccode AS c ON c.ccode=o.jhccode
LEFT JOIN wcode w ON w.wcode=o.vprepare
WHERE o.sheetcode='1215601'
	AND o.status='70'
	AND o.u_agency='02'
	AND ISNULL(o.usd, 0) - ISNULL(p.paid_amount, 0) > 0
	AND o.salshipcode IN (
		SELECT invcode
		FROM invoice
		WHERE sheetcode='1215901'
		AND (redflags IS NULL OR redflags<>1)
		AND (bcleared IS NULL OR bcleared='02')
	)
	AND (o.redflags IS NULL OR o.redflags<>1)
	AND o.bolflags=1
	AND o.rdate>=?
	AND ISNULL(o.usd, 0) - ISNULL(p.paid_amount, 0)>=?

--	AND o.salshipcode NOT IN (
--		SELECT DISTINCT alt_ref_id
--		FROM tq_notification
--		WHERE name=? AND status='SENT'
--	)
