package org.clzql.spring_admin.RequestDto;

import lombok.Data;

@Data
public class RequestLogin {
    private String userID;
    private String password;
    private String usertype;
    public String getUserID()
    {
        return userID;
    }
    public String getPassword()
    {
        return password;
    }
    public String getUsertype()
    {
        return usertype;
    }
    public void setUserID(String userID)
    {
        this.userID = userID;
    }
    public void setPassword(String password)
    {
        this.password = password;
    }
    public void setUsertype(String usertype)
    {
        this.usertype = usertype;
    }
}
