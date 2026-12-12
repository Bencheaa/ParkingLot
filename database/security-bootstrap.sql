-- Run against the ParkingLot database after deploying the application.
-- The existing User entity uses the table `user`; configure the JDBC realm accordingly.
UPDATE `user`
SET `password` = '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918'
WHERE `username` = 'admin';

INSERT INTO `usergroups` (`id`, `usergroup`, `username`)
SELECT -1, 'WRITE_CARS', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM `usergroups` WHERE `username` = 'admin' AND `usergroup` = 'WRITE_CARS');

INSERT INTO `usergroups` (`id`, `usergroup`, `username`)
SELECT -2, 'READ_CARS', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM `usergroups` WHERE `username` = 'admin' AND `usergroup` = 'READ_CARS');

INSERT INTO `usergroups` (`id`, `usergroup`, `username`)
SELECT -3, 'WRITE_USERS', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM `usergroups` WHERE `username` = 'admin' AND `usergroup` = 'WRITE_USERS');

INSERT INTO `usergroups` (`id`, `usergroup`, `username`)
SELECT -4, 'READ_USERS', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM `usergroups` WHERE `username` = 'admin' AND `usergroup` = 'READ_USERS');

INSERT INTO `usergroups` (`id`, `usergroup`, `username`)
SELECT -5, 'INVOICING', 'admin'
WHERE NOT EXISTS (SELECT 1 FROM `usergroups` WHERE `username` = 'admin' AND `usergroup` = 'INVOICING');
