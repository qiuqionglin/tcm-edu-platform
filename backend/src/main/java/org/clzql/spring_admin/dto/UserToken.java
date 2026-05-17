package org.clzql.spring_admin.dto;

import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserToken {
    private String userId;
    private String password;
    private int userType;
    private String avatarPath;
    private String userName;

    public  UserToken(UserToken userToken){
        this.userId = userToken.getUserId();
        this.password = userToken.getPassword();
        this.userType = userToken.getUserType();
        this.avatarPath = userToken.getAvatarPath();
        this.userName = userToken.getUserName();
    }

    public String toJSON() {
        return JSON.toJSONString(this);
    }
}
