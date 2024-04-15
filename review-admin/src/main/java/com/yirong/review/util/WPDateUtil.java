package com.yirong.review.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WPDateUtil {

    /**
     * 获取本周的第一天或最后一天
     *
     * @param : [today, isFirst: true 表示开始时间，false表示结束时间]
     * @return
     */
    public static String getStartOrEndDayOfWeek(LocalDate today, Boolean isFirst) {
        LocalDate resDate = LocalDate.now();
        if (today == null) {
            today = resDate;
        }
        DayOfWeek week = today.getDayOfWeek();
        int value = week.getValue();
        if (isFirst) {
            resDate = today.minusDays(value - 1);
            return resDate.toString() + " 00:00:00";
        } else {
            resDate = today.plusDays(7 - value);
            return resDate.toString() + " 23:59:59";
        }

    }
}
