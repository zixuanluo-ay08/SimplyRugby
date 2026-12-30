-- Simply Rugby | 2 of 3 | MySQL 8.0 | local demo only
-- Run this whole file once after schema.sql in a fresh Workbench tab.
-- The final result contains a new local password. Keep it private.
-- The transient invoker routine rolls back all inserts on any SQL exception.
-- The legacy application verifies MD5(password + salt). Do not deploy these fixtures.
SET NAMES utf8mb4;
USE `simply_rugby_demo`;

DELIMITER $$
CREATE PROCEDURE `simply_rugby_demo`.`install_rugby_demo_v1`()
SQL SECURITY INVOKER
BEGIN
  DECLARE v_password VARCHAR(32);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  START TRANSACTION;
  IF EXISTS (SELECT 1 FROM `simply_rugby_demo`.`ad`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`announcement`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`function`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`match`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`member`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`member_role`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`player`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`player_skill_profile`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`role`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`role_function`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`team`)
     OR EXISTS (SELECT 1 FROM `simply_rugby_demo`.`team_member`) THEN
    ROLLBACK;
    SELECT 'SKIPPED: one or more demo tables contain data. No records changed.' AS setup_status;
  ELSE
    SET v_password = CONCAT('Sr', LOWER(HEX(RANDOM_BYTES(8))), '7');

    INSERT INTO `simply_rugby_demo`.`role`
      (`id`, `role_name`, `description`)
    VALUES
      ('17892345678900000001', 'Membership Assistant', 'View members and manage teams, banners and announcements.'),
      ('17892345678900000002', 'Non-player Member', 'View and update a club profile.'),
      ('17892345678900000003', 'Player Member', 'View a player profile, team and skill ratings.'),
      ('17892345678900000004', 'Coach', 'Manage assigned teams and review player skills.'),
      ('17892345678900000005', 'Schedule Assistant', 'Manage fixtures and match reports.'),
      ('17892345678900000006', 'Chairman', 'View and manage match records.');

    INSERT INTO `simply_rugby_demo`.`function`
      (`id`, `name`, `is_menu`, `parent_id`, `url`)
    VALUES
      ('50000000000000000001', 'Profile Info', 1, '0', './pages/profile.html'),
      ('50000000000000000002', 'Banners', 1, '0', './pages/banner-list.html'),
      ('50000000000000000006', 'Announcements', 1, '0', './pages/announcement-list.html'),
      ('50000000000000000011', 'Members', 1, '0', './pages/member-list.html'),
      ('50000000000000000013', 'Teams', 1, '0', './pages/team-list.html'),
      ('50000000000000000019', 'Matches', 1, '0', './pages/match-list.html');

    INSERT INTO `simply_rugby_demo`.`role_function`
      (`id`, `role_id`, `function_id`)
    VALUES
      ('40000000000000000001', '17892345678900000001', '50000000000000000001'),
      ('40000000000000000002', '17892345678900000001', '50000000000000000002'),
      ('40000000000000000003', '17892345678900000001', '50000000000000000006'),
      ('40000000000000000004', '17892345678900000001', '50000000000000000011'),
      ('40000000000000000005', '17892345678900000001', '50000000000000000013'),
      ('40000000000000000006', '17892345678900000002', '50000000000000000001'),
      ('40000000000000000007', '17892345678900000003', '50000000000000000001'),
      ('40000000000000000008', '17892345678900000004', '50000000000000000001'),
      ('40000000000000000009', '17892345678900000004', '50000000000000000013'),
      ('40000000000000000010', '17892345678900000005', '50000000000000000001'),
      ('40000000000000000011', '17892345678900000005', '50000000000000000019'),
      ('40000000000000000012', '17892345678900000006', '50000000000000000001'),
      ('40000000000000000013', '17892345678900000006', '50000000000000000019');

    INSERT INTO `simply_rugby_demo`.`member`
      (`id`, `user_name`, `avatar`, `password`, `salt`, `name`, `address`, `postcode`, `sru_number`, `date_of_birth`, `mobile_number`, `email`)
    VALUES
      ('10000000000000000001', 'demomember', 'assets/demo/member-1.svg', MD5(CONCAT(v_password, 'srdemo00000000000001')), 'srdemo00000000000001', 'Jamie Vale', '1 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-001', '1991-02-04', '07700900001', 'demomember@example.com'),
      ('10000000000000000002', 'demoschedule', 'assets/demo/member-2.svg', MD5(CONCAT(v_password, 'srdemo00000000000002')), 'srdemo00000000000002', 'Mia Fletcher', '2 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-002', '1998-03-07', '07700900002', 'demoschedule@example.com'),
      ('10000000000000000003', 'democoach', 'assets/demo/member-3.svg', MD5(CONCAT(v_password, 'srdemo00000000000003')), 'srdemo00000000000003', 'Theo Brooks', '3 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-003', '1985-04-10', '07700900003', 'democoach@example.com'),
      ('10000000000000000004', 'demoplayer', 'assets/demo/member-4.svg', MD5(CONCAT(v_password, 'srdemo00000000000004')), 'srdemo00000000000004', 'Robin Shaw', '4 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-004', '1992-05-13', '07700900004', 'demoplayer@example.com'),
      ('10000000000000000005', 'demochair', 'assets/demo/member-5.svg', MD5(CONCAT(v_password, 'srdemo00000000000005')), 'srdemo00000000000005', 'Nora Ellis', '5 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-005', '1999-06-16', '07700900005', 'demochair@example.com'),
      ('10000000000000000006', 'demoadmin', 'assets/demo/member-6.svg', MD5(CONCAT(v_password, 'srdemo00000000000006')), 'srdemo00000000000006', 'Avery Green', '6 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-006', '1986-07-19', '07700900006', 'demoadmin@example.com'),
      ('10000000000000000007', 'roster07', 'assets/demo/member-7.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000007')), 'srdemo00000000000007', 'Harper Bell', '7 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-007', '1993-08-22', '07700900007', 'roster07@example.com'),
      ('10000000000000000008', 'roster08', 'assets/demo/member-8.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000008')), 'srdemo00000000000008', 'Evan Clarke', '8 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-008', '2000-09-25', '07700900008', 'roster08@example.com'),
      ('10000000000000000009', 'roster09', 'assets/demo/member-9.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000009')), 'srdemo00000000000009', 'Priya Lane', '9 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-009', '1987-10-02', '07700900009', 'roster09@example.com'),
      ('10000000000000000010', 'roster10', 'assets/demo/member-10.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000010')), 'srdemo00000000000010', 'Oscar Hale', '10 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-010', '1994-11-05', '07700900010', 'roster10@example.com'),
      ('10000000000000000011', 'roster11', 'assets/demo/member-11.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000011')), 'srdemo00000000000011', 'Grace Wood', '11 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-011', '2001-12-08', '07700900011', 'roster11@example.com'),
      ('10000000000000000012', 'roster12', 'assets/demo/member-12.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000012')), 'srdemo00000000000012', 'Luca Mills', '12 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-012', '1988-01-11', '07700900012', 'roster12@example.com'),
      ('10000000000000000013', 'roster13', 'assets/demo/member-13.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000013')), 'srdemo00000000000013', 'Zoe Reid', '13 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-013', '1995-02-14', '07700900013', 'roster13@example.com'),
      ('10000000000000000014', 'roster14', 'assets/demo/member-14.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000014')), 'srdemo00000000000014', 'Ivy West', '14 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-014', '2002-03-17', '07700900014', 'roster14@example.com'),
      ('10000000000000000015', 'roster15', 'assets/demo/member-15.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000015')), 'srdemo00000000000015', 'Finn Hunt', '15 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-015', '1989-04-20', '07700900015', 'roster15@example.com'),
      ('10000000000000000016', 'roster16', 'assets/demo/member-16.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000016')), 'srdemo00000000000016', 'Isla Moore', '16 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-016', '1996-05-23', '07700900016', 'roster16@example.com'),
      ('10000000000000000017', 'roster17', 'assets/demo/member-17.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000017')), 'srdemo00000000000017', 'Sam Knox', '17 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-017', '2003-06-26', '07700900017', 'roster17@example.com'),
      ('10000000000000000018', 'roster18', 'assets/demo/member-18.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000018')), 'srdemo00000000000018', 'Noah Beck', '18 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-018', '1990-07-03', '07700900018', 'roster18@example.com'),
      ('10000000000000000019', 'roster19', 'assets/demo/member-19.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000019')), 'srdemo00000000000019', 'Ella Young', '19 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-019', '1997-08-06', '07700900019', 'roster19@example.com'),
      ('10000000000000000020', 'roster20', 'assets/demo/member-20.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000020')), 'srdemo00000000000020', 'Leo Parks', '20 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-020', '1984-09-09', '07700900020', 'roster20@example.com'),
      ('10000000000000000021', 'roster21', 'assets/demo/member-21.svg', MD5(CONCAT(HEX(RANDOM_BYTES(24)), 'srdemo00000000000021')), 'srdemo00000000000021', 'Riley Moss', '21 Example Lane, Demo Town', 'DE1 0ZZ', 'SR-DEMO-021', '1991-10-12', '07700900021', 'roster21@example.com');

    INSERT INTO `simply_rugby_demo`.`member_role`
      (`id`, `member_id`, `role_id`)
    VALUES
      ('11000000000000000001', '10000000000000000001', '17892345678900000002'),
      ('11000000000000000002', '10000000000000000002', '17892345678900000005'),
      ('11000000000000000003', '10000000000000000003', '17892345678900000004'),
      ('11000000000000000004', '10000000000000000004', '17892345678900000003'),
      ('11000000000000000005', '10000000000000000005', '17892345678900000006'),
      ('11000000000000000006', '10000000000000000006', '17892345678900000001'),
      ('11000000000000000007', '10000000000000000007', '17892345678900000004'),
      ('11000000000000000008', '10000000000000000008', '17892345678900000004'),
      ('11000000000000000009', '10000000000000000009', '17892345678900000004'),
      ('11000000000000000010', '10000000000000000010', '17892345678900000003'),
      ('11000000000000000011', '10000000000000000011', '17892345678900000003'),
      ('11000000000000000012', '10000000000000000012', '17892345678900000003'),
      ('11000000000000000013', '10000000000000000013', '17892345678900000003'),
      ('11000000000000000014', '10000000000000000014', '17892345678900000003'),
      ('11000000000000000015', '10000000000000000015', '17892345678900000003'),
      ('11000000000000000016', '10000000000000000016', '17892345678900000003'),
      ('11000000000000000017', '10000000000000000017', '17892345678900000003'),
      ('11000000000000000018', '10000000000000000018', '17892345678900000003'),
      ('11000000000000000019', '10000000000000000019', '17892345678900000003'),
      ('11000000000000000020', '10000000000000000020', '17892345678900000003'),
      ('11000000000000000021', '10000000000000000021', '17892345678900000003');

    INSERT INTO `simply_rugby_demo`.`team`
      (`id`, `coach_id`, `logo`, `team_name`, `create_date`)
    VALUES
      ('20000000000000000001', '10000000000000000003', 'assets/demo/club-1.svg', 'Birmingham Lions', '2026-01-01'),
      ('20000000000000000002', '10000000000000000007', 'assets/demo/club-2.svg', 'Canal Rovers', '2026-01-02'),
      ('20000000000000000003', '10000000000000000008', 'assets/demo/club-3.svg', 'Hilltop Falcons', '2026-01-03'),
      ('20000000000000000004', '10000000000000000009', 'assets/demo/club-4.svg', 'Oakwood RFC', '2026-01-04');

    INSERT INTO `simply_rugby_demo`.`player`
      (`id`, `member_id`, `team_id`, `position`)
    VALUES
      ('30000000000000000004', '10000000000000000004', '20000000000000000001', 'Centre'),
      ('30000000000000000010', '10000000000000000010', '20000000000000000001', 'Wing'),
      ('30000000000000000011', '10000000000000000011', '20000000000000000001', 'Hooker'),
      ('30000000000000000012', '10000000000000000012', '20000000000000000002', 'Full back'),
      ('30000000000000000013', '10000000000000000013', '20000000000000000002', 'Prop'),
      ('30000000000000000014', '10000000000000000014', '20000000000000000002', 'Fly half'),
      ('30000000000000000015', '10000000000000000015', '20000000000000000003', 'Scrum half'),
      ('30000000000000000016', '10000000000000000016', '20000000000000000003', '2nd row'),
      ('30000000000000000017', '10000000000000000017', '20000000000000000003', 'Back row'),
      ('30000000000000000018', '10000000000000000018', '20000000000000000004', 'Wing'),
      ('30000000000000000019', '10000000000000000019', '20000000000000000004', 'Centre'),
      ('30000000000000000020', '10000000000000000020', '20000000000000000004', 'Prop'),
      ('30000000000000000021', '10000000000000000021', NULL, 'Fly half');

    INSERT INTO `simply_rugby_demo`.`team_member`
      (`id`, `team_id`, `member_id`)
    VALUES
      ('21000000000000000004', '20000000000000000001', '10000000000000000004'),
      ('21000000000000000010', '20000000000000000001', '10000000000000000010'),
      ('21000000000000000011', '20000000000000000001', '10000000000000000011'),
      ('21000000000000000012', '20000000000000000002', '10000000000000000012'),
      ('21000000000000000013', '20000000000000000002', '10000000000000000013'),
      ('21000000000000000014', '20000000000000000002', '10000000000000000014'),
      ('21000000000000000015', '20000000000000000003', '10000000000000000015'),
      ('21000000000000000016', '20000000000000000003', '10000000000000000016'),
      ('21000000000000000017', '20000000000000000003', '10000000000000000017'),
      ('21000000000000000018', '20000000000000000004', '10000000000000000018'),
      ('21000000000000000019', '20000000000000000004', '10000000000000000019'),
      ('21000000000000000020', '20000000000000000004', '10000000000000000020');

    INSERT INTO `simply_rugby_demo`.`player_skill_profile`
      (`id`, `player_id`, `passing_standard`, `passing_standard_comment`, `passing_spin`, `passing_spin_comment`, `passing_pop`, `passing_pop_comment`, `tackling_front`, `tackling_front_comment`, `tackling_rear`, `tackling_rear_comment`, `tackling_side`, `tackling_side_comment`, `tackling_scrabble`, `tackling_scrabble_comment`, `kicking_drop`, `kicking_drop_comment`, `kicking_punt`, `kicking_punt_comment`, `kicking_grubber`, `kicking_grubber_comment`, `kicking_goal`, `kicking_goal_comment`)
    VALUES
      ('31000000000000000004', '30000000000000000004', 5, 'Accurate passes to both sides.', 4, 'Good rotation on longer passes.', 3, 'Release a little earlier in traffic.', 5, 'Consistent in contact drills.', 3, 'Keep tracking the runner.', 4, 'Good timing in the last session.', 4, 'Strong recovery after a line break.', 2, 'Practise the ball drop before adding pace.', 4, 'Good distance from the back field.', 3, 'Aim into the space behind the line.', 3, 'Repeat the same run-up on every kick.'),
      ('31000000000000000010', '30000000000000000010', 4, NULL, 3, NULL, 5, NULL, 3, NULL, 4, NULL, 4, NULL, 3, NULL, 2, NULL, 4, NULL, 4, NULL, 2, NULL),
      ('31000000000000000011', '30000000000000000011', 4, NULL, 3, NULL, 4, NULL, 5, NULL, 4, NULL, 5, NULL, 4, NULL, 1, NULL, 3, NULL, 1, NULL, 2, NULL),
      ('31000000000000000012', '30000000000000000012', 4, NULL, 4, NULL, 3, NULL, 3, NULL, 5, NULL, 4, NULL, 3, NULL, 4, NULL, 5, NULL, 3, NULL, 4, NULL),
      ('31000000000000000013', '30000000000000000013', 3, NULL, 2, NULL, 4, NULL, 5, NULL, 4, NULL, 5, NULL, 4, NULL, 1, NULL, 2, NULL, 2, NULL, 1, NULL),
      ('31000000000000000014', '30000000000000000014', 5, NULL, 5, NULL, 3, NULL, 3, NULL, 3, NULL, 4, NULL, 3, NULL, 5, NULL, 4, NULL, 4, NULL, 5, NULL),
      ('31000000000000000015', '30000000000000000015', 5, NULL, 4, NULL, 5, NULL, 4, NULL, 3, NULL, 4, NULL, 4, NULL, 3, NULL, 4, NULL, 3, NULL, 3, NULL),
      ('31000000000000000016', '30000000000000000016', 4, NULL, 3, NULL, 4, NULL, 5, NULL, 4, NULL, 4, NULL, 3, NULL, 1, NULL, 2, NULL, 2, NULL, 1, NULL),
      ('31000000000000000017', '30000000000000000017', 3, NULL, 4, NULL, 4, NULL, 4, NULL, 5, NULL, 5, NULL, 4, NULL, 1, NULL, 3, NULL, 2, NULL, 2, NULL),
      ('31000000000000000018', '30000000000000000018', 4, NULL, 4, NULL, 3, NULL, 3, NULL, 4, NULL, 4, NULL, 5, NULL, 3, NULL, 5, NULL, 4, NULL, 2, NULL),
      ('31000000000000000019', '30000000000000000019', 4, NULL, 5, NULL, 4, NULL, 4, NULL, 3, NULL, 4, NULL, 4, NULL, 3, NULL, 4, NULL, 4, NULL, 3, NULL),
      ('31000000000000000020', '30000000000000000020', 3, NULL, 2, NULL, 4, NULL, 5, NULL, 4, NULL, 4, NULL, 3, NULL, 0, 'Not assessed this session.', 2, NULL, 1, NULL, 1, NULL);

    INSERT INTO `simply_rugby_demo`.`match`
      (`id`, `team_id`, `opponent_team_id`, `location`, `date_of_match`, `ko_time`, `result`, `score`, `first_half`, `first_half_opponent`, `first_half_points_for`, `first_half_points_against`, `second_half`, `second_half_opponent`, `second_half_points_for`, `second_half_points_against`, `venue`)
    VALUES
      ('60000000000000000001', '20000000000000000001', '20000000000000000002', 'home', '2026-12-12', '15:00:00', 'Won', '21-14', 'Two converted tries before the interval.', 'Held scoreless in the first half.', 14, 0, 'A converted try from a midfield break.', 'Two converted tries narrowed the gap.', 7, 14, 'Brookfield Park'),
      ('60000000000000000002', '20000000000000000003', '20000000000000000004', 'away', '2026-12-05', '14:30:00', 'Lost', '10-17', 'A converted try from a driving maul.', 'A penalty and a converted try.', 7, 10, 'One penalty after the restart.', 'A late converted try sealed the win.', 3, 7, 'Oakwood Ground'),
      ('60000000000000000003', '20000000000000000002', '20000000000000000003', 'home', '2026-11-28', '13:00:00', 'Drew', '12-12', 'One try in the corner.', 'One converted try.', 5, 7, 'A conversion put Rovers in front.', 'A late try levelled the scores.', 7, 5, 'Canalside Field'),
      ('60000000000000000004', '20000000000000000004', '20000000000000000001', 'away', '2026-11-21', '15:00:00', 'Lost', '0-17', 'No points before half-time.', 'A converted try from close range.', 0, 7, 'The final attack fell short.', 'A penalty and another converted try.', 0, 10, 'Brookfield Park'),
      ('60000000000000000005', '20000000000000000001', '20000000000000000003', 'away', '2026-11-14', '14:00:00', 'Won', '20-12', 'A penalty and a converted try.', 'A try from the wing.', 10, 5, 'A converted try and a penalty.', 'One converted try after the break.', 10, 7, 'Hilltop Field'),
      ('60000000000000000006', '20000000000000000002', '20000000000000000004', 'home', '2026-11-07', '13:30:00', 'Won', '12-3', 'One converted try.', 'A penalty from distance.', 7, 3, 'A second try near the touchline.', 'No further points.', 5, 0, 'Canalside Field');

    INSERT INTO `simply_rugby_demo`.`ad`
      (`id`, `title`, `img`, `sort`)
    VALUES
      ('70000000000000000001', 'Match Day', 'assets/demo/matchday.svg', 1),
      ('70000000000000000002', 'Train Together', 'assets/demo/training.svg', 2),
      ('70000000000000000003', 'Our Club', 'assets/demo/club.svg', 3);

    INSERT INTO `simply_rugby_demo`.`announcement`
      (`id`, `title`, `content`, `time`)
    VALUES
      ('71000000000000000001', 'Lions take the home win', 'Birmingham Lions held off a second-half comeback from Canal Rovers to win 21-14 at Brookfield Park.', '2026-12-12 18:30:00'),
      ('71000000000000000002', 'Winter training', 'Wednesday training moves indoors this week. Meet in the sports hall at 18:30 and bring indoor shoes.', '2026-12-08 12:00:00'),
      ('71000000000000000003', 'Club volunteers', 'The match day team is looking for two volunteers to set up the pitch and welcome visiting clubs.', '2026-12-01 09:30:00'),
      ('71000000000000000004', 'Honours even at Canalside', 'Canal Rovers and Hilltop Falcons shared the points after a late try made it 12-12.', '2026-11-28 16:30:00'),
      ('71000000000000000005', 'Player reviews', 'Check your profile for the latest skill ratings and speak to your coach about the next training session.', '2026-11-16 12:30:00');

    COMMIT;
    SELECT 'CREATED' AS setup_status, v_password AS local_demo_password;
  END IF;
END$$
DELIMITER ;
CALL `simply_rugby_demo`.`install_rugby_demo_v1`();
DROP PROCEDURE `simply_rugby_demo`.`install_rugby_demo_v1`;
