package com.smarthabit.main.analyzer;

import com.smarthabit.main.model.Habit;
import com.smarthabit.main.model.EmotionRecord;
import java.util.List;
import java.util.Random;

public class SuggestionGenerator {
    private Random random = new Random();

    public String generateDailySuggestion(List<Habit> habits, List<EmotionRecord> recentEmotions) {
        if (recentEmotions.isEmpty()) {
            return "Mulailah dengan mencatat emosi harian untuk mendapatkan saran personal!";
        }

        // Analisis mood terakhir
        EmotionRecord latestEmotion = recentEmotions.get(0);
        int latestIntensity = latestEmotion.getIntensity();
        boolean isPositive = latestEmotion.isPositiveEmotion();

        // Cari habit dengan streak terpanjang
        Habit bestStreakHabit = habits.stream()
                .filter(Habit::isActive)
                .max((h1, h2) -> Integer.compare(h1.getStreakCount(), h2.getStreakCount()))
                .orElse(null);

        // Generate suggestion berdasarkan mood
        StringBuilder suggestion = new StringBuilder();
        suggestion.append("💡 SARAN HARIAN:\n");

        if (latestIntensity <= 4) {
            suggestion.append("Mood-mu rendah hari ini. ");
            suggestion.append(getLowMoodSuggestion());
        } else if (latestIntensity >= 8) {
            suggestion.append("Mood-mu bagus hari ini! ");
            suggestion.append(getHighMoodSuggestion());
        } else {
            suggestion.append("Mood-mu stabil hari ini. ");
            suggestion.append(getNeutralMoodSuggestion());
        }

        // Tambahkan motivasi berdasarkan streak
        if (bestStreakHabit != null && bestStreakHabit.getStreakCount() >= 3) {
            suggestion.append("\n\n");
            suggestion.append(String.format("🔥 Pertahankan streak %s-mu yang sudah %d hari!",
                    bestStreakHabit.getName(), bestStreakHabit.getStreakCount()));
        }

        // Saran habit berdasarkan waktu
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) {
            suggestion.append("\n⏰ Ini waktu yang tepat untuk memulai habit pagi!");
        } else if (hour > 18) {
            suggestion.append("\n🌙 Pertimbangkan habit relaksasi untuk malam ini.");
        }

        return suggestion.toString();
    }

    private String getLowMoodSuggestion() {
        String[] suggestions = {
                "Coba lakukan aktivitas ringan seperti berjalan kaki 10 menit.",
                "Dengarkan musik favorit sambil bernapas dalam-dalam.",
                "Tulis 3 hal yang kamu syukuri hari ini.",
                "Hubungi teman atau keluarga untuk sekadar menyapa.",
                "Coba meditasi singkat 5 menit dengan aplikasi panduan."
        };
        return suggestions[random.nextInt(suggestions.length)];
    }

    private String getHighMoodSuggestion() {
        String[] suggestions = {
                "Manfaatkan energi positifmu untuk mencoba hal baru!",
                "Bagikan energi positifmu dengan membantu orang lain.",
                "Rencanakan sesuatu yang menyenangkan untuk akhir pekan.",
                "Rekam video atau tulis tentang perasaan bahagiamu.",
                "Gunakan momentum ini untuk menyelesaikan tugas yang tertunda."
        };
        return suggestions[random.nextInt(suggestions.length)];
    }

    private String getNeutralMoodSuggestion() {
        String[] suggestions = {
                "Coba variasi kecil dalam rutinitas harianmu.",
                "Setel timer untuk fokus 25 menit pada satu tugas.",
                "Minum segelas air dan lakukan peregangan ringan.",
                "Baca artikel atau buku selama 15 menit.",
                "Rencanakan habit kecil untuk besok."
        };
        return suggestions[random.nextInt(suggestions.length)];
    }
}