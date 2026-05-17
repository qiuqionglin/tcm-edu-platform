package org.clzql.spring_admin.entity;

import lombok.Data;

/**
 * 教务人员类
 */
@Data
public class AcademicStaff {

  private String account;
  private String password;
  private String avatarPath;


  public String getAccount() {
    return account;
  }

  public void setAccount(String account) {
    this.account = account;
  }


  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }


  public String getAvatarPath() {
    return avatarPath;
  }

  public void setAvatarPath(String avatarPath) {
    this.avatarPath = avatarPath;
  }

}
