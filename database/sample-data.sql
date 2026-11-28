-- Sample data for Student Mark Management System
-- ~15 rows across 5 subjects with fail (<40), pass (40-74), and distinction (>=75) scores.
-- Exam dates are in 2026. Some marks are tied (85, 85) to test top-N ordering.

USE student_marks_db;

INSERT INTO StudentMarks (StudentName, Subject, Marks, ExamDate) VALUES
('Amit Sharma',   'Mathematics',      85,  '2026-03-15'),
('Priya Patel',   'Mathematics',      72,  '2026-03-15'),
('Rahul Kumar',   'Physics',          45,  '2026-04-10'),
('Sneha Reddy',   'Physics',          91,  '2026-04-10'),
('Vikram Singh',  'Chemistry',        33,  '2026-05-20'),
('Anita Desai',   'Chemistry',        78,  '2026-05-20'),
('Kiran Joshi',   'English',          56,  '2026-06-05'),
('Meera Nair',    'English',          88,  '2026-06-05'),
('Arjun Verma',   'Computer Science', 95,  '2026-07-12'),
('Divya Gupta',   'Computer Science', 62,  '2026-07-12'),
('Suresh Menon',  'Mathematics',      38,  '2026-03-15'),
('Pooja Iyer',    'Physics',          85,  '2026-04-10'),
('Ravi Shankar',  'Chemistry',        50,  '2026-05-20'),
('Lakshmi Rao',   'English',          29,  '2026-06-05'),
('Naveen Pillai', 'Computer Science', 75,  '2026-07-12');
