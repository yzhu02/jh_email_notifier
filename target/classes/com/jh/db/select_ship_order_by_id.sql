SELECT
	o.salshipicode,
	o.salshipcode,
	o.outordercode,
	o.expcustomdate onboard_date,
	c.ccode customer_code,
	c.cname customer_name,
	c.email customer_email,
	c.addr customer_addr,
	w.wcode sr_code,
	w.wname sr_name_zh,
	w.ewname sr_name_en,
	w.email sr_email
FROM salshiporder o
LEFT JOIN ccode c ON c.ccode=o.jhccode
LEFT JOIN wcode w ON w.wcode=o.vprepare
WHERE o.shipmode='01' AND o.salshipicode=? AND o.salshipcode=?
ORDER BY o.salshipicode
