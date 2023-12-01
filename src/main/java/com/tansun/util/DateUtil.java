//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.tansun.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Slf4j
public final class DateUtil {
  private static Object lock = new Object();
  public static final String FORMAT_DATE = "yyyy-MM-dd";
  public static final String FORMAT_DATETIME = "yyyy-MM-dd HH:mm:ss";
  public static final String FORMAT_TIME = "HH:mm:ss";
  public static final String FORMAT_SECONDS = "HH:mm:ss:SSS";

  private DateUtil() {
  }

  public static String getDate() {
    synchronized(lock) {
      return format((Date)null, (String)null);
    }
  }

  public static String getDate(Date date) {
    synchronized(lock) {
      return format(date, (String)null);
    }
  }

  public static String format(Date date, String format) {
    if (format == null || "".equals(format)) {
      format = "yyyy-MM-dd";
    }

    if (date == null) {
      date = new Date();
    }

    DateFormat dateformat = new SimpleDateFormat(format);
    return dateformat.format(date);
  }

  public static String format(Date date) {
    synchronized(lock) {
      return format(date, (String)null);
    }
  }

  public static Date parse(String dateStr, String format) {
    if (format == null || "".equals(format)) {
      format = "yyyy-MM-dd";
    }

    synchronized(lock) {
      DateFormat dateformat = new SimpleDateFormat(format);
      Date date = null;

      try {
        date = dateformat.parse(dateStr);
      } catch (ParseException var7) {
        log.error("DateUtil.parse() Error : !!!!!!!!input \"" + dateStr + "\" and format " + format + " is worry! ");
      }

      return date;
    }
  }

  public static Date parse(String dateStr) throws Exception {
    if (dateStr == null) {
      return null;
    } else {
      String value = dateStr.replaceAll("：", ":");
      if (value != null && value.length() == 28 && value.indexOf("CST") == 20) {
        String year = value.substring(24, 28);
        String date = value.substring(8, 10);
        String temp = value.substring(4, 7);
        if ("Jan".equals(temp)) {
          value = year + "-01-" + date;
        } else if ("Feb".equals(temp)) {
          value = year + "-02-" + date;
        } else if ("Mar".equals(temp)) {
          value = year + "-03-" + date;
        } else if ("Apr".equals(temp)) {
          value = year + "-04-" + date;
        } else if ("May".equals(temp)) {
          value = year + "-05-" + date;
        } else if ("Jun".equals(temp)) {
          value = year + "-06-" + date;
        } else if ("Jul".equals(temp)) {
          value = year + "-07-" + date;
        } else if ("Aug".equals(temp)) {
          value = year + "-08-" + date;
        } else if ("Sep".equals(temp)) {
          value = year + "-09-" + date;
        } else if ("Oct".equals(temp)) {
          value = year + "-10-" + date;
        } else if ("Nov".equals(temp)) {
          value = year + "-11-" + date;
        } else if ("Dec".equals(temp)) {
          value = year + "-12-" + date;
        }
      }

      if (value.indexOf("年") > 0 && value.indexOf("月") > 0 && value.indexOf("日") > 0 && value.indexOf("时") > 0 && value.indexOf("分") > 0 && value.indexOf("秒") > 0 && value.indexOf("毫秒") > 0) {
        return parse(value, "yyyy年MM月dd日 HH时mm分ss秒SSS毫秒");
      } else if (value.indexOf("年") > 0 && value.indexOf("月") > 0 && value.indexOf("日") > 0 && value.indexOf("时") > 0 && value.indexOf("分") > 0 && value.indexOf("秒") > 0) {
        return parse(value, "yyyy年MM月dd日 HH时mm分ss秒");
      } else if (value.indexOf("/") > 0 && value.trim().length() == 10) {
        return parse(value, "yyyy/MM/dd");
      } else if (value.indexOf("-") > 0 && value.trim().length() == 19) {
        return parse(value, "yyyy-MM-dd HH:mm:ss");
      } else if (value.indexOf("-") > 0 && value.trim().length() == 23) {
        return parse(value, "yyyy-MM-dd HH:mm:ss.SSS");
      } else if (value.indexOf("-") > 0 && value.trim().length() == 10) {
        return parse(value, "yyyy-MM-dd");
      } else if (value.indexOf(":") > 0 && value.trim().length() == 8) {
        return parse(value, "HH:mm:ss");
      } else if (value.indexOf(":") > 0 && value.trim().length() == 12) {
        return parse(value, "HH:mm:ss.SSS");
      } else if (value.trim().length() == 14) {
        return parse(value, "yyyyMMddHHmmss");
      } else if (value.trim().length() == 17) {
        return parse(value, "yyyyMMddHHmmssSSS");
      } else if (value.indexOf(" ") > 0 && value.trim().length() == 15) {
        return parse(value, "yyyyMMdd HHmmss");
      } else if (value.indexOf(" ") > 0 && value.trim().length() == 18) {
        return parse(value, "yyyyMMdd HHmmssSSS");
      } else if (value.trim().length() == 8) {
        return parse(value, "yyyyMMdd");
      } else if (value.trim().length() == 6) {
        return parse(value, "HHmmss");
      } else {
        return value.trim().length() == 9 ? parse(value, "HHmmssSSS") : null;
      }
    }
  }

  public static double daysBetween(Date startdate, Date enddate) throws ParseException {
    long time2 = enddate.getTime();
    long time1 = startdate.getTime();
    long diff = time2 - time1;
    return Double.parseDouble(diff / 86400000L + "." + diff % 86400000L / 864000L);
  }

  public static double daysBetween(String startdate, String enddate, String dateFormat) throws ParseException {
    return daysBetween(parse(startdate, dateFormat), parse(enddate, dateFormat));
  }

  public static String offset(String dateStr, int amount) {
    synchronized(lock) {
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(parse(dateStr, (String)null));
      calendar.add(6, amount);
      return format(calendar.getTime(), (String)null);
    }
  }

  public static String offset(String dateStr, String dateFormat, int field, int amount) {
    synchronized(lock) {
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(parse(dateStr, dateFormat));
      calendar.add(field, amount);
      return format(calendar.getTime(), dateFormat);
    }
  }

  public static long compareTime(String sStartdates, String bEnddates, String dateFormat) throws ParseException {
    synchronized(lock) {
      Date sStartdate = parse(sStartdates, dateFormat);
      Date bEnddate = parse(bEnddates, dateFormat);
      if (dateFormat == null || "".equals(dateFormat)) {
        dateFormat = "yyyy-MM-dd";
      }

      SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
      sStartdate = sdf.parse(sdf.format(sStartdate));
      bEnddate = sdf.parse(sdf.format(bEnddate));
      Calendar cal = Calendar.getInstance();
      cal.setTime(sStartdate);
      long time1 = cal.getTimeInMillis();
      cal.setTime(bEnddate);
      long time2 = cal.getTimeInMillis();
      Long betweenDays = (time2 - time1) / 1000L;
      return betweenDays;
    }
  }

  public static boolean isLeapYear(int year) {
    int remainder = year % 100;
    if (0 == remainder) {
      if (0 == year % 400) {
        return true;
      }
    } else if (0 == year % 4) {
      return true;
    }

    return false;
  }

  public static int getYear(Date start) {
    synchronized(lock) {
      Calendar date = Calendar.getInstance();
      date.setTime(start);
      return date.get(1);
    }
  }
}
