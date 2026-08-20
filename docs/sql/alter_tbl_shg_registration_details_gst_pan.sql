-- SHG registration: optional GSTIN and PAN columns
-- Run once on target DB before deploying GST/PAN feature

ALTER TABLE tbl_shg_registration_details
    ADD COLUMN gst_no VARCHAR(15) NULL COMMENT 'Optional 15-char GSTIN' AFTER remark_by_block,
    ADD COLUMN pan_no VARCHAR(10) NULL COMMENT 'Optional 10-char PAN' AFTER gst_no;
