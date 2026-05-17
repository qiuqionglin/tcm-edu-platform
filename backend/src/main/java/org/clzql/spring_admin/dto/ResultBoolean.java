package org.clzql.spring_admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultBoolean {
    private boolean bool ;
    private Object value;

    public boolean getBool() {
        return bool;
    }
    public Object getValue() {
        return value;
    }
    public void setBool(boolean bool) {
        this.bool = bool;
    }
    public void setValue(Object value) {
        this.value = value;
    }
}
