-- Adds the JPA constraints from the entities (unique, not null, length) to tables that already exist.
-- "create-or-extend-tables" only adds missing columns, it does not change the existing ones.
-- Run it once against the ParkingLot database, or drop the tables and let the application create them again.
-- It fails if the existing rows break a constraint (for example two cars with the same license plate).
ALTER TABLE `cars`
    MODIFY `license_plate` VARCHAR(100) NOT NULL,
    MODIFY `parking_spot` VARCHAR(100) NOT NULL,
    ADD UNIQUE (`license_plate`),
    ADD UNIQUE (`parking_spot`);

ALTER TABLE `user`
    MODIFY `email` VARCHAR(100) NOT NULL,
    MODIFY `password` VARCHAR(255) NOT NULL,
    MODIFY `username` VARCHAR(100) NOT NULL,
    ADD UNIQUE (`email`),
    ADD UNIQUE (`username`);

ALTER TABLE `usergroups`
    MODIFY `usergroup` VARCHAR(255) NOT NULL,
    MODIFY `username` VARCHAR(100) NOT NULL;

ALTER TABLE `car_photos`
    MODIFY `FILETYPE` VARCHAR(255) NOT NULL,
    MODIFY `FILENAME` VARCHAR(255) NOT NULL;
