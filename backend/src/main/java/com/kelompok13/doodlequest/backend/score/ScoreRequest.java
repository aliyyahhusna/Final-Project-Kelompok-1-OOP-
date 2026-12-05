package com.kelompok13.doodlequest.backend.score;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;

public record ScoreRequest(

        @NotNull(message = "Score wajib diisi")
        @Min(value = 0, message = "Score tidak boleh negatif")
        @Max(value = 100000, message = "Score terlalu besar")
        Integer score

) {
        @AssertTrue(message = "Score harus kelipatan 10")
        public boolean isScoreMultipleOfTen() {
                return score == null || score % 10 == 0;
        }
}