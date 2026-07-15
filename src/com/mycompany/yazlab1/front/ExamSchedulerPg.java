package com.mycompany.yazlab1.front;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ExamSchedulerPg — interleaved course distribution across days to avoid "all class1 then all class2" batching.
 *
 * The scheduling engine (startTimes, sameSlot, globalBlocked, room assignment) is preserved from the previous version.
 * The difference: dayBuckets construction is now interleaving + minimal-load day selection so that classes are mixed optimally.
 */
public class ExamSchedulerPg {

    // ==== MODELLER ====
    public record Course(String code, String name, int durationMin, boolean sameSlot) {
        public Course withDuration(int d) { return new Course(code, name, d, sameSlot); }
    }

    public record Meta(String examType, int bufferMin, LocalDate startDate, LocalDate endDate) {}

    public record Scheduled(
            LocalDate date,
            LocalTime start,
            LocalTime end,
            String code,
            String name,
            int durationMin,
            boolean sameSlot,
            String examType,
            List<String> classrooms
    ) {}

    public record Result(int totalCourses, int scheduled, String outputPath) {}

public record Classroom(String name, int capacity, int en, int boy, int yapi) {}

    // ==== DB OKUMALARI ====
    public static Meta fetchLatestMeta(Connection c) throws SQLException {
        String sql = "SELECT exam_type, buffer_min, start_datetime, end_datetime FROM exam_plan_meta ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            return new Meta(
                    rs.getString(1),
                    rs.getInt(2),
                    rs.getDate(3).toLocalDate(),
                    rs.getDate(4).toLocalDate()
            );
        }
    }

    public static List<Course> fetchIncludedCourses(Connection c) throws SQLException {
        String durationCol = resolveDurationCol(c);
        String sql = "SELECT code, name, " + durationCol + " AS duration_val, same_slot FROM courses WHERE include = TRUE ORDER BY code";
        List<Course> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Course(
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("duration_val"),
                        rs.getBoolean("same_slot")
                ));
            }
        }
        return list;
    }

    private static String resolveDurationCol(Connection c) throws SQLException {
        String schema;
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT current_schema()")) {
            schema = rs.next() ? rs.getString(1) : "public";
        }
        String sql = """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_schema = ? AND table_name = 'courses'
              AND column_name IN ('duration_min','duration_time')
            ORDER BY CASE column_name WHEN 'duration_min' THEN 1 ELSE 2 END
            LIMIT 1
        """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, schema);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        }
        return "duration_min";
    }

 public static List<Classroom> fetchClassrooms(Connection c) throws SQLException {
    List<Classroom> list = new ArrayList<>();
    
    // SQL SORGUSU GÜNCELLENDİ: en, boy, yapi sütunları eklendi.
    String sql = "SELECT sinif_adi, kapasite, enine_sira, boyuna_sira, sira_yapisi FROM classrooms ORDER BY id";
    
    try (PreparedStatement ps = c.prepareStatement(sql); 
         ResultSet rs = ps.executeQuery()) {
        
        while (rs.next()) {
            // Classroom Record'unun yeni yapısına uygun şekilde atama yapılıyor.
            list.add(new Classroom(
                rs.getString("sinif_adi"), 
                rs.getInt("kapasite"),
                rs.getInt("enine_sira"),   // YENİ
                rs.getInt("boyuna_sira"),  // YENİ
                rs.getInt("sira_yapisi")  // YENİ
            ));
        }
    }
    return list;
}

 public static List<String> fetchAllStudents(Connection c) throws SQLException {
    List<String> studentList = new ArrayList<>();
    // Sınavın öğrencilerini çeken sorguyu buraya yazın.
    // Örnek: Tüm öğrencileri çek
    String sql = "SELECT ogrenci_no FROM students ORDER BY ogrenci_no"; 
    
    // NOT: Eğer bu sadece belirli bir sınavın öğrencileri ise, sorguyu buna göre filtrelemelisiniz.
    
    try (PreparedStatement ps = c.prepareStatement(sql); 
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            studentList.add(rs.getString("ogrenci_no"));
        }
    }
    return studentList;
}
 
    private static Map<String, Integer> fetchStudentCountsForCourses(Connection c, List<Course> courses) throws SQLException {
        Map<String, Integer> out = new HashMap<>();
        if (courses == null || courses.isEmpty()) return out;

        String inClause = courses.stream().map(co -> "?").collect(Collectors.joining(","));
        String sql = "SELECT ders_kodu, COUNT(*) as cnt FROM ogrenci_ders WHERE ders_kodu IN (" + inClause + ") GROUP BY ders_kodu";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            for (Course co : courses) ps.setString(i++, co.code());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.put(rs.getString(1), rs.getInt(2));
                }
            }
        }
        for (Course co : courses) out.putIfAbsent(co.code(), 0);
        return out;
    }

    // ==== PLANLAMA YARDIMCILARI ====

    // Round-robin interleaving: from each class group take one course in turns
    private static List<Course> interleaveByClass(Map<Integer, List<Course>> byClass) {
        List<Course> result = new ArrayList<>();
        // create iterators in deterministic order (sorted by key)
        List<Map.Entry<Integer, List<Course>>> groups = new ArrayList<>(byClass.entrySet());
        groups.sort(Comparator.comparingInt(Map.Entry::getKey));
        List<Iterator<Course>> its = new ArrayList<>();
        for (Map.Entry<Integer, List<Course>> e : groups) its.add(e.getValue().iterator());

        boolean added;
        do {
            added = false;
            for (Iterator<Course> it : its) {
                if (it.hasNext()) {
                    result.add(it.next());
                    added = true;
                }
            }
        } while (added);
        return result;
    }

    // Distribute interleaved list across days trying to minimize per-day load and avoid same-class same-day
    private static Map<LocalDate, List<Course>> distributeInterleavedAcrossDays(List<Course> interleaved, List<LocalDate> days) {
        Map<LocalDate, List<Course>> dayBuckets = new LinkedHashMap<>();
        for (LocalDate d : days) dayBuckets.put(d, new ArrayList<>());

        // helper: map day -> count
        Map<LocalDate, Integer> counts = new HashMap<>();
        for (LocalDate d : days) counts.put(d, 0);

        // which classGroup is present in day -> prevent same-class same-day if possible
        Map<LocalDate, Set<Integer>> classGroupsInDay = new HashMap<>();
        for (LocalDate d : days) classGroupsInDay.put(d, new HashSet<>());

        // For each course in interleaved order, pick the best day:
        for (Course co : interleaved) {
            int group = inferClassGroup(co);
            // find days that do NOT have this group yet
            List<LocalDate> candidates = days.stream()
                    .filter(d -> !classGroupsInDay.get(d).contains(group))
                    .sorted(Comparator.comparingInt(counts::get)) // prefer least-loaded days
                    .collect(Collectors.toList());

            LocalDate chosen;
            if (!candidates.isEmpty()) {
                chosen = candidates.get(0);
            } else {
                // all days already have this group; fallback: choose least loaded day
                chosen = days.stream().min(Comparator.comparingInt(counts::get)).orElse(days.get(0));
            }

            dayBuckets.get(chosen).add(co);
            counts.put(chosen, counts.get(chosen) + 1);
            classGroupsInDay.get(chosen).add(group);
        }

        return dayBuckets;
    }

    // ==== PLANLAMA ANA ====

    private static class TimeSlot {
        LocalTime start, end;
        TimeSlot(LocalTime start, LocalTime end) { this.start = start; this.end = end; }

        boolean overlaps(LocalTime s, LocalTime e) {
            return s.isBefore(end) && e.isAfter(start);
        }
    }

    private static boolean isRoomFreeForInterval(String roomName, LocalTime s, LocalTime e,
                                                 Map<String, List<TimeSlot>> classOccupied,
                                                 List<TimeSlot> globalBlocked) {
        for (TimeSlot g : globalBlocked) if (g.overlaps(s, e)) return false;
        List<TimeSlot> occ = classOccupied.get(roomName);
        if (occ == null) return true;
        for (TimeSlot ts : occ) if (ts.overlaps(s, e)) return false;
        return true;
    }


    public static List<Scheduled> schedule(
            List<Course> courses,
            Meta meta,
            List<LocalDate> days,
            List<Classroom> classrooms,
            LocalTime dayStart,
            boolean noOverlapGlobal,
            Connection conn
    ) throws SQLException {

        int buffer = Math.max(0, meta.bufferMin());
        Map<String, Integer> studentCounts = fetchStudentCountsForCourses(conn, courses);

        // --- build class groups ---
        Map<Integer, List<Course>> byClass = courses.stream()
                .collect(Collectors.groupingBy(ExamSchedulerPg::inferClassGroup, LinkedHashMap::new, Collectors.toList()));

        // --- interleave ---
        List<Course> interleaved = interleaveByClass(byClass);

        // --- distribute across days with balancing + avoid same-class same-day ---
        Map<LocalDate, List<Course>> dayBuckets = distributeInterleavedAcrossDays(interleaved, days);

        List<Scheduled> out = new ArrayList<>();

        // Now the previous day-by-day scheduling (startTimes, sameSlot, room assignment) is reused
        for (Map.Entry<LocalDate, List<Course>> entry : dayBuckets.entrySet()) {
            LocalDate day = entry.getKey();
            List<Course> dayList = entry.getValue();

            Map<String, List<TimeSlot>> classOccupied = new HashMap<>();
            for (Classroom cls : classrooms) classOccupied.put(cls.name(), new ArrayList<>());
            List<TimeSlot> globalBlocked = new ArrayList<>();

            // START TIMES pool - başlangıçta sadece dayStart
            TreeSet<LocalTime> startTimes = new TreeSet<>();
            startTimes.add(dayStart);

            for (Course co : dayList) {
                int duration = Math.max(1, co.durationMin());
                int students = studentCounts.getOrDefault(co.code(), 0);
                int toCover = Math.max(0, students);

                LocalTime courseStart = null;
                List<String> assignedRooms = new ArrayList<>();
                boolean scheduled = false;

                // Build candidate set: startTimes + all occ end times >= dayStart + globalBlocked end times
                TreeSet<LocalTime> candidates = new TreeSet<>(startTimes);
                for (List<TimeSlot> lst : classOccupied.values()) for (TimeSlot ts : lst) if (!ts.end.isBefore(dayStart)) candidates.add(ts.end);
                for (TimeSlot g : globalBlocked) if (!g.end.isBefore(dayStart)) candidates.add(g.end);

                // small fallback: also try some minute steps after the latest known start (limitli)
                LocalTime latestKnown = candidates.isEmpty() ? dayStart : candidates.last();
                LocalTime step = latestKnown;
                for (int m = 15, limit = 8; m <= 15 * limit; m += 15) {
                    candidates.add(step.plusMinutes(m));
                }

                // Deneme: candidate'ları sırayla deneyin
                for (LocalTime candidate : candidates) {
                    LocalTime candidateEnd = candidate.plusMinutes(duration);
                    Map<String, Set<String>> courseToStudents = fetchCourseStudentMap(conn);
                    Map<String, Set<String>> conflicts = buildConflictGraph(courseToStudents);
                    
                    candidatesLoop:
                     for (Scheduled existing : out) {  // out: zaten planlanmış sınavlar
        // aynı slotta mı?
                    if (!existing.date().equals(day)) continue;
                    if (!existing.start().equals(candidate)) continue;

                    // conflict map
                    String existingCourse = existing.code();
                    if (conflicts.getOrDefault(co.code(), Set.of()).contains(existingCourse)) {
                        // öğrenci çakışması var → bu candidate atlanır
                        continue candidatesLoop; // labels kullan: "candidatesLoop" etiketi ekle
                    }
                }

                    // Prevent crossing midnight simply (opsiyonel)
                    if (candidateEnd.isBefore(candidate)) continue;

                    if (co.sameSlot()) {
                        // campus-geneli boş olmalı
                        boolean conflict = false;
                        for (TimeSlot g : globalBlocked) if (g.overlaps(candidate, candidateEnd)) { conflict = true; break; }
                        if (conflict) continue;
                        for (List<TimeSlot> lst : classOccupied.values()) for (TimeSlot ts : lst) if (ts.overlaps(candidate, candidateEnd)) { conflict = true; break; }
                        if (conflict) continue;

                        int totalCampusCap = classrooms.stream().mapToInt(Classroom::capacity).sum();
                        if (totalCampusCap < toCover) continue;

                        List<Classroom> availSorted = new ArrayList<>(classrooms);
                        availSorted.sort(Comparator.comparingInt(Classroom::capacity).reversed());
                        int taken = 0;
                        List<Classroom> chosen = new ArrayList<>();
                        for (Classroom a : availSorted) {
                            chosen.add(a);
                            taken += a.capacity();
                            if (taken >= toCover) break;
                        }

                        for (Classroom ch : chosen) {
                            classOccupied.get(ch.name()).add(new TimeSlot(candidate, candidateEnd));
                            assignedRooms.add(ch.name());
                        }
                        globalBlocked.add(new TimeSlot(candidate, candidateEnd));

                        courseStart = candidate;
                        scheduled = true;
                        startTimes.add(candidateEnd.plusMinutes(buffer));
                        break;

                    } else {
                        // sameSlot == false: find rooms free in this interval (globalBlocked must be respected)
                        List<Classroom> freeRooms = new ArrayList<>();
                        for (Classroom cls : classrooms) {
                            if (isRoomFreeForInterval(cls.name(), candidate, candidateEnd, classOccupied, globalBlocked)) freeRooms.add(cls);
                        }
                        int totalFreeCap = freeRooms.stream().mapToInt(Classroom::capacity).sum();
                        if (totalFreeCap < toCover) continue;

                        freeRooms.sort(Comparator.comparingInt(Classroom::capacity).reversed());
                        int taken = 0;
                        List<Classroom> chosen = new ArrayList<>();
                        for (Classroom a : freeRooms) {
                            chosen.add(a);
                            taken += a.capacity();
                            if (taken >= toCover) break;
                        }

                        for (Classroom ch : chosen) {
                            classOccupied.get(ch.name()).add(new TimeSlot(candidate, candidateEnd));
                            assignedRooms.add(ch.name());
                        }

                        courseStart = candidate;
                        scheduled = true;
                        startTimes.add(candidateEnd.plusMinutes(buffer));
                        break;
                    }
                } // candidates loop

                if (!scheduled) {
                    // could not schedule this course on this day - continue (opsiyonel: log)
                    continue;
                }

                List<String> uniqueAssigned = new ArrayList<>(new LinkedHashSet<>(assignedRooms));
                LocalTime endTime = courseStart.plusMinutes(duration);
                out.add(new Scheduled(day, courseStart, endTime, co.code(), co.name(), duration, co.sameSlot(), meta.examType(), uniqueAssigned));
            }
        }

        out.sort(Comparator.comparing(Scheduled::date).thenComparing(Scheduled::start));
        return out;
    }

    private static int inferClassGroup(Course c) {
        String s = c.code() == null ? "" : c.code();
        for (char ch : s.toCharArray()) if (Character.isDigit(ch)) return ch - '0';
        return 0;
    }

    // ==== EXCEL ====
    private static void writeExcel(List<Scheduled> plan, String outPath, String examType, int bufferMin) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            CellStyle header = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            header.setFont(bold);
            header.setBorderBottom(BorderStyle.THIN);

            Map<LocalDate, List<Scheduled>> byDate = plan.stream()
                    .collect(Collectors.groupingBy(Scheduled::date, TreeMap::new, Collectors.toList()));

            for (Map.Entry<LocalDate, List<Scheduled>> e : byDate.entrySet()) {
                LocalDate date = e.getKey();
                List<Scheduled> rows = e.getValue();

                Sheet sh = wb.createSheet(date.toString());
                int r = 0;

                Row t = sh.createRow(r++);
                t.createCell(0).setCellValue("Sınav Türü: " + examType + " | Tarih: " + date);
                t.createCell(1).setCellValue("Bekleme: " + bufferMin + " dk");

                Row h = sh.createRow(r++);
                String[] cols = {"Başlangıç", "Bitiş", "Kod", "Ders Adı", "Süre (dk)", "Derslikler"};
                for (int i = 0; i < cols.length; i++) {
                    Cell c = h.createCell(i);
                    c.setCellStyle(header);
                    c.setCellValue(cols[i]);
                }

                for (Scheduled s : rows) {
                    Row row = sh.createRow(r++);
                    row.createCell(0).setCellValue(s.start().toString());
                    row.createCell(1).setCellValue(s.end().toString());
                    row.createCell(2).setCellValue(s.code());
                    row.createCell(3).setCellValue(s.name());
                    row.createCell(4).setCellValue(s.durationMin());
                    String derslikler = s.classrooms().stream().distinct().collect(Collectors.joining(", "));
                    row.createCell(5).setCellValue(derslikler);
                }

                for (int i = 0; i < cols.length; i++) sh.autoSizeColumn(i);
            }

            try (FileOutputStream out = new FileOutputStream(outPath)) {
                wb.write(out);
            }
        }
    }

    // ==== PUBLIC API ====
    public static Result scheduleAndExportWithConn(
            Connection conn,
            List<LocalDate> selectedDays,
            List<Classroom> classrooms,
            boolean noOverlapGlobal,
            LocalTime dayStartTime,
            String excelOutPath
    ) throws Exception {
        Meta meta = fetchLatestMeta(conn);
        if (meta == null) throw new IllegalStateException("exam_plan_meta tablosunda kayıt yok.");

        List<Course> courses = fetchIncludedCourses(conn);
        if (courses.isEmpty()) return new Result(0, 0, excelOutPath);

        List<Course> normalized = courses.stream()
                .map(co -> co.withDuration(co.durationMin() > 0 ? co.durationMin() : 75))
                .toList();

        if (selectedDays == null || selectedDays.isEmpty())
            throw new IllegalArgumentException("Seçilen gün listesi boş olamaz.");

        List<Classroom> dbRooms = fetchClassrooms(conn);
        if (dbRooms == null || dbRooms.isEmpty()) throw new IllegalStateException("Sınıf bilgisi yok.");

        List<Scheduled> plan = schedule(normalized, meta, selectedDays, dbRooms, dayStartTime, noOverlapGlobal, conn);
        writeExcel(plan, excelOutPath, meta.examType(), meta.bufferMin());
        return new Result(normalized.size(), plan.size(), excelOutPath);
    }
    private static Map<String, Set<String>> fetchCourseStudentMap(Connection conn) throws SQLException {
    Map<String, Set<String>> map = new HashMap<>();
    String sql = "SELECT ders_kodu, ogrenci_no FROM ogrenci_ders";
    try (Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {
        while (rs.next()) {
            String course = rs.getString("ders_kodu");
            String student = rs.getString("ogrenci_no");
            map.computeIfAbsent(course, k -> new HashSet<>()).add(student);
        }
    }
    return map;
}
    private static Map<String, Set<String>> buildConflictGraph(Map<String, Set<String>> courseToStudents) {
    Map<String, Set<String>> conflicts = new HashMap<>();

    for (String c1 : courseToStudents.keySet()) {
        for (String c2 : courseToStudents.keySet()) {
            if (c1.equals(c2)) continue;
            Set<String> s1 = courseToStudents.get(c1);
            Set<String> s2 = courseToStudents.get(c2);
            // ortak öğrenci varsa conflict
            boolean overlap = s1.stream().anyMatch(s2::contains);
            if (overlap) {
                conflicts.computeIfAbsent(c1, k -> new HashSet<>()).add(c2);
                conflicts.computeIfAbsent(c2, k -> new HashSet<>()).add(c1);
            }
        }
    }

    return conflicts;
}
    public static List<String> fetchStudentsForCourse(Connection c, String courseCode) throws SQLException {
    List<String> students = new ArrayList<>();
    // Öğrencileri yerleşim için mantıklı bir sıraya göre çekiyoruz (örneğin numara sırasına göre)
    String sql = "SELECT ogrenci_no FROM ogrenci_ders WHERE ders_kodu = ? ORDER BY ogrenci_no";
    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, courseCode);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(rs.getString("ogrenci_no"));
            }
        }
    }
    return students;
}
}
