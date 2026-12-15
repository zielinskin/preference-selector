package zielinskin.preferences.api;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TestDeserialization(String testString, Integer testInteger, Double testDouble, Long testLong,
                                  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM-dd", lenient = OptBoolean.FALSE)
                                  LocalDate testLocalDate,
                                  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM-dd'T'HH:mm:ss", lenient = OptBoolean.FALSE)
                                  LocalDateTime localDateTime,
                                  TestEnum testEnum) {

    public enum TestEnum {
        TEST,
        TEST2,
        TEST3
    }
}
