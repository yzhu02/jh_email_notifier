SELECT
	d.salshipicode,
	d.idx,
	d.cgcode,
	d.cgcodesal,
	d.gnamedesc,
	sd.u_version,
	d.qtp,
	d.qty
FROM salshiporderg d
LEFT JOIN salorderg sd ON sd.salordicode=d.salordicode AND sd.cgicode=d.cgicode AND sd.gattr3=d.gattr3
WHERE d.salshipicode=?
ORDER BY d.cgcode
