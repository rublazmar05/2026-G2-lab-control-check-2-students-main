-- One admin user, named admin1 with password 4dm1n and authority ADMIN
INSERT INTO authorities(id,authority) VALUES (1,'ADMIN');
INSERT INTO appusers(id,username,password,rating,authority) VALUES (1,'admin1','$2a$10$nMmTWAhPTqXqLDJTag3prumFrAJpsYtroxf0ojesFYq0k4PmcbWUS',NULL,1);

-- School members (teachers and students), all of them with password 0wn3r and authority PLAYER
INSERT INTO authorities(id,authority) VALUES (2,'PLAYER');
INSERT INTO appusers(id,username,password,rating,authority) VALUES (4,'teacher1','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2150,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (5,'teacher2','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1980,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (6,'student1','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1200,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (7,'student2','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1350,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (8,'student3','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1100,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (9,'student4','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1500,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (10,'student5','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1280,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (11,'student6','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1420,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (12,'student7','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1000,2);
INSERT INTO appusers(id,username,password,rating,authority) VALUES (13,'student8','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',1600,2);

-- Piece types
INSERT INTO piece_type(id,name,piece_value) VALUES (1,'Pawn',1);
INSERT INTO piece_type(id,name,piece_value) VALUES (2,'Knight',3);
INSERT INTO piece_type(id,name,piece_value) VALUES (3,'Bishop',3);
INSERT INTO piece_type(id,name,piece_value) VALUES (4,'Rook',5);
INSERT INTO piece_type(id,name,piece_value) VALUES (5,'Queen',9);
INSERT INTO piece_type(id,name,piece_value) VALUES (6,'King',0);

-- Boards (one per match)
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (1,TRUE,'2026-09-01 10:30:00',FALSE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (2,FALSE,'2026-09-03 17:40:00',FALSE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (3,TRUE,'2026-09-08 11:20:00',TRUE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (4,TRUE,'2026-10-14 16:05:00',FALSE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (5,FALSE,'2026-09-10 18:50:00',FALSE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (6,TRUE,'2026-09-15 19:25:00',FALSE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (7,FALSE,'2026-10-14 18:10:00',FALSE);
INSERT INTO chess_board(id,white_turn,current_turn_start,jaque) VALUES (8,TRUE,'2026-09-20 12:35:00',TRUE);

-- Positions (one per piece, same id as the piece)
INSERT INTO position(id,pos_x,pos_y) VALUES (1,5,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (2,5,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (3,4,4);
INSERT INTO position(id,pos_x,pos_y) VALUES (4,7,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (5,7,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (6,1,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (7,2,2);
INSERT INTO position(id,pos_x,pos_y) VALUES (8,8,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (9,3,3);
INSERT INTO position(id,pos_x,pos_y) VALUES (10,5,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (11,5,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (12,1,2);
INSERT INTO position(id,pos_x,pos_y) VALUES (13,3,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (14,6,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (15,4,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (16,4,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (17,6,6);
INSERT INTO position(id,pos_x,pos_y) VALUES (18,5,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (19,5,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (20,8,1);
INSERT INTO position(id,pos_x,pos_y) VALUES (21,1,8);
INSERT INTO position(id,pos_x,pos_y) VALUES (22,1,7);

-- Pieces (two kings on every board, plus a few more pieces)
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (1,'WHITE',FALSE,1,6,1);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (2,'BLACK',FALSE,2,6,1);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (3,'WHITE',FALSE,3,5,1);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (4,'WHITE',FALSE,4,6,2);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (5,'BLACK',FALSE,5,6,2);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (6,'BLACK',FALSE,6,4,2);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (7,'WHITE',FALSE,7,6,3);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (8,'BLACK',FALSE,8,6,3);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (9,'BLACK',TRUE,9,2,3);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (10,'WHITE',FALSE,10,6,4);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (11,'BLACK',FALSE,11,6,4);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (12,'WHITE',FALSE,12,1,4);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (13,'WHITE',FALSE,13,6,5);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (14,'BLACK',FALSE,14,6,5);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (15,'WHITE',FALSE,15,6,6);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (16,'BLACK',FALSE,16,6,6);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (17,'BLACK',FALSE,17,3,6);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (18,'WHITE',FALSE,18,6,7);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (19,'BLACK',FALSE,19,6,7);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (20,'WHITE',FALSE,20,6,8);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (21,'BLACK',FALSE,21,6,8);
INSERT INTO piece(id,color,captured,position_id,type_id,board_id) VALUES (22,'WHITE',FALSE,22,4,8);

-- Practice matches
-- 1: student1 vs student2, student2 resigned (student1 wins)
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (1,'2026-09-01 10:00:00','2026-09-01 10:45:00',60,FALSE,6,7,7,1);
-- 2: student3 vs student1, draw agreed
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (2,'2026-09-03 17:00:00','2026-09-03 18:10:00',90,TRUE,8,6,NULL,2);
-- 3: student2 vs student3, student3 resigned (student2 wins)
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (3,'2026-09-08 11:00:00','2026-09-08 11:35:00',60,FALSE,7,8,8,3);
-- 4: student1 vs student2, not finished yet
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (4,'2026-10-14 16:00:00',NULL,60,FALSE,6,7,NULL,4);
-- 5: student4 vs student5, student4 resigned (student5 wins)
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (5,'2026-09-10 18:30:00','2026-09-10 19:20:00',120,FALSE,9,10,9,5);
-- 6: student6 vs student4, draw agreed
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (6,'2026-09-15 19:00:00','2026-09-15 20:05:00',90,TRUE,11,9,NULL,6);
-- 7: student5 vs student6, not finished yet
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (7,'2026-10-14 18:00:00',NULL,120,FALSE,10,11,NULL,7);
-- 8: student7 vs student8, student8 resigned (student7 wins)
INSERT INTO chess_match(id,start,finish,turn_duration,draw_agreed,requester_id,acceptor_id,resigned_by_id,board_id) VALUES (8,'2026-09-20 12:00:00','2026-09-20 12:50:00',60,FALSE,12,13,13,8);

-- Chess courses with their students and practice matches
INSERT INTO chess_course(id,title,start_date,end_date,max_students,teacher_id) 
                VALUES  (1,'Openings for beginners','2026-09-01','2026-12-15',10,4),
                        (2,'Endgame technique','2026-09-05','2026-12-20',8,5);

INSERT INTO course_students (course_id, student_id)
                VALUES  (1,6),
                        (1,7),
                        (1,8),
                        (2,9),
                        (2,10),
                        (2,11);

INSERT INTO course_practice_matches (course_id, match_id)
    VALUES  (1,1),
            (1,2),
            (1,3),
            (1,4),
            (2,5),
            (2,6),
            (2,7);

-- Classrooms of the school
INSERT INTO classroom(id,name,capacity,hourly_rate,demo_board)
    VALUES  (1,'Capablanca',12,20.0,TRUE),
            (2,'Tal',6,12.5,FALSE),
            (3,'Polgar',20,30.0,TRUE),
            (4,'Kasparov',8,15.0,FALSE);

-- Bookings of the classrooms (course_id is NULL when the booking is not for a course)
INSERT INTO room_booking(id,start_time,end_time,cancelled,classroom_id,booked_by_id,course_id)
    VALUES  (1,'2026-12-14 10:00:00','2026-12-14 12:00:00',FALSE,1,4,1),
            (2,'2026-12-14 17:00:00','2026-12-14 18:30:00',TRUE,1,5,2),
            (3,'2026-12-15 16:00:00','2026-12-15 19:30:00',FALSE,1,5,NULL),
            (4,'2026-12-12 09:00:00','2026-12-12 10:00:00',FALSE,1,4,1),
            (5,'2026-12-14 10:00:00','2026-12-14 11:00:00',FALSE,2,5,2),
            (6,'2026-12-16 18:00:00','2026-12-16 20:00:00',FALSE,3,4,NULL);
