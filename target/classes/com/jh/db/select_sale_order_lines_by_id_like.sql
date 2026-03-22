SELECT
	d.salordicode,
	d.idx,
	d.cgcode,
	d.cgcodesal,
	d.gnamedesc,
	d.u_version,
	d.qtp,
	d.qty,
	d.upric_p,
	d.consigndate
FROM salorderg d
WHERE d.salordicode=? OR d.salordicode LIKE ?
ORDER BY d.cgcode
