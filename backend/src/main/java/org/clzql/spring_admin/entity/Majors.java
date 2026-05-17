package org.clzql.spring_admin.entity;

import lombok.Data;

/**
 * 专业类
 */
@Data
public class Majors {

  private long majorId;
  private String majorName;


  public long getMajorId() {
    return majorId;
  }

  public void setMajorId(long majorId) {
    this.majorId = majorId;
  }


  public String getMajorName() {
    return majorName;
  }

  public void setMajorName(String majorName) {
    this.majorName = majorName;
  }

}
