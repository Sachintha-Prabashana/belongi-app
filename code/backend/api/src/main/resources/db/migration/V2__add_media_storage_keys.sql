ALTER TABLE item_images
    ADD COLUMN storage_key VARCHAR(255);

ALTER TABLE claim_attachments
    ADD COLUMN storage_key VARCHAR(255);

ALTER TABLE users
    ADD COLUMN profile_image_key VARCHAR(255);
