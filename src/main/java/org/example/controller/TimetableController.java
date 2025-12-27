package org.example.controller;

import spark.*;
import static spark.Spark.*;
import org.example.model.*;
import org.example.service.TimetableService;
import org.example.view.HtmlRenderer;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.List;

public class TimetableController {

    public static void init() {
        Spark.port(4567);
        TimetableService.initializeData();

        get("/", (req, res) -> {
            updateCurrentGroupFromRequest(req);
            return HtmlRenderer.render(req);
        });

        post("/add-lesson", (req, res) -> {
            String groupId = req.queryParams("group");
            Group targetGroup = findGroupByIdOrCurrent(groupId);

            Subject subject = TimetableService.getSubjects().get(req.queryParams("subject"));
            Teacher teacher = TimetableService.getTeachers().get(req.queryParams("teacher"));
            DayOfWeek day = DayOfWeek.valueOf(req.queryParams("day"));
            LocalTime start = LocalTime.parse(req.queryParams("start"));
            LocalTime end = LocalTime.parse(req.queryParams("end"));
            String room = req.queryParams("room").trim();

            String conflict = TimetableService.checkForConflicts(targetGroup, day, start, end, room, teacher);
            if (!conflict.isEmpty()) {
                String encoded = URLEncoder.encode(conflict, StandardCharsets.UTF_8);
                res.redirect("/?group=" + targetGroup.getId() + "&error=" + encoded);
                return null;
            }

            Course course = TimetableService.findOrCreateCourse(targetGroup, subject, teacher);
            Lesson lesson = new Lesson(course, day, start, end, room);
            TimetableService.getTimetable().addLesson(lesson);

            res.redirect("/?group=" + targetGroup.getId());
            return null;
        });

        get("/delete/:index", (req, res) -> {
            int index = Integer.parseInt(req.params(":index"));
            String groupId = req.queryParams("group");

            Group group = TimetableService.getGroups().stream()
                    .filter(g -> g.getId().equals(groupId))
                    .findFirst()
                    .orElse(TimetableService.getCurrentGroup());

            List<Lesson> originalLessons = TimetableService.getTimetable().getGroupTimetable(group);

            if (index >= 0 && index < originalLessons.size()) {
                originalLessons.remove(index);
            }

            res.redirect("/?group=" + group.getId());
            return null;
        });
    }

    private static void updateCurrentGroupFromRequest(Request req) {
        String groupId = req.queryParams("group");
        if (groupId != null && !groupId.isEmpty()) {
            TimetableService.getGroups().stream()
                    .filter(g -> g.getId().equals(groupId))
                    .findFirst()
                    .ifPresent(TimetableService::setCurrentGroup);
        }
    }

    private static Group findGroupByIdOrCurrent(String groupId) {
        if (groupId != null && !groupId.isEmpty()) {
            return TimetableService.getGroups().stream()
                    .filter(g -> g.getId().equals(groupId))
                    .findFirst()
                    .orElse(TimetableService.getCurrentGroup());
        }
        return TimetableService.getCurrentGroup();
    }
}