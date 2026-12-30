-- Simply Rugby | 3 of 3 | read-only | run immediately after first import
-- Expect PASS, 22 checks and zero failures. Edits in the app can change these counts.
WITH checks AS (
  SELECT 'role' AS test_name, 6 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`role`
  ) AS actual
  UNION ALL
  SELECT 'function' AS test_name, 6 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`function`
  ) AS actual
  UNION ALL
  SELECT 'role_function' AS test_name, 13 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`role_function`
  ) AS actual
  UNION ALL
  SELECT 'member' AS test_name, 21 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`member`
  ) AS actual
  UNION ALL
  SELECT 'member_role' AS test_name, 21 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`member_role`
  ) AS actual
  UNION ALL
  SELECT 'team' AS test_name, 4 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`team`
  ) AS actual
  UNION ALL
  SELECT 'player' AS test_name, 13 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`player`
  ) AS actual
  UNION ALL
  SELECT 'team_member' AS test_name, 12 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`team_member`
  ) AS actual
  UNION ALL
  SELECT 'player_skill_profile' AS test_name, 12 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`player_skill_profile`
  ) AS actual
  UNION ALL
  SELECT 'match' AS test_name, 6 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`match`
  ) AS actual
  UNION ALL
  SELECT 'ad' AS test_name, 3 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`ad`
  ) AS actual
  UNION ALL
  SELECT 'announcement' AS test_name, 5 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`announcement`
  ) AS actual
  UNION ALL
  SELECT 'members without exactly one role' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`member` m
    WHERE (SELECT COUNT(*) FROM `simply_rugby_demo`.`member_role` mr WHERE mr.member_id=m.id) <> 1
  ) AS actual
  UNION ALL
  SELECT 'broken member roles' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`member_role` mr
    LEFT JOIN `simply_rugby_demo`.`member` m ON m.id=mr.member_id LEFT JOIN `simply_rugby_demo`.`role` r ON r.id=mr.role_id
    WHERE m.id IS NULL OR r.id IS NULL
  ) AS actual
  UNION ALL
  SELECT 'broken menu links' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`role_function` rf
    LEFT JOIN `simply_rugby_demo`.`role` r ON r.id=rf.role_id LEFT JOIN `simply_rugby_demo`.`function` f ON f.id=rf.function_id
    WHERE r.id IS NULL OR f.id IS NULL OR f.is_menu<>1 OR f.url IS NULL
  ) AS actual
  UNION ALL
  SELECT 'invalid coaches' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`team` t
    LEFT JOIN `simply_rugby_demo`.`member_role` mr ON mr.member_id=t.coach_id
    LEFT JOIN `simply_rugby_demo`.`role` r ON r.id=mr.role_id
    WHERE r.id IS NULL OR r.role_name<>'Coach'
  ) AS actual
  UNION ALL
  SELECT 'invalid player roles' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`player` p
    LEFT JOIN `simply_rugby_demo`.`member_role` mr ON mr.member_id=p.member_id LEFT JOIN `simply_rugby_demo`.`role` r ON r.id=mr.role_id
    WHERE r.id IS NULL OR r.role_name<>'Player Member'
  ) AS actual
  UNION ALL
  SELECT 'inconsistent team assignments' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`player` p
    WHERE (SELECT COUNT(*) FROM `simply_rugby_demo`.`team_member` tm WHERE tm.member_id=p.member_id)
          <> CASE WHEN p.team_id IS NULL THEN 0 ELSE 1 END
       OR (p.team_id IS NOT NULL AND NOT EXISTS
            (SELECT 1 FROM `simply_rugby_demo`.`team_member` tm WHERE tm.member_id=p.member_id AND tm.team_id=p.team_id))
  ) AS actual
  UNION ALL
  SELECT 'invalid roster links' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`team_member` tm
    LEFT JOIN `simply_rugby_demo`.`team` t ON t.id=tm.team_id LEFT JOIN `simply_rugby_demo`.`player` p ON p.member_id=tm.member_id
    WHERE t.id IS NULL OR p.id IS NULL
  ) AS actual
  UNION ALL
  SELECT 'invalid assessments' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`player_skill_profile` s
    LEFT JOIN `simply_rugby_demo`.`player` p ON p.id=s.player_id
    WHERE p.id IS NULL OR p.team_id IS NULL
       OR COALESCE(s.passing_standard, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.passing_spin, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.passing_pop, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.tackling_front, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.tackling_rear, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.tackling_side, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.tackling_scrabble, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.kicking_drop, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.kicking_punt, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.kicking_grubber, -1) NOT BETWEEN 0 AND 5
       OR COALESCE(s.kicking_goal, -1) NOT BETWEEN 0 AND 5
  ) AS actual
  UNION ALL
  SELECT 'invalid matches' AS test_name, 0 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`match` g
    LEFT JOIN `simply_rugby_demo`.`team` a ON g.team_id=a.id LEFT JOIN `simply_rugby_demo`.`team` b ON g.opponent_team_id=b.id
    WHERE a.id IS NULL OR b.id IS NULL OR a.id=b.id OR g.score IS NULL OR g.result IS NULL
       OR g.first_half_points_for IS NULL OR g.second_half_points_for IS NULL
       OR g.first_half_points_against IS NULL OR g.second_half_points_against IS NULL
       OR g.score<>CONCAT(g.first_half_points_for+g.second_half_points_for,'-',g.first_half_points_against+g.second_half_points_against)
       OR g.result<>CASE
         WHEN g.first_half_points_for+g.second_half_points_for>g.first_half_points_against+g.second_half_points_against THEN 'Won'
         WHEN g.first_half_points_for+g.second_half_points_for<g.first_half_points_against+g.second_half_points_against THEN 'Lost'
         ELSE 'Drew' END
  ) AS actual
  UNION ALL
  SELECT 'demo player linked to demo coach' AS test_name, 1 AS expected, (
    SELECT COUNT(*) FROM `simply_rugby_demo`.`member` m
    JOIN `simply_rugby_demo`.`player` p ON p.member_id=m.id JOIN `simply_rugby_demo`.`team` t ON t.id=p.team_id
    JOIN `simply_rugby_demo`.`member` c ON c.id=t.coach_id JOIN `simply_rugby_demo`.`player_skill_profile` s ON s.player_id=p.id
    WHERE m.user_name='demoplayer' AND c.user_name='democoach' AND t.team_name='Birmingham Lions'
  ) AS actual
)
SELECT CASE WHEN SUM(actual<>expected)=0 THEN 'PASS' ELSE 'CHECK' END AS demo_status,
       COUNT(*) AS checks_run,
       SUM(actual<>expected) AS failed_checks,
       GROUP_CONCAT(CASE WHEN actual<>expected THEN CONCAT(test_name,' (',actual,'/',expected,')') END) AS mismatches
FROM checks;
