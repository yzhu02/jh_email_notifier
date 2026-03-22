SELECT
	o.salordicode,
	o.salordcode,
	o.outordercode,
	p.paymode,
	d.cname paymode_name,
	p.fdatenum,
	c.ccode customer_code,
	c.cname customer_name,
	c.email customer_email,
	c.addr customer_addr,
	w.wcode sr_code,
	w.wname sr_name_zh,
	w.ewname sr_name_en,
	w.email sr_email
FROM salorder o
LEFT JOIN salorderp p ON p.salordicode=o.salordicode
LEFT JOIN dictinfo d ON d.code=p.paymode AND d.dictid=2
LEFT JOIN ccode c ON c.ccode=o.ccode
LEFT JOIN wcode w ON w.wcode=o.vprepare
WHERE (o.salordicode=? OR o.salordicode LIKE ?) AND o.salordcode=?
ORDER BY o.salordicode
