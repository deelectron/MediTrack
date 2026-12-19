package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * "AI" assistant implemented as transparent RULES (no ML): symptom keywords vote for specializations, and a
 * slot finder suggests the next free appointment times.
 */
public final class AIHelper {

    private static final Map<Specialization, List<Pattern>> RULES = new EnumMap<>(Specialization.class);

    static {
        rule(Specialization.CARDIOLOGIST, "chest pain", "palpitation", "heart", "breathless",
                "shortness of breath", "blood pressure", "cardiac");
        rule(Specialization.DERMATOLOGIST, "rash", "itch", "acne", "skin", "eczema", "pimple", "hair loss", "hives");
        rule(Specialization.NEUROLOGIST, "headache", "migraine", "dizz", "seizure", "numb", "tremor",
                "memory loss", "faint");
        rule(Specialization.ORTHOPEDIC, "joint", "back pain", "fracture", "knee", "sprain", "bone", "shoulder",
                "neck pain", "swollen ankle");
        rule(Specialization.PEDIATRICIAN, "child", "baby", "infant", "toddler", "vaccin", "newborn");
        rule(Specialization.ENT, "ear!", "ears!", "earache", "throat", "sinus", "nose", "nasal", "hearing", "tonsil");
        rule(Specialization.GENERAL_PHYSICIAN, "fever", "cold!", "cough", "fatigue", "flu!", "body ache",
                "vomit", "nausea", "stomach", "weakness");
    }

    private AIHelper() {
    }

    /** Word-start match ("dizz" matches "dizziness"); a trailing "!" means whole word only ("flu!" does not match "fluid"). */
    private static void rule(Specialization s, String... keywords) {
        List<Pattern> patterns = new ArrayList<>();
        for (String k : keywords) {
            boolean exact = k.endsWith("!");
            String word = exact ? k.substring(0, k.length() - 1) : k;
            patterns.add(Pattern.compile("\\b" + Pattern.quote(word) + (exact ? "\\b" : "\\w*"),
                    Pattern.CASE_INSENSITIVE));
        }
        RULES.put(s, patterns);
    }

    /**
     * Scores every specialization by the number of matching keywords.
     * @return only matched specializations, best first; GENERAL_PHYSICIAN (score 0) if nothing matched
     */
    public static Map<Specialization, Integer> analyzeSymptoms(String symptoms) {
        Map<Specialization, Integer> scores = new EnumMap<>(Specialization.class);
        if (symptoms != null) {
            for (Map.Entry<Specialization, List<Pattern>> e : RULES.entrySet()) {
                int score = 0;
                for (Pattern p : e.getValue()) {
                    if (p.matcher(symptoms).find()) {
                        score++;
                    }
                }
                if (score > 0) {
                    scores.put(e.getKey(), score);
                }
            }
        }
        List<Map.Entry<Specialization, Integer>> sorted = new ArrayList<>(scores.entrySet());
        sorted.sort(Map.Entry.<Specialization, Integer>comparingByValue().reversed());
        Map<Specialization, Integer> ranked = new LinkedHashMap<>();
        for (Map.Entry<Specialization, Integer> e : sorted) {
            ranked.put(e.getKey(), e.getValue());
        }
        if (ranked.isEmpty()) {
            ranked.put(Specialization.GENERAL_PHYSICIAN, 0);
        }
        return ranked;
    }

    /** Available doctors of the best-matching specializations: best specialization first, then cheapest fee. */
    public static List<Doctor> recommendDoctors(String symptoms, DoctorService doctors) {
        List<Doctor> result = new ArrayList<>();
        for (Specialization s : analyzeSymptoms(symptoms).keySet()) {
            List<Doctor> matching = new ArrayList<>();
            for (Doctor d : doctors.searchBySpecialization(s)) {
                if (d.isAvailable()) {
                    matching.add(d);
                }
            }
            matching.sort(Comparator.comparingDouble(Doctor::getConsultationFee));
            result.addAll(matching);
        }
        return result;
    }

    /**
     * Next free slots for a doctor: clinic hours from {@link AppConfig}, Monday-Saturday, slot-aligned,
     * in the future, and not overlapping the doctor's existing appointments.
     */
    public static List<LocalDateTime> suggestSlots(Doctor doctor, AppointmentService appointments, int count) {
        AppConfig cfg = AppConfig.getInstance();
        List<LocalDateTime> slots = new ArrayList<>();
        LocalDate day = LocalDate.now();
        for (int d = 0; d < 21 && slots.size() < count; d++, day = day.plusDays(1)) {
            if (day.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            LocalDateTime t = day.atTime(cfg.getWorkDayStartHour(), 0);
            LocalDateTime end = day.atTime(cfg.getWorkDayEndHour(), 0);
            for (; t.isBefore(end) && slots.size() < count; t = t.plusMinutes(cfg.getSlotMinutes())) {
                if (t.isAfter(LocalDateTime.now()) && appointments.isSlotFree(doctor, t)) {
                    slots.add(t);
                }
            }
        }
        return slots;
    }
}
