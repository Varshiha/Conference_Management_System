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


--USERS
INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(1,'Shreeraj Patel',19,'PARTICIPANT');

INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(2,'Var Char',67,'PARTICIPANT');

INSERT INTO Users(U_ID,Full_Name,Age,Role)
VALUES(3,'Daniel Ghosted',76,'PARTICIPANT');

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

--REGISTRATIONS
INSERT INTO Registrations(C_ID, U_ID, Registration_Date, Status, Waitlist_Position)
VALUES(5, 3, "2026-11-05 15:00", "CONFIRMED", null);
INSERT INTO Registrations(C_ID, U_ID, Registration_Date, Status, Waitlist_Position)
VALUES(5, 1, "2026-12-05 18:00", "CONFIRMED", null);
INSERT INTO Registrations(C_ID, U_ID, Registration_Date, Status, Waitlist_Position)
VALUES(5, 2, "2026-11-25 21:00", "WAITLISTED", 1);
INSERT INTO Registrations(C_ID, U_ID, Registration_Date, Status, Waitlist_Position)
VALUES(4, 1, "2026-11-05 09:00", "CONFIRMED", null);



