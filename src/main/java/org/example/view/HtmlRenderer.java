package org.example.view;

import spark.Request;
import org.example.model.*;
import org.example.service.TimetableService;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HtmlRenderer {

    public static String render(Request req) {
        Group currentGroup = TimetableService.getCurrentGroup();
        List<Lesson> lessons = new ArrayList<>(TimetableService.getTimetable().getGroupTimetable(currentGroup));
        lessons.sort(Comparator.comparing(Lesson::getDayOfWeek).thenComparing(Lesson::getStartTime));

        StringBuilder sb = new StringBuilder();
        sb.append("""
            <!DOCTYPE html>
            <html lang="ru">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Расписание</title>
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                        background-color: #f5f0e6;
                        margin: 0;
                        padding: 40px 20px;
                        color: #5c4b3a;
                        line-height: 1.6;
                    }
                    h1 {
                        text-align: center;
                        color: #8b6f47;
                        font-size: 2.2em;
                        margin-bottom: 30px;
                    }
                    .selector {
                        text-align: center;
                        margin-bottom: 40px;
                    }
                    select {
                        padding: 10px 16px;
                        font-size: 1.1em;
                        border: 1px solid #d4c2a8;
                        background-color: white;
                        color: #6b5542;
                    }
                    table {
                        width: 100%;
                        max-width: 1100px;
                        margin: 0 auto;
                        background-color: white;
                        border-collapse: collapse;
                    }
                    th {
                        background-color: #e8e0d5;
                        color: #6b5542;
                        padding: 14px;
                        text-align: left;
                        border-bottom: 2px solid #d4c2a8;
                    }
                    td {
                        padding: 14px;
                        border-bottom: 1px solid #e8e0d5;
                    }
                    .day-header {
                        background-color: #e8e0d5;
                        font-size: 1.3em;
                        font-weight: 600;
                        color: #8b6f47;
                        padding: 18px 14px;
                    }
                    .time {
                        color: #8b6f47;
                        font-weight: 500;
                        white-space: nowrap;
                    }
                    .subject {
                        font-weight: 600;
                        color: #6b5542;
                    }
                    .teacher {
                        color: #7a6b58;
                    }
                    .room {
                        text-align: center;
                        font-weight: bold;
                        color: #8b6f47;
                        background-color: #f0e6d6;
                        padding: 6px 12px;
                        display: inline-block;
                    }
                    .type {
                        text-align: center;
                        font-weight: 600;
                        font-size: 0.9em;
                        padding: 6px 12px;
                        border-radius: 12px;
                        width: fit-content;
                        margin: 0 auto;
                    }
                    .lecture {
                        background-color: #e6d8c8;
                        color: #8b6f47;
                    }
                    .practice {
                        background-color: #d8e6d0;
                        color: #6b8048;
                    }
                    .delete-btn {
                        background-color: #d4a8a8;
                        color: white;
                        border: none;
                        width: 36px;
                        height: 36px;
                        border-radius: 50%;
                        cursor: pointer;
                        font-size: 16px;
                    }
                    .add-form {
                        max-width: 800px;
                        margin: 50px auto;
                        background-color: white;
                        padding: 30px;
                    }
                    .add-form h2 {
                        color: #8b6f47;
                        text-align: center;
                        margin-bottom: 25px;
                    }
                    .form-grid {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
                        gap: 16px;
                    }
                    select, input {
                        padding: 12px;
                        border: 1px solid #d4c2a8;
                        font-size: 16px;
                        background-color: white;
                    }
                    button[type="submit"] {
                        grid-column: 1 / -1;
                        padding: 14px;
                        background-color: #b89f7a;
                        color: white;
                        border: none;
                        font-size: 1.2em;
                        cursor: pointer;
                    }
                    .error-block {
                        max-width: 900px;
                        margin: 20px auto;
                        padding: 20px;
                        background-color: #ffefef;
                        border-left: 6px solid #d47a7a;
                        color: #8b3a3a;
                    }
                </style>
            </head>
            <body>
                <h1>Расписание университета</h1>
            """);

        String errorParam = req.queryParamOrDefault("error", "");
        if (!errorParam.isEmpty()) {
            String errorMessage = URLDecoder.decode(errorParam, StandardCharsets.UTF_8);
            sb.append("<div class=\"error-block\">")
                    .append("<strong>⚠️ Конфликты в расписании:</strong><br><br>")
                    .append(errorMessage)
                    .append("</div>");
        }

        sb.append("""
                <div class="selector">
                    <select onchange="window.location.href='/?group='+this.value">
            """);

        for (Group g : TimetableService.getGroups()) {
            sb.append("<option value=\"").append(g.getId()).append("\"")
                    .append(g.equals(currentGroup) ? " selected" : "")
                    .append(">").append(g.getName()).append("</option>");
        }

        sb.append("""
                    </select>
                </div>
                <table>
                    <thead>
                        <tr>
                            <th>Время</th>
                            <th>Тип занятия</th>
                            <th>Предмет</th>
                            <th>Преподаватель</th>
                            <th>Аудитория</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
            """);

        String currentDay = "";
        for (int i = 0; i < lessons.size(); i++) {
            Lesson l = lessons.get(i);
            String dayRu = switch (l.getDayOfWeek()) {
                case MONDAY -> "Понедельник";
                case TUESDAY -> "Вторник";
                case WEDNESDAY -> "Среда";
                case THURSDAY -> "Четверг";
                case FRIDAY -> "Пятница";
                case SATURDAY -> "Суббота";
                case SUNDAY -> "Воскресенье";
            };

            if (!dayRu.equals(currentDay)) {
                currentDay = dayRu;
                sb.append("<tr><td colspan=\"6\" class=\"day-header\">").append(dayRu).append("</td></tr>");
            }

            String subjectName = l.getCourse().getSubject().getName();
            String info = l.getCourse().getSubject().getInfo() != null ? l.getCourse().getSubject().getInfo() : "";
            String typeClass = "";
            String typeText = "";

            if (!info.isEmpty()) {
                if (info.equals("лекция")) {
                    typeClass = "lecture";
                    typeText = "Лекция";
                } else if (info.equals("практика")) {
                    typeClass = "practice";
                    typeText = "Практика";
                } else {
                    typeText = info;
                }
            }

            sb.append("<tr>")
                    .append("<td class=\"time\">").append(l.getStartTime()).append(" – ").append(l.getEndTime()).append("</td>")
                    .append("<td><span class=\"type ").append(typeClass).append("\">").append(typeText).append("</span></td>")
                    .append("<td class=\"subject\">").append(subjectName).append("</td>")
                    .append("<td class=\"teacher\">").append(l.getCourse().getTeacher().getName()).append("</td>")
                    .append("<td><span class=\"room\">").append(l.getRoom()).append("</span></td>")
                    .append("<td><a href=\"/delete/").append(i)
                    .append("?group=").append(currentGroup.getId())
                    .append("\"><button class=\"delete-btn\" title=\"Удалить\">🗑</button></a></td>")
                    .append("</tr>");
        }

        sb.append("""
                    </tbody>
                </table>

                <div class="add-form">
                    <h2>Добавить урок в %s</h2>
                    <form action="/add-lesson" method="post" class="form-grid">
                        <input type="hidden" name="group" value="%s">

                        <select name="subject" required>
                            <option value="" disabled selected>Выберите предмет</option>
            """.formatted(currentGroup.getName(), currentGroup.getId()));

        TimetableService.getSubjects().values().forEach(s ->
                sb.append("<option value=\"").append(s.getId()).append("\">")
                        .append(s.getName()).append(" ").append(s.getInfo() != null ? "(" + s.getInfo() + ")" : "")
                        .append("</option>")
        );

        sb.append("""
                        </select>

                        <select name="teacher" required>
                            <option value="" disabled selected>Преподаватель</option>
            """);

        TimetableService.getTeachers().values().forEach(t ->
                sb.append("<option value=\"").append(t.getId()).append("\">").append(t.getName()).append("</option>")
        );

        sb.append("""
                        </select>

                        <select name="day" required>
                            <option value="" disabled selected>День недели</option>
                            <option value="MONDAY">Понедельник</option>
                            <option value="TUESDAY">Вторник</option>
                            <option value="WEDNESDAY">Среда</option>
                            <option value="THURSDAY">Четверг</option>
                            <option value="FRIDAY">Пятница</option>
                            <option value="SATURDAY">Суббота</option>
                            <option value="SUNDAY">Воскресенье</option>
                        </select>

                        <input type="time" name="start" required>
                        <input type="time" name="end" required>
                        <input type="text" name="room" required placeholder="Аудитория">

                        <button type="submit">Добавить урок</button>
                    </form>
                </div>
            </body>
            </html>
            """);

        return sb.toString();
    }
}