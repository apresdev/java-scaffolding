package dev.apres.scaffolding.serde;

import java.time.ZonedDateTime;
import java.util.Objects;

public class MyPojo {

  private String str;
  private int num;
  private ZonedDateTime date;

  public String getStr() {
    return str;
  }

  public void setStr(String str) {
    this.str = str;
  }

  public int getNum() {
    return num;
  }

  public void setNum(int num) {
    this.num = num;
  }

  public ZonedDateTime getDate() {
    return date;
  }

  public void setDate(ZonedDateTime date) {
    this.date = date;
  }

  @Override
  public int hashCode() {
    return Objects.hash(str, num, date);
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    MyPojo myPojo = (MyPojo) object;
    return num == myPojo.num && Objects.equals(str, myPojo.str) && Objects.equals(date, myPojo.date);
  }

  @Override
  public String toString() {
    return "MyPojo{"
           + "str='" + str + '\''
           + ", num=" + num
           + ", date=" + date
           + '}';
  }

}
