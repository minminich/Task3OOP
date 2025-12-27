package org.example.service;

import org.example.model.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class TimetableService {

    private static final Timetable timetable = new Timetable();
    private static final Map<String, Subject> subjects = new HashMap<>();
    private static final Map<String, Teacher> teachers = new HashMap<>();
    private static final List<Group> groups = new ArrayList<>();
    private static Group currentGroup;

    public static void initializeData() {
        subjects.put("s1", new Subject("s1", "Компьютерная графика", "лекция"));
        subjects.put("s2", new Subject("s2", "Компьютерная графика", "практика"));
        subjects.put("s3", new Subject("s3", "Теория вероятностей", "практика"));
        subjects.put("s5", new Subject("s5", "Иностранный язык", "практика"));
        subjects.put("s6", new Subject("s6", "Политическая наука и технологии", "практика"));
        subjects.put("s7", new Subject("s7", "Основы Python", "практика"));

        teachers.put("t1", new Teacher("t1", "Косенко И.М."));
        teachers.put("t2", new Teacher("t2", "Некипелов Е.А."));
        teachers.put("t3", new Teacher("t3", "Гавриш О.А."));
        teachers.put("t4", new Teacher("t4", "Гончаров Л.А."));
        teachers.put("t5", new Teacher("t5", "Дылевский А.В."));

        Group group3 = new Group("g3", "Группа 3");
        Group group4 = new Group("g4", "Группа 4");
        Group group5 = new Group("g5", "Группа 5");

        groups.addAll(List.of(group3, group4, group5));
        currentGroup = group3;

        Course c1 = new Course("c1", subjects.get("s1"), teachers.get("t1"), group3);
        Course c2 = new Course("c2", subjects.get("s2"), teachers.get("t1"), group3);
        Course c3 = new Course("c3", subjects.get("s3"), teachers.get("t2"), group3);
        Course c4 = new Course("c4", subjects.get("s5"), teachers.get("t3"), group3);
        Course c5 = new Course("c5", subjects.get("s6"), teachers.get("t4"), group3);
        Course c6 = new Course("c6", subjects.get("s7"), teachers.get("t5"), group3);

        timetable.addLesson(new Lesson(c1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 35), "316п"));
        timetable.addLesson(new Lesson(c2, DayOfWeek.MONDAY, LocalTime.of(9, 45), LocalTime.of(11, 20), "477"));
        timetable.addLesson(new Lesson(c3, DayOfWeek.MONDAY, LocalTime.of(11, 30), LocalTime.of(13, 5), "307п"));
        timetable.addLesson(new Lesson(c4, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 35), "309п"));
        timetable.addLesson(new Lesson(c5, DayOfWeek.TUESDAY, LocalTime.of(9, 45), LocalTime.of(11, 20), "307п"));
        timetable.addLesson(new Lesson(c6, DayOfWeek.TUESDAY, LocalTime.of(11, 30), LocalTime.of(13, 5), "385"));


        Course c7 = new Course("c7", subjects.get("s7"), teachers.get("t5"), group4);
        Course c8 = new Course("c8", subjects.get("s3"), teachers.get("t2"), group4);
        timetable.addLesson(new Lesson(c7, DayOfWeek.WEDNESDAY, LocalTime.of(10, 0), LocalTime.of(11, 35), "401"));
        timetable.addLesson(new Lesson(c8, DayOfWeek.THURSDAY, LocalTime.of(14, 0), LocalTime.of(15, 35), "205п"));
    }

    public static String checkForConflicts(Group targetGroup, DayOfWeek day, LocalTime start, LocalTime end, String room, Teacher teacher) {
        StringBuilder errors = new StringBuilder();

        List<Lesson> allLessonsOnDay = new ArrayList<>();
        for (Group g : getGroups()) {
            allLessonsOnDay.addAll(getTimetable().getGroupTimetable(g).stream()
                    .filter(l -> l.getDayOfWeek() == day)
                    .toList());
        }

        for (Lesson existing : allLessonsOnDay) {
            LocalTime eStart = existing.getStartTime();
            LocalTime eEnd = existing.getEndTime();

            boolean overlaps = start.isBefore(eEnd) && end.isAfter(eStart);

            if (overlaps) {
                if (existing.getCourse().getGroup().equals(targetGroup)) {
                    errors.append("<strong>Группа уже имеет занятие</strong> с ")
                            .append(eStart).append(" до ").append(eEnd)
                            .append(" — ").append(existing.getCourse().getSubject().getName())
                            .append("<br>");
                }

                if (existing.getCourse().getTeacher().equals(teacher)) {
                    errors.append("<strong>Преподаватель ").append(teacher.getName())
                            .append("</strong> уже занят с ").append(eStart).append(" до ").append(eEnd)
                            .append(" — ").append(existing.getCourse().getSubject().getName())
                            .append(" (группа ").append(existing.getCourse().getGroup().getName()).append(")<br>");
                }

                if (existing.getRoom().equalsIgnoreCase(room.trim())) {
                    errors.append("<strong>Аудитория ").append(room.trim())
                            .append("</strong> уже занята с ").append(eStart).append(" до ").append(eEnd)
                            .append(" — ").append(existing.getCourse().getSubject().getName())
                            .append(" (группа ").append(existing.getCourse().getGroup().getName()).append(")<br>");
                }
            }
        }

        return errors.toString();
    }

    public static Timetable getTimetable() { return timetable; }
    public static Map<String, Subject> getSubjects() { return subjects; }
    public static Map<String, Teacher> getTeachers() { return teachers; }
    public static List<Group> getGroups() { return groups; }
    public static Group getCurrentGroup() { return currentGroup; }
    public static void setCurrentGroup(Group group) { currentGroup = group; }

    public static Course findOrCreateCourse(Group group, Subject subject, Teacher teacher) {
        return group.getCourses().stream()
                .filter(c -> c.getSubject().equals(subject))
                .findFirst()
                .orElseGet(() -> new Course("c" + System.nanoTime(), subject, teacher, group));
    }
}
