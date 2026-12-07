/*Reset the autoincrement id to one. Keeping it for now until all values have been inserted from all tables*/
DELETE FROM Registrations;
DELETE FROM Conferences;
DELETE FROM Credentials;
DELETE FROM Users;

DELETE FROM sqlite_sequence WHERE name = 'Conferences';
DELETE FROM sqlite_sequence WHERE name = 'Users';
DELETE FROM sqlite_sequence WHERE name = 'Registrations';

INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES("Computer Science", 10, "2026-12-16 09:00", "2026-12-16 12:00", "Vanier");
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES("Web Development Workshop", 12, "2026-12-10 12:00", "2026-12-10 15:00", NULL);
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES("AI Conference", 15, "2026-12-07 13:00", "2026-12-07 16:00", "Saint-Maxime");
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES("Cybersecurity Seminar", 8, "2026-12-07 12:00", "2026-12-07 15:00", "Montmorency College");
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES("Database Management Workshop", 2, "2027-01-01 09:00", "2027-01-01 14:00", "Vanier");
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES("Advanced C# Course", 5, "2027-01-01 09:00", "2027-01-01 12:00", "Vanier");
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES ('Software Engineering Conference', 20, '2026-12-18 10:00', '2026-12-18 15:00', 'McGill University');
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES ('Cloud Computing Workshop', 3, '2026-12-20 09:00', '2026-12-20 12:00', 'Concordia University');
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES ('Application Development', 15, '2026-12-22 13:00', '2026-12-22 16:00', 'Vanier');
INSERT INTO Conferences (Title, Capacity, Start_DateTime, End_DateTime, Location)
VALUES ('Introduction to Robotics', 10, '2027-01-05 10:00', '2027-01-05 14:00', NULL);

--USERS
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(1,'Shreeraj Patel',19,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(2,'Var Char',67,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(3,'Daniel Ghosted',76,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(5,'Adam Sandler',58,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(6,'Chandler Bing',30,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(7,'Tony Stark',45,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(8,'Roronoa Zoro',21,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(9,'Jackie Chan',70,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(10,'Wednesday Addams',18,'PARTICIPANT');
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(11,'Shrek',35,'PARTICIPANT');


--CREDENTIALS
--Password: Shreej@Pass123
INSERT INTO Credentials (U_ID,Email_Address,Password)
VALUES(1,'Sheeraj@gmail.com','4a36bf0f4d8c35b2f9e910ca0e3c652fe5156284df7affead57b39a821319307');
--Password: Charpass123!
INSERT INTO Credentials (U_ID,Email_Address,Password)
VALUES(2,'varchar@gmail.com','bf4ba87d009bd8f5044a0f17eff7365c63e740b70468ad67659c5030a6078d50');
--Password: Bropass123!
INSERT INTO Credentials (U_ID,Email_Address,Password)
VALUES(3,'broo@gmail.com','b4849c4e574b0789ceda2527dbda490451348374413921ea4a5feed9648ad848');
--Password for all of them are DemoPass123!
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(5,'adam@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(6,'chandler@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(7,'tony@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(8,'zoro@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(9,'jackie@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(10,'wednesday@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');
INSERT INTO Credentials(U_ID,Email_Address,Password)
VALUES(11,'shrek@example.com','f66ab64ee835a598a63873fc71f4b1fdf4416f35e1623d4aaf4088dc612bb8a2');

--REGISTRATIONS
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(5,3,'2026-11-05 15:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(5,1,'2026-12-05 18:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(5,2,'2026-11-25 21:00','WAITLISTED',1);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(4,1,'2026-11-05 09:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(1,5,'2026-12-01 10:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(1,6,'2026-12-02 11:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(1,7,'2026-12-03 12:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(1,8,'2026-12-04 13:00','CONFIRMED',NULL);

INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(3,5,'2026-12-01 09:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(3,9,'2026-12-02 10:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(3,10,'2026-12-03 11:00','CONFIRMED',NULL);

INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(4,6,'2026-12-01 10:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(4,7,'2026-12-02 11:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(4,8,'2026-12-03 12:00','CONFIRMED',NULL);

INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(7,5,'2026-12-01 10:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(7,9,'2026-12-02 11:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(7,11,'2026-12-03 12:00','CONFIRMED',NULL);

INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(8,5,'2026-12-01 09:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(8,6,'2026-12-01 10:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(8,7,'2026-12-01 11:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(8,8,'2026-12-02 09:00','WAITLISTED',1);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(8,9,'2026-12-03 09:00','WAITLISTED',2);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(8,10,'2026-12-04 09:00','WAITLISTED',3);

INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(9,10,'2026-12-01 10:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(9,11,'2026-12-02 11:00','CONFIRMED',NULL);
INSERT INTO Registrations(C_ID,U_ID,Registration_Date,Status,Waitlist_Position)
VALUES(9,5,'2026-12-03 12:00','CANCELLED',NULL);