USE JHERP
GO

IF EXISTS (
	SELECT * FROM sysobjects
	WHERE name='tq_notification'
	AND xtype='U'
)
DROP TABLE tq_notification
GO

CREATE TABLE tq_notification (
	id INT IDENTITY(1, 1) PRIMARY KEY,
	name VARCHAR(32) NOT NULL,
	ref_id VARCHAR(32) NOT NULL,
	alt_ref_id VARCHAR(32) NULL,
	timestamp DATETIME DEFAULT getdate(),
	status VARCHAR(32) DEFAULT 'PENDING'
)
GO

CREATE INDEX IX_name ON tq_notification (name);
CREATE INDEX IX_status ON tq_notification (status);
CREATE INDEX IX_ref_id ON tq_notification (ref_id);
CREATE INDEX IX_alt_ref_id ON tq_notification (alt_ref_id);
GO